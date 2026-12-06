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
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(LocationManager::class.java)
    // ADDED: Google Play Services FusedLocationProviderClient ưu tiên định vị trong nhà (Wi-Fi/Cell/GPS)
    private val fusedClient: FusedLocationProviderClient? =
        if (isPlayServicesAvailable(appContext)) {
            runCatching { LocationServices.getFusedLocationProviderClient(appContext) }.getOrNull()
        } else null
    @Volatile
    private var lastFusedSample: LocationSample? = null

    override fun canLocate(): Boolean = (manager != null || fusedClient != null) &&
        permissions.hasMapLocationPermission() &&
        permissions.isLocationServiceEnabled()
    override fun hasPrecisePermission(): Boolean = permissions.wifiAccessState().fineLocation

    override fun lastKnownSamples(): List<LocationSample> {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        val managerSamples = providers.mapNotNull { provider ->
            runCatching { manager?.getLastKnownLocation(provider)?.toSample() }.getOrNull()
        }
        return managerSamples + listOfNotNull(lastFusedSample)
    }

    override fun request(onSample: (LocationSample) -> Unit, onUnavailable: () -> Unit): LocationCleanup {
        val cleanups = mutableListOf<LocationCleanup>()
        var registeredCount = 0

        // ADDED: Nhánh 1 — Google Play Services FusedLocationProviderClient (nhanh & chính xác nhất trong nhà)
        fusedClient?.let { client ->
            val priority = if (hasPrecisePermission()) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }
            val fusedRequest = LocationRequest.Builder(priority, 1000L)
                .setMinUpdateIntervalMillis(500L)
                .setWaitForAccurateLocation(false)
                .build()
            val fusedCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc = result.lastLocation ?: return
                    val sample = loc.toSample()
                    lastFusedSample = sample
                    onSample(sample)
                }
            }
            // CHANGED: Không đẩy client.lastLocation (cache cũ) vào onSample() trong request()
            // để tránh kết thúc sớm trước khi nhận được tọa độ GPS/Fused mới thực sự.
            val fusedOk = runCatching {
                client.requestLocationUpdates(fusedRequest, fusedCallback, Looper.getMainLooper())
                true
            }.getOrDefault(false)
            if (fusedOk) {
                registeredCount++
                cleanups.add(LocationCleanup { runCatching { client.removeLocationUpdates(fusedCallback) } })
            }
        }

        // CHANGED: Nhánh 2 — LocationManager (FUSED/GPS/NETWORK) làm nguồn song song & fallback khi không có GMS
        val locationManager = manager
        if (locationManager != null) {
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
            if (enabledProviders.isNotEmpty()) {
                val activeProviders = enabledProviders.toMutableSet()
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) = onSample(location.toSample())
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {
                        activeProviders.remove(provider)
                        if (activeProviders.isEmpty() && fusedClient == null) onUnavailable()
                    }
                }
                var managerRegistered = 0
                try {
                    enabledProviders.forEach { provider ->
                        val ok = runCatching {
                            locationManager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                            true
                        }.getOrDefault(false)
                        if (ok) managerRegistered++ else activeProviders.remove(provider)
                    }
                } catch (error: Exception) {
                    runCatching { locationManager.removeUpdates(listener) }
                    cleanups.forEach { it.cancel() }
                    throw error
                }
                if (managerRegistered > 0) {
                    registeredCount += managerRegistered
                    cleanups.add(LocationCleanup { runCatching { locationManager.removeUpdates(listener) } })
                }
            }
        }

        if (registeredCount == 0) {
            onUnavailable()
            return LocationCleanup {}
        }
        return LocationCleanup { cleanups.forEach { it.cancel() } }
    }

    private fun isPlayServicesAvailable(context: Context): Boolean =
        runCatching {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
        }.getOrDefault(false)

    @Suppress("DEPRECATION")
    private fun Location.toSample() = LocationSample(latitude, longitude, time,
        elapsedRealtimeNanos, accuracy.takeIf { hasAccuracy() }, isFromMockProvider)
}
