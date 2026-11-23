package com.mobilelegend.wlo.data.sensor

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.mobilelegend.wlo.core.permissions.PermissionHelper

/** Android adapter; request ownership and location selection are testable without a device. */
class DeviceLocationProvider(context: Context, permissionHelper: PermissionHelper) {
    private val handler = Handler(Looper.getMainLooper())
    private val controller = LocationRequestController(
        AndroidLocationSource(context.applicationContext, permissionHelper),
        LocationDeadline { delay, action ->
            val task = Runnable { action() }
            check(handler.postDelayed(task, delay)) { "Location deadline could not be scheduled" }
            LocationCleanup { handler.removeCallbacks(task) }
        }, SystemClock::elapsedRealtimeNanos
    )
    val requestState = controller.state
    fun getCurrentLocation(): UserGeoCoordinate = controller.currentLocation()
    fun setForeground(active: Boolean) = controller.setForeground(active)
    fun requestSingleUpdate(onUpdated: (UserGeoCoordinate) -> Unit) = controller.request(onUpdated)
    fun cancelLocationUpdate() = controller.cancel()
}

@SuppressLint("MissingPermission")
private class AndroidLocationSource(context: Context, private val permissions: PermissionHelper) : LocationSource {
    private val manager = context.getSystemService(LocationManager::class.java)
    override fun canLocate(): Boolean = manager != null && permissions.hasMapLocationPermission() &&
        permissions.isLocationServiceEnabled()
    override fun hasPrecisePermission(): Boolean = permissions.wifiAccessState().fineLocation
    override fun lastKnownSamples(): List<LocationSample> {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return providers.mapNotNull { provider ->
            runCatching { manager?.getLastKnownLocation(provider)?.toSample() }.getOrNull()
        }
    }

    override fun request(onSample: (LocationSample) -> Unit, onUnavailable: () -> Unit): LocationCleanup {
        val locationManager = checkNotNull(manager)
        // CHANGED: Đăng ký đồng thời FUSED/GPS/NETWORK để định vị trong nhà (KTX/quán cà phê) phản hồi trong < 2s thay vì timeout 10s
        val enabledProviders = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                runCatching { locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (hasPrecisePermission() &&
                runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
        }
        if (enabledProviders.isEmpty()) {
            onUnavailable()
            return LocationCleanup {}
        }

        val activeProviders = enabledProviders.toMutableSet()
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) = onSample(location.toSample())
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {
                activeProviders.remove(provider)
                if (activeProviders.isEmpty()) onUnavailable()
            }
        }
        var registeredCount = 0
        try {
            enabledProviders.forEach { provider ->
                val ok = runCatching {
                    locationManager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    true
                }.getOrDefault(false)
                if (ok) registeredCount++ else activeProviders.remove(provider)
            }
            if (registeredCount == 0) {
                onUnavailable()
                return LocationCleanup {}
            }
        } catch (error: Exception) {
            runCatching { locationManager.removeUpdates(listener) }
            throw error
        }
        return LocationCleanup { runCatching { locationManager.removeUpdates(listener) } }
    }

    @Suppress("DEPRECATION")
    private fun Location.toSample() = LocationSample(latitude, longitude, time,
        elapsedRealtimeNanos, accuracy.takeIf { hasAccuracy() }, isFromMockProvider)
}
