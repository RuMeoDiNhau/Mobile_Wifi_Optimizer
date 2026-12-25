package com.mobilelegend.wlo.data.repository_impl

import android.content.Context
import com.mobilelegend.wlo.domain.model.UseCaseCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Persistence boundary for opt-in analytics consent so JVM tests run without Android stubs. */
interface AnalyticsConsentStore {
    fun isEnabled(): Boolean
    fun setEnabled(enabled: Boolean)
}

private class SharedPreferencesConsentStore(context: Context) : AnalyticsConsentStore {
    private val prefs = context.applicationContext.getSharedPreferences("wlo_analytics", Context.MODE_PRIVATE)
    override fun isEnabled(): Boolean = prefs.getBoolean("enabled", false)
    override fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("enabled", enabled).apply()
    }
}

/** Assignment 3 network client and consent store. See AI_ASSISTANCE.md. */
class WloWebService(
    private val consentStore: AnalyticsConsentStore,
    private val baseUrl: String
) {
    constructor(context: Context, baseUrl: String) : this(SharedPreferencesConsentStore(context), baseUrl)

    private val consent = MutableStateFlow(consentStore.isEnabled())
    val isAnalyticsEnabled = consent.asStateFlow()
    val isConfigured: Boolean get() = baseUrl.isNotEmpty()

    fun setAnalyticsEnabled(enabled: Boolean) {
        consent.value = enabled
        consentStore.setEnabled(enabled)
    }

    suspend fun loadAdvice(category: UseCaseCategory, score: Int): String? =
        request("/v1/advice?category=${category.name}&score=$score") { connection ->
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@request null
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val buffer = CharArray(2048)
                var size = 0
                while (size < buffer.size) {
                    val count = reader.read(buffer, size, buffer.size - size)
                    if (count < 0) break
                    size += count
                }
                if (size == buffer.size || size == 0) return@use null
                JSONObject(String(buffer, 0, size)).optString("advice").takeIf { it.length in 1..300 }
            }
        }

    suspend fun record(event: String, category: UseCaseCategory) {
        if (!consent.value) return
        request("/v1/events") { connection ->
            if (!consent.value) return@request
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            val data = JSONObject().put("event", event).put("category", category.name)
            val body = data.toString().toByteArray(Charsets.UTF_8)
            connection.setFixedLengthStreamingMode(body.size)
            connection.outputStream.use { it.write(body) }
            connection.responseCode
            Unit
        }
    }

    private suspend fun <T> request(path: String, block: (HttpURLConnection) -> T): T? =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext null
            try {
                val connection = URL(baseUrl + path).openConnection() as HttpURLConnection
                try {
                    // CHANGED: Raise timeout from 2.5s to 10s on IO thread to tolerate Render Free cold starts.
                    connection.connectTimeout = 10_000
                    connection.readTimeout = 10_000
                    connection.instanceFollowRedirects = false
                    block(connection)
                } finally {
                    connection.disconnect()
                }
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            }
        }
}
