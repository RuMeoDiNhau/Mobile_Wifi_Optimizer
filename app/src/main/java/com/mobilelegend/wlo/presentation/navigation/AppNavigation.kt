package com.mobilelegend.wlo.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.mobilelegend.wlo.core.permissions.PermissionHelper
import com.mobilelegend.wlo.data.sensor.DeviceLocationProvider
import com.mobilelegend.wlo.data.sensor.LocationRequestStatus
import com.mobilelegend.wlo.data.sensor.ReverseGeocoder
import com.mobilelegend.wlo.data.sensor.coordinateCacheKey
import com.mobilelegend.wlo.presentation.components.placesWithDistances
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.mobilelegend.wlo.presentation.components.DefaultWifiPlaces
import com.mobilelegend.wlo.presentation.components.NotificationsBottomSheet
import com.mobilelegend.wlo.presentation.components.RadarObservationNotice
import com.mobilelegend.wlo.presentation.components.toWifiPlace
import com.mobilelegend.wlo.presentation.components.WifiPlaceItem
import com.mobilelegend.wlo.presentation.components.WloBottomNavigationBar
import com.mobilelegend.wlo.presentation.home.HomeScreen
import com.mobilelegend.wlo.presentation.home.latestMeasurementForNeed
import com.mobilelegend.wlo.presentation.live_radar.LiveRadarScreen
import com.mobilelegend.wlo.presentation.live_radar.LiveRadarViewModel
import com.mobilelegend.wlo.presentation.map.WifiMapScreen
import com.mobilelegend.wlo.presentation.measure_and_result.MeasureScreen
import com.mobilelegend.wlo.presentation.measure_and_result.MeasureStatus
import com.mobilelegend.wlo.presentation.measure_and_result.MeasureViewModel
import com.mobilelegend.wlo.presentation.measure_and_result.NetworkMeasureScreen
import com.mobilelegend.wlo.presentation.measure_and_result.ResultScreen
import com.mobilelegend.wlo.presentation.profile.ProfileScreen
import com.mobilelegend.wlo.presentation.saved.SavedPlacesScreen
import com.mobilelegend.wlo.presentation.theme.AppBackground

@Composable
fun AppNavigation(
    navController: NavHostController,
    liveRadarViewModel: LiveRadarViewModel,
    measureViewModel: MeasureViewModel,
    onOpenLocationSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val locationProvider = remember(context) {
        DeviceLocationProvider(context, PermissionHelper(context))
    }
    // ADDED: ReverseGeocoder dịch tọa độ thật sang tên đường/quận (cache ~110m, an toàn khi offline)
    val reverseGeocoder = remember(context) { ReverseGeocoder(context) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    var userLocation by remember { mutableStateOf(locationProvider.getCurrentLocation()) }
    var resolvedAddress by remember { mutableStateOf<String?>(null) }
    val locationRequest by locationProvider.requestState.collectAsStateWithLifecycle()
    var demoPlaces by remember { mutableStateOf(DefaultWifiPlaces) }
    var inspectedPlace by remember { mutableStateOf<WifiPlaceItem?>(null) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val radarState by liveRadarViewModel.uiState.collectAsStateWithLifecycle()
    val selectedNeed = radarState.selectedNeed
    val measureState by measureViewModel.uiState.collectAsStateWithLifecycle()
    val readiness = radarState.readiness(measureState.isBenchmarkRunning)

    // Pure projection of the ViewModel store: composition never inserts measurements.
    val places = placesWithDistances(measureState.savedSpots.asReversed().mapNotNull { spot ->
        spot.score.toWifiPlace()?.copy(name = spot.spotName, isSaved = spot.isSaved)
    } + demoPlaces, userLocation).mapIndexed { index, place -> place.copy(rank = index + 1) }
    val latestScore = latestMeasurementForNeed(measureState.savedSpots, selectedNeed)?.finalScore
    val toggleSavePlace: (String) -> Unit = { placeId ->
        val measurementId = places.find { it.id == placeId }?.measurement?.measurement?.id
        if (measurementId != null) {
            measureViewModel.toggleSpotSaved(measurementId)
        } else {
            demoPlaces = demoPlaces.map { if (it.id == placeId) it.copy(isSaved = !it.isSaved) else it }
        }
    }

    // Runs for system Back as well as tab buttons. The graph, not a fading-out screen,
    // owns cancellation, so disposing an old screen cannot cancel a newer measurement.
    DisposableEffect(navController, measureViewModel) {
        var previousRoute = navController.currentDestination?.route
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val leavingMeasurement = previousRoute == Screen.NetworkMeasure.route ||
                previousRoute == Screen.MeasureBenchmark.route
            if (leavingMeasurement && destination.route != previousRoute) {
                measureViewModel.cancelBenchmark()
            }
            previousRoute = destination.route
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
            measureViewModel.cancelBenchmark()
        }
    }

    val startCurrentNetworkMeasurement: () -> Unit = {
        inspectedPlace = null
        val locationAtStart = locationProvider.getCurrentLocation().toMeasurementLocation()
        startSelectedMeasurement(liveRadarViewModel, measureViewModel, locationAtStart)
    }

    val refreshUserLocation: () -> Long? = {
        locationProvider.requestSingleUpdate { latestCoord ->
            userLocation = latestCoord
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(locationProvider, lifecycleOwner, radarState.wifiAccess) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            locationProvider.setForeground(true)
            try {
                refreshUserLocation()
                while (isActive) {
                    val latest = locationProvider.getCurrentLocation()
                    userLocation = latest
                    // ADDED: Tự động làm mới vị trí định kỳ (mỗi ~25s) khi đang mở Bản đồ để chấm xanh luôn tươi như Google Maps
                    val onMapScreen = navController.currentDestination?.route == Screen.WifiMap.route
                    val needsRefresh = !latest.isRealFix || (latest.ageMillis ?: 0L) >= 25_000L
                    if (onMapScreen && needsRefresh &&
                        locationProvider.requestState.value.status != LocationRequestStatus.REQUESTING
                    ) {
                        refreshUserLocation()
                    }
                    delay(1000L)
                }
            } finally {
                locationProvider.setForeground(false)
            }
        }
    }
    DisposableEffect(locationProvider) { onDispose { locationProvider.setForeground(false) } }

    // ADDED: Giải mã địa chỉ thật mỗi khi tọa độ thay đổi sang ô mới (~110m), tránh spam Geocoder mỗi giây
    val locationBucketKey = if (userLocation.isRealFix) {
        coordinateCacheKey(userLocation.latitude, userLocation.longitude)
    } else null
    LaunchedEffect(locationBucketKey) {
        resolvedAddress = if (locationBucketKey != null) {
            reverseGeocoder.resolve(userLocation.latitude, userLocation.longitude)
        } else null
    }

    val navigateToTab: (Screen) -> Unit = { targetScreen ->
        navController.navigate(targetScreen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // CHANGED: Safe Area Edge-to-Edge rõ ràng cho Android 15 (statusBarsPadding + navigationBarsPadding)
    Scaffold(
        modifier = modifier,
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            WloBottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { target ->
                    inspectedPlace = null
                    navigateToTab(target)
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Tab 1: Trang chủ (anh1.png)
            composable(Screen.Home.route) {
                HomeScreen(
                    places = places,
                    selectedNeed = selectedNeed,
                    latestScore = latestScore,
                    radarNotice = { RadarObservationNotice(radarState, liveRadarViewModel::refreshHardwareStatus) },
                    readiness = readiness,
                    onOpenAppSettings = onOpenAppSettings,
                    onOpenLocationSettings = onOpenLocationSettings,
                    onOpenWifiSettings = onOpenWifiSettings,
                    onSelectNeed = liveRadarViewModel::selectNeed,
                    onToggleSavePlace = toggleSavePlace,
                    onOpenMap = {
                        navigateToTab(Screen.WifiMap)
                    },
                    onStartMeasureHere = {
                        navigateToTab(Screen.NetworkMeasure)
                        startCurrentNetworkMeasurement()
                    },
                    onPlaceClick = { place ->
                        inspectedPlace = place
                        navigateToTab(Screen.NetworkMeasure)
                    },
                    onNotificationClick = { showNotificationsSheet = true }
                )
            }

            // Tab 2: Bản đồ Wi-Fi thực tế OpenStreetMap + GPS thật (anh2.png)
            composable(Screen.WifiMap.route) {
                WifiMapScreen(
                    places = places,
                    userLocation = userLocation,
                    locationRequest = locationRequest,
                    onRefreshUserLocation = refreshUserLocation,
                    onInspectPlace = { place ->
                        inspectedPlace = place
                        navigateToTab(Screen.NetworkMeasure)
                    },
                    resolvedAddress = resolvedAddress,
                    onMeasureHere = {
                        navigateToTab(Screen.NetworkMeasure)
                        startCurrentNetworkMeasurement()
                    },
                    onSearchAddress = { query -> reverseGeocoder.searchAddress(query) },
                    onNotificationClick = { showNotificationsSheet = true }
                )
            }

            // Tab 3: Đo chất lượng mạng (anh3.png)
            composable(Screen.NetworkMeasure.route) {
                NetworkMeasureScreen(
                    liveRadarViewModel = liveRadarViewModel,
                    measureViewModel = measureViewModel,
                    inspectedPlace = inspectedPlace,
                    onOpenLocationSettings = onOpenLocationSettings,
                    onOpenAppSettings = onOpenAppSettings,
                    onMeasureCurrentNetwork = startCurrentNetworkMeasurement,
                    onOpenWifiSettings = onOpenWifiSettings,
                    onNotificationClick = { showNotificationsSheet = true }
                )
            }

            // Tab 4: Địa điểm đã lưu (anh4.png)
            composable(Screen.SavedPlaces.route) {
                SavedPlacesScreen(
                    sessionSpots = measureState.savedSpots,
                    userLocation = userLocation,
                    onToggleSavedSpot = measureViewModel::toggleSpotSaved,
                    onRemoveSessionSpot = { spotId ->
                        measureViewModel.removeSpotFromHistory(spotId)
                    },
                    onOpenMap = {
                        navigateToTab(Screen.WifiMap)
                    },
                    onPlaceClick = { place ->
                        inspectedPlace = place
                        navigateToTab(Screen.NetworkMeasure)
                    },
                    onNotificationClick = { showNotificationsSheet = true }
                )
            }

            // Tab 5: Cá nhân (anh5.png)
            composable(Screen.Profile.route) {
                ProfileScreen(
                    selectedNeed = selectedNeed,
                    totalMeasurements = measureState.savedSpots.size,
                    onCycleNeed = liveRadarViewModel::cycleNeed,
                    onOpenAppSettings = onOpenAppSettings,
                    onNotificationClick = { showNotificationsSheet = true }
                )
            }

            // Các route phụ trợ tương thích ngược
            composable(Screen.LiveRadar.route) {
                LiveRadarScreen(
                    viewModel = liveRadarViewModel,
                    onNavigateToBenchmark = {
                        val category = liveRadarViewModel.uiState.value.selectedCategory
                        navController.navigate(Screen.MeasureBenchmark.createRoute(category.name))
                        startCurrentNetworkMeasurement()
                    },
                    onOpenLocationSettings = onOpenLocationSettings,
                    onOpenAppSettings = onOpenAppSettings,
                    onOpenWifiSettings = onOpenWifiSettings,
                    readiness = readiness
                )
            }

            composable(
                route = Screen.MeasureBenchmark.route,
                arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
            ) {
                // The legacy path remains routable; a restored path must not reset the shared selection.
                MeasureScreen(
                    radarNotice = { RadarObservationNotice(radarState, liveRadarViewModel::refreshHardwareStatus) },
                    category = if (measureState.isBenchmarkRunning) measureState.selectedCategory
                        else radarState.selectedCategory,
                    viewModel = measureViewModel,
                    onStartMeasurement = startCurrentNetworkMeasurement,
                    readiness = readiness,
                    onOpenAppSettings = onOpenAppSettings,
                    onOpenLocationSettings = onOpenLocationSettings,
                    onOpenWifiSettings = onOpenWifiSettings,
                    onBenchmarkCompleted = {
                        if (navController.currentDestination?.route == Screen.MeasureBenchmark.route) {
                            navController.navigate(Screen.Result.route) {
                                popUpTo(Screen.MeasureBenchmark.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBackToRadar = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Result.route) {
                val completedScore = (measureState.status as? MeasureStatus.Completed)?.score
                if (completedScore != null) {
                    ResultScreen(
                        score = completedScore,
                        viewModel = measureViewModel,
                        onBackToRadar = {
                            navigateToTab(Screen.Home)
                        }
                    )
                }
            }
        }
    }

    // ADDED: BottomSheet thông báo dùng chung khi bấm nút chuông ở cả 5 màn hình
    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            onDismiss = { showNotificationsSheet = false }
        )
    }
}
