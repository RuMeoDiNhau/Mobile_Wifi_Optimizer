package com.mobilelegend.wlo.data.sensor

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.math.roundToInt

// ADDED: Hàm pure định dạng key cache (~110m) để không gọi lại mạng Geocoder mỗi giây khi đứng yên
fun coordinateCacheKey(latitude: Double, longitude: Double): String {
    val latBucket = (latitude * 1000.0).roundToInt()
    val lonBucket = (longitude * 1000.0).roundToInt()
    return "$latBucket,$lonBucket"
}

// ADDED: Định dạng tọa độ fallback khi offline hoặc Geocoder không khả dụng
fun formatCoordinatePair(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.4f, %.4f", latitude, longitude)

// ADDED: Định dạng địa chỉ ngắn gọn, khử trùng lặp thành phần (ví dụ: "268 Lý Thường Kiệt, Quận 10, TP.HCM")
fun formatResolvedAddress(
    subThoroughfare: String?,
    thoroughfare: String?,
    subLocality: String?,
    subAdminArea: String?,
    locality: String?,
    adminArea: String?
): String? {
    val street = listOfNotNull(
        subThoroughfare?.trim()?.takeIf { it.isNotEmpty() },
        thoroughfare?.trim()?.takeIf { it.isNotEmpty() }
    ).distinct().joinToString(" ").takeIf { it.isNotEmpty() }

    val parts = LinkedHashSet<String>()
    street?.let { parts.add(it) }
    listOf(subLocality, subAdminArea, locality, adminArea)
        .mapNotNull { it?.trim()?.takeIf { text -> text.isNotEmpty() } }
        .forEach { candidate ->
            val duplicated = parts.any { existing ->
                existing.equals(candidate, ignoreCase = true) ||
                    existing.contains(candidate, ignoreCase = true)
            }
            if (!duplicated) parts.add(candidate)
        }

    return parts.take(3).joinToString(", ").takeIf { it.isNotBlank() }
}

// ADDED: Kết quả tìm kiếm địa điểm thật (Forward Geocoding) để bay camera trên Bản đồ
data class SearchedMapLocation(
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)

/**
 * ADDED: Dịch tọa độ GPS thật thành địa chỉ đọc được (hỗ trợ cả Android 13+ async và API < 33).
 * Luôn fail-safe trả về null nếu offline hoặc thiết bị không có Geocoder.
 */
class ReverseGeocoder(context: Context) {
    private val appContext = context.applicationContext
    private val cache = ConcurrentHashMap<String, String>()

    suspend fun resolve(latitude: Double, longitude: Double): String? {
        val key = coordinateCacheKey(latitude, longitude)
        cache[key]?.let { return it }
        if (!Geocoder.isPresent()) return null

        val address = withTimeoutOrNull(GEOCODE_TIMEOUT_MS) {
            fetchAddress(latitude, longitude)
        } ?: return null

        val formatted = formatResolvedAddress(
            subThoroughfare = address.subThoroughfare,
            thoroughfare = address.thoroughfare,
            subLocality = address.subLocality,
            subAdminArea = address.subAdminArea,
            locality = address.locality,
            adminArea = address.adminArea
        ) ?: address.getAddressLine(0)?.trim()?.takeIf { it.isNotEmpty() }

        if (formatted != null) {
            cache[key] = formatted
        }
        return formatted
    }

    // ADDED: Tìm kiếm địa điểm thật theo tên đường/tòa nhà/khu vực (Forward Geocoding)
    suspend fun searchAddress(query: String): SearchedMapLocation? {
        val normalized = query.trim()
        if (normalized.length < 2 || !Geocoder.isPresent()) return null

        val address = withTimeoutOrNull(GEOCODE_TIMEOUT_MS) {
            fetchByName(normalized)
        } ?: return null

        if (!address.hasLatitude() || !address.hasLongitude()) return null
        val label = formatResolvedAddress(
            subThoroughfare = address.subThoroughfare,
            thoroughfare = address.thoroughfare,
            subLocality = address.subLocality,
            subAdminArea = address.subAdminArea,
            locality = address.locality,
            adminArea = address.adminArea
        ) ?: address.getAddressLine(0)?.trim()?.takeIf { it.isNotEmpty() } ?: normalized

        return SearchedMapLocation(label, address.latitude, address.longitude)
    }

    private suspend fun fetchByName(query: String): Address? {
        val geocoder = Geocoder(appContext, Locale("vi", "VN"))
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocationName(query, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocationName(query, 1)?.firstOrNull() }.getOrNull()
            }
        }
    }

    private suspend fun fetchAddress(latitude: Double, longitude: Double): Address? {
        val geocoder = Geocoder(appContext, Locale("vi", "VN"))
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull() }.getOrNull()
            }
        }
    }

    companion object {
        private const val GEOCODE_TIMEOUT_MS = 4_000L
    }
}
