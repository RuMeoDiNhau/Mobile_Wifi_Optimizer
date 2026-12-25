package com.mobilelegend.wlo.regression

import com.mobilelegend.wlo.data.repository_impl.AnalyticsConsentStore
import com.mobilelegend.wlo.data.repository_impl.WloWebService
import com.mobilelegend.wlo.domain.model.UseCaseCategory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.net.SocketException
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class WloWebServiceTest {
    private class InMemoryConsentStore(private var enabled: Boolean = false) : AnalyticsConsentStore {
        override fun isEnabled(): Boolean = enabled
        override fun setEnabled(enabled: Boolean) { this.enabled = enabled }
    }

    private fun withServer(
        onAdvice: (String?) -> Pair<Int, String> = { 200 to """{"advice":"Gợi ý mẫu","revision":1}""" },
        onEvent: (String) -> Int = { 204 },
        block: suspend (String) -> Unit
    ) {
        val server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        val worker = thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = try {
                    server.accept()
                } catch (_: SocketException) {
                    break
                }
                socket.use { client ->
                    val reader = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.UTF_8))
                    val requestLine = reader.readLine() ?: return@use
                    val parts = requestLine.split(" ")
                    val method = parts.getOrNull(0) ?: ""
                    val target = parts.getOrNull(1) ?: ""
                    var contentLength = 0
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.isEmpty()) break
                        if (line.startsWith("Content-Length:", ignoreCase = true)) {
                            contentLength = line.substringAfter(":").trim().toIntOrNull() ?: 0
                        }
                    }
                    val body = if (contentLength > 0) {
                        val buf = CharArray(contentLength)
                        var read = 0
                        while (read < contentLength) {
                            val n = reader.read(buf, read, contentLength - read)
                            if (n < 0) break
                            read += n
                        }
                        String(buf, 0, read)
                    } else ""

                    val path = target.substringBefore("?")
                    val query = target.substringAfter("?", "").ifEmpty { null }
                    val (code, respBody) = when {
                        method == "GET" && path == "/v1/advice" -> onAdvice(query)
                        method == "POST" && path == "/v1/events" -> onEvent(body) to ""
                        else -> 404 to """{"error":"not_found"}"""
                    }
                    val respBytes = respBody.toByteArray(Charsets.UTF_8)
                    val statusText = when (code) {
                        200 -> "OK"
                        204 -> "No Content"
                        400 -> "Bad Request"
                        500 -> "Internal Server Error"
                        else -> "Status"
                    }
                    val headers = "HTTP/1.1 $code $statusText\r\n" +
                        "Content-Type: application/json; charset=utf-8\r\n" +
                        "Content-Length: ${respBytes.size}\r\n" +
                        "Connection: close\r\n\r\n"
                    val out = client.getOutputStream()
                    out.write(headers.toByteArray(Charsets.US_ASCII))
                    if (respBytes.isNotEmpty()) out.write(respBytes)
                    out.flush()
                }
            }
        }
        try {
            runBlocking { block("http://127.0.0.1:${server.localPort}") }
        } finally {
            runCatching { server.close() }
            worker.join(1000)
        }
    }

    @Test fun empty_base_url_disables_client_and_returns_null_without_network() = runBlocking {
        val service = WloWebService(InMemoryConsentStore(true), "")
        assertFalse(service.isConfigured)
        assertNull(service.loadAdvice(UseCaseCategory.GAMING, 85))
        service.record("completed", UseCaseCategory.GAMING)
    }

    @Test fun load_advice_parses_valid_response_and_passes_query_params() {
        var receivedQuery: String? = null
        withServer(onAdvice = { query ->
            receivedQuery = query
            200 to """{"advice":"Thử cuộc gọi ngắn trước buổi học.","revision":1}"""
        }) { baseUrl ->
            val service = WloWebService(InMemoryConsentStore(), baseUrl)
            assertTrue(service.isConfigured)
            val advice = service.loadAdvice(UseCaseCategory.VIDEO_CALL, 78)
            assertEquals("category=VIDEO_CALL&score=78", receivedQuery)
            assertEquals("Thử cuộc gọi ngắn trước buổi học.", advice)
        }
    }

    @Test fun load_advice_returns_null_on_error_status_or_invalid_payload() {
        withServer(onAdvice = { 500 to """{"error":"service_unavailable"}""" }) { baseUrl ->
            val service = WloWebService(InMemoryConsentStore(), baseUrl)
            assertNull(service.loadAdvice(UseCaseCategory.GAMING, 40))
        }
        withServer(onAdvice = { 200 to """{"advice":"${"a".repeat(301)}"}""" }) { baseUrl ->
            val service = WloWebService(InMemoryConsentStore(), baseUrl)
            assertNull(service.loadAdvice(UseCaseCategory.GAMING, 40))
        }
        withServer(onAdvice = { 200 to "not-json" }) { baseUrl ->
            val service = WloWebService(InMemoryConsentStore(), baseUrl)
            assertNull(service.loadAdvice(UseCaseCategory.STUDY_DOWNLOAD, 60))
        }
    }

    @Test fun analytics_events_require_explicit_opt_in_and_omit_pii() {
        val receivedBodies = CopyOnWriteArrayList<String>()
        withServer(onEvent = { body ->
            receivedBodies.add(body)
            204
        }) { baseUrl ->
            val store = InMemoryConsentStore(false)
            val service = WloWebService(store, baseUrl)
            assertFalse(service.isAnalyticsEnabled.value)

            // Default opt-out: must not transmit anything.
            service.record("started", UseCaseCategory.GAMING)
            assertTrue(receivedBodies.isEmpty())

            // Opt-in: persists and sends strictly event + category.
            service.setAnalyticsEnabled(true)
            assertTrue(store.isEnabled())
            assertTrue(service.isAnalyticsEnabled.value)
            service.record("completed", UseCaseCategory.GAMING)
            assertEquals(1, receivedBodies.size)
            assertTrue(receivedBodies[0].contains(""""event":"completed""""))
            assertTrue(receivedBodies[0].contains(""""category":"GAMING""""))
            assertFalse(receivedBodies[0].contains("ssid", ignoreCase = true))
            assertFalse(receivedBodies[0].contains("bssid", ignoreCase = true))

            // Opt-out again: stops sending immediately.
            service.setAnalyticsEnabled(false)
            assertFalse(store.isEnabled())
            service.record("cancelled", UseCaseCategory.VIDEO_CALL)
            assertEquals(1, receivedBodies.size)
        }
    }
}
