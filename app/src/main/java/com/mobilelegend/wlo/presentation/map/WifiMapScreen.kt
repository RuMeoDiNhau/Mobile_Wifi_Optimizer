package com.mobilelegend.wlo.presentation.map

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mobilelegend.wlo.data.sensor.UserGeoCoordinate
import com.mobilelegend.wlo.data.sensor.LocationRequestState
import com.mobilelegend.wlo.data.sensor.LocationRequestStatus
import com.mobilelegend.wlo.data.sensor.DEFAULT_MAP_LAT
import com.mobilelegend.wlo.data.sensor.DEFAULT_MAP_LON
import com.mobilelegend.wlo.data.sensor.SearchedMapLocation
import com.mobilelegend.wlo.data.sensor.formatCoordinatePair
import com.mobilelegend.wlo.presentation.components.AppTopHeader
import com.mobilelegend.wlo.presentation.components.WifiPlaceItem
import com.mobilelegend.wlo.presentation.components.WloSearchBar
import com.mobilelegend.wlo.presentation.components.linkSpeedText
import com.mobilelegend.wlo.presentation.components.pingText
import com.mobilelegend.wlo.presentation.theme.AccentEmerald
import com.mobilelegend.wlo.presentation.theme.AppBackground
import com.mobilelegend.wlo.presentation.theme.CardBorder
import com.mobilelegend.wlo.presentation.theme.MapPinAmber
import com.mobilelegend.wlo.presentation.theme.PrimaryGreen
import com.mobilelegend.wlo.presentation.theme.SurfaceWhite
import com.mobilelegend.wlo.presentation.theme.TextMuted
import com.mobilelegend.wlo.presentation.theme.TextPrimary
import com.mobilelegend.wlo.presentation.theme.TextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

// ADDED: Offset tâm camera xuống dưới nhẹ để ghim được chọn hiển thị thoáng ở nửa trên, không bị thẻ đáy che khuất
private const val MAP_CAMERA_BOTTOM_CARD_LAT_OFFSET = -0.0014

@Composable
fun WifiMapScreen(
    places: List<WifiPlaceItem>,
    userLocation: UserGeoCoordinate,
    locationRequest: LocationRequestState,
    onRefreshUserLocation: () -> Long?,
    onInspectPlace: (WifiPlaceItem) -> Unit,
    modifier: Modifier = Modifier,
    resolvedAddress: String? = null,
    onMeasureHere: () -> Unit = {},
    onSearchAddress: suspend (String) -> SearchedMapLocation? = { null },
    hasUnreadNotification: Boolean = false,
    onNotificationClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MapFilterChip.ALL) }
    var selectedPlaceId by remember { mutableStateOf<String?>(null) }
    // ADDED: Cho phép đóng thẻ thông tin điểm đo và thẻ trạng thái rỗng để quan sát toàn bộ bản đồ
    var isPlaceCardDismissed by remember { mutableStateOf(false) }
    var isEmptyCardDismissed by remember { mutableStateOf(false) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var showDemo by remember { mutableStateOf(false) }
    var pendingLocationFocus by remember { mutableStateOf<Long?>(null) }
    // ADDED: Trạng thái Google-Maps-style (lớp bản đồ đường phố/vệ tinh, Follow-Me bám vị trí, kết quả tìm địa chỉ thật)
    var mapLayerStyle by remember { mutableStateOf(MapLayerStyle.STREET) }
    var isFollowingUser by remember { mutableStateOf(true) }
    var searchedLocation by remember { mutableStateOf<SearchedMapLocation?>(null) }
    // CHANGED: Dùng cửa sổ thời gian thay cho boolean để không bị onScroll của animateTo (async 550-650ms) tắt oan Follow-Me
    var ignoreScrollUntilMs by remember { mutableLongStateOf(0L) }
    val animateCameraTo: (MapView?, GeoPoint, Double, Long) -> Unit = { mv, target, zoom, durationMs ->
        if (mv != null) {
            ignoreScrollUntilMs = SystemClock.elapsedRealtime() + durationMs + 150L
            mv.controller.animateTo(target, zoom, durationMs)
        }
    }
    // ADDED: Lưu chữ ký lần vẽ overlay gần nhất để không xóa/vẽ lại ghim mỗi 1 giây khi ageMillis tăng
    var lastOverlaySignature by remember { mutableStateOf<Any?>(null) }

    // CHANGED: Load OSMdroid cache đúng chuẩn Android 10+ và tự bay camera về GPS thật ngay khi mở tab Bản đồ
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = context.packageName
        pendingLocationFocus = onRefreshUserLocation()
    }

    val content = remember(places, searchQuery, selectedFilter, showDemo, selectedPlaceId, isPlaceCardDismissed) {
        mapContent(places, searchQuery, selectedFilter, showDemo, selectedPlaceId, isPlaceCardDismissed)
    }
    val filteredPlaces = content.places
    val selectedPlace = content.selectedPlace
    val isEmptyCardVisible = content.emptyMessage != null && !isEmptyCardDismissed
    val isBottomCardVisible = selectedPlace != null || isEmptyCardVisible
    val cameraLatOffset = if (isBottomCardVisible) MAP_CAMERA_BOTTOM_CARD_LAT_OFFSET else 0.0
    val hasSelectedPlaceState = rememberUpdatedState(selectedPlace != null)
    val hasEmptyCardState = rememberUpdatedState(isEmptyCardVisible)

    LaunchedEffect(content.emptyMessage) {
        isEmptyCardDismissed = false
    }

    // CHANGED: Tự động bay camera kèm offset để ghim được chọn không bị thẻ nổi che mất
    LaunchedEffect(selectedPlace?.id, selectedPlace?.latitude, selectedPlace?.longitude, mapViewRef) {
        selectedPlaceId = selectedPlace?.id
        selectedPlace?.let {
            isFollowingUser = false
            animateCameraTo(
                mapViewRef,
                GeoPoint(it.latitude + MAP_CAMERA_BOTTOM_CARD_LAT_OFFSET, it.longitude),
                16.3,
                550L
            )
        }
    }
    // ADDED: Đổi lớp bản đồ Carto Voyager <-> OSM Chi tiết mượt mà
    LaunchedEffect(mapLayerStyle, mapViewRef) {
        mapViewRef?.let { mv ->
            mv.setTileSource(tileSourceFor(mapLayerStyle))
            mv.overlayManager.tilesOverlay.setColorFilter(null)
            mv.invalidate()
        }
    }
    // ADDED: Chế độ Follow-Me tự động bám theo chấm xanh GPS khi tọa độ thật thay đổi
    LaunchedEffect(isFollowingUser, userLocation.isRealFix, userLocation.latitude, userLocation.longitude, mapViewRef) {
        if (!isFollowingUser || !userLocation.isRealFix) return@LaunchedEffect
        animateCameraTo(
            mapViewRef,
            GeoPoint(userLocation.latitude + cameraLatOffset, userLocation.longitude),
            16.5,
            550L
        )
    }
    LaunchedEffect(pendingLocationFocus, locationRequest, userLocation, mapViewRef) {
        val mapView = mapViewRef
        val requestedId = pendingLocationFocus ?: return@LaunchedEffect
        if (locationRequest.id < requestedId) return@LaunchedEffect
        if (locationRequest.id == requestedId && locationRequest.status == LocationRequestStatus.REQUESTING) {
            return@LaunchedEffect
        }
        if (locationRequest.id == requestedId && locationRequest.status == LocationRequestStatus.UPDATED &&
            userLocation.isRealFix) {
            if (mapView == null) return@LaunchedEffect
            animateCameraTo(
                mapView,
                GeoPoint(userLocation.latitude + cameraLatOffset, userLocation.longitude),
                16.5,
                650L
            )
        }
        pendingLocationFocus = null
    }

    DisposableEffect(Unit) {
        onDispose {
            mapViewRef?.onPause()
            mapViewRef?.onDetach()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 20.dp)
            .padding(top = 18.dp, bottom = 14.dp)
    ) {
        // 1. Header
        AppTopHeader(
            overline = "KHÁM PHÁ XUNG QUANH",
            title = "Bản đồ Wi-Fi",
            hasUnreadNotification = hasUnreadNotification,
            onNotificationClick = onNotificationClick
        )
        // ADDED: Hiển thị địa chỉ thật (Reverse Geocoding) hoặc tọa độ GPS thật để xác nhận vị trí hiện tại
        if (userLocation.isRealFix) {
            val locationLabel = resolvedAddress
                ?: "Tọa độ thật: ${formatCoordinatePair(userLocation.latitude, userLocation.longitude)}"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = locationLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        }
        Text(userLocation.statusText, fontSize = 12.sp, color = TextSecondary)
        Text(locationRequest.status.message, fontSize = 12.sp, color = TextSecondary)
        Text(
            if (showDemo) "Đang xem dữ liệu minh họa · Ẩn" else "Hiện dữ liệu minh họa",
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) { showDemo = !showDemo }
                .padding(vertical = 8.dp, horizontal = 2.dp),
            color = PrimaryGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Search Bar dùng chung chuẩn ui-ux-pro-max + Tìm kiếm địa điểm thật (Forward Geocoding)
        WloSearchBar(
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
                if (it.isBlank()) searchedLocation = null
            },
            placeholder = "Tìm địa chỉ hoặc điểm Wi-Fi...",
            trailingLocationAction = {
                val q = searchQuery.trim()
                if (q.length >= 2) {
                    coroutineScope.launch {
                        val found = onSearchAddress(q)
                        if (found != null) {
                            searchedLocation = found
                            isFollowingUser = false
                            animateCameraTo(
                                mapViewRef,
                                GeoPoint(found.latitude + cameraLatOffset, found.longitude),
                                16.5,
                                600L
                            )
                        }
                    }
                } else {
                    isFollowingUser = true
                    searchedLocation = null
                    pendingLocationFocus = onRefreshUserLocation()
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Filter Chips Row (vùng chạm >= 40dp, animation mượt)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapFilterChip.values().forEach { chip ->
                val isSelected = chip == selectedFilter
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) PrimaryGreen else SurfaceWhite,
                    animationSpec = tween(180),
                    label = "MapChipBg"
                )
                val chipTextColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else TextSecondary,
                    animationSpec = tween(180),
                    label = "MapChipText"
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(50))
                        .background(chipBg)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) PrimaryGreen else CardBorder,
                            shape = RoundedCornerShape(50)
                        )
                        .semantics {
                            selected = isSelected
                            contentDescription = "Lọc ${chip.label}"
                        }
                        .clickable(role = Role.Tab) { selectedFilter = chip }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chip.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipTextColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Khung Bản đồ thực tế OpenStreetMap (OSMdroid)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFFEAF1ED))
                .border(2.dp, SurfaceWhite, RoundedCornerShape(26.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    Configuration.getInstance().load(
                        ctx,
                        ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
                    )
                    Configuration.getInstance().userAgentValue = ctx.packageName
                    MapView(ctx).apply {
                        // CHANGED: Dùng Carto Voyager sắc nét kiểu Google Maps mặc định (không phủ filter làm mờ tên đường)
                        setTileSource(tileSourceFor(mapLayerStyle))
                        setMultiTouchControls(true)
                        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        minZoomLevel = 4.0
                        maxZoomLevel = 19.5

                        // ADDED: Nhả Follow-Me chỉ khi người dùng tự kéo bản đồ ngoài cửa sổ animation camera
                        addMapListener(object : MapListener {
                            override fun onScroll(event: ScrollEvent?): Boolean {
                                if (event != null && shouldReleaseFollowOnScroll(
                                        SystemClock.elapsedRealtime(),
                                        ignoreScrollUntilMs,
                                        event.x,
                                        event.y
                                    )
                                ) {
                                    isFollowingUser = false
                                }
                                return false
                            }

                            override fun onZoom(event: ZoomEvent?): Boolean = false
                        })

                        controller.setZoom(16.5)
                        controller.setCenter(
                            if (userLocation.isRealFix) {
                                GeoPoint(
                                    userLocation.latitude + MAP_CAMERA_BOTTOM_CARD_LAT_OFFSET,
                                    userLocation.longitude
                                )
                            } else {
                                GeoPoint(DEFAULT_MAP_LAT, DEFAULT_MAP_LON)
                            }
                        )
                        onResume()
                        mapViewRef = this
                    }
                },
                update = { mapView ->
                    // CHANGED: Chỉ cập nhật lại overlays khi tọa độ GPS, sai số, kết quả tìm kiếm hoặc danh sách điểm thay đổi
                    val accuracyRadius = clampAccuracyRadiusMeters(userLocation.accuracyMeters)
                    val overlaySignature = listOf(
                        userLocation.isRealFix,
                        userLocation.latitude,
                        userLocation.longitude,
                        accuracyRadius,
                        searchedLocation,
                        filteredPlaces,
                        selectedPlace?.id
                    )
                    if (lastOverlaySignature == overlaySignature) return@AndroidView
                    lastOverlaySignature = overlaySignature

                    mapView.overlays.clear()

                    // 1. Vòng tròn bán kính sai số GPS thật (Google-Maps-style Accuracy Halo) + Chấm xanh định vị
                    if (userLocation.isRealFix) {
                        val userGeoPoint = GeoPoint(userLocation.latitude, userLocation.longitude)
                        accuracyRadius?.let { radiusMeters ->
                            val accuracyCircle = Polygon(mapView).apply {
                                points = Polygon.pointsAsCircle(userGeoPoint, radiusMeters)
                                fillPaint.color = AndroidColor.argb(38, 37, 99, 235)
                                outlinePaint.color = AndroidColor.argb(120, 37, 99, 235)
                                outlinePaint.strokeWidth = 2f
                            }
                            mapView.overlays.add(accuracyCircle)
                        }
                    }

                    // ADDED: Chạm vùng trống trên bản đồ tự đóng thẻ thông tin/thẻ rỗng (đặt trước các Marker để không chặn sự kiện bấm ghim)
                    mapView.overlays.add(
                        MapEventsOverlay(object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                var dismissedAny = false
                                if (hasSelectedPlaceState.value) {
                                    isPlaceCardDismissed = true
                                    selectedPlaceId = null
                                    dismissedAny = true
                                }
                                if (hasEmptyCardState.value) {
                                    isEmptyCardDismissed = true
                                    dismissedAny = true
                                }
                                return dismissedAny
                            }

                            override fun longPressHelper(p: GeoPoint?): Boolean = false
                        })
                    )

                    if (userLocation.isRealFix) {
                        val userGeoPoint = GeoPoint(userLocation.latitude, userLocation.longitude)
                        val userMarker = Marker(mapView).apply {
                            position = userGeoPoint
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = createUserGpsDotDrawable(context)
                            title = resolvedAddress ?: userLocation.statusText
                            setOnMarkerClickListener { _, _ ->
                                isFollowingUser = true
                                animateCameraTo(
                                    mapView,
                                    GeoPoint(
                                        position.latitude + cameraLatOffset,
                                        position.longitude
                                    ),
                                    16.5,
                                    500L
                                )
                                true
                            }
                        }
                        mapView.overlays.add(userMarker)
                    }

                    // 1b. Ghim kết quả tìm kiếm địa điểm thật (nếu có)
                    searchedLocation?.let { found ->
                        val searchMarker = Marker(mapView).apply {
                            position = GeoPoint(found.latitude, found.longitude)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = found.displayName
                        }
                        mapView.overlays.add(searchMarker)
                    }

                    // 2. Các ghim điểm số Wi-Fi (vẽ ghim đang chọn sau cùng để nổi lên trên cùng)
                    val sortedForRender = filteredPlaces.sortedBy { it.id == selectedPlace?.id }
                    sortedForRender.forEach { place ->
                        val isSelectedPin = place.id == selectedPlace?.id
                        val pinHexColor = when {
                            place.isDemo -> AndroidColor.GRAY
                            place.score >= 92 -> AndroidColor.parseColor("#0E6C50")
                            place.score >= 85 -> AndroidColor.parseColor("#499377")
                            else -> AndroidColor.parseColor("#DF9A3B")
                        }

                        val marker = Marker(mapView).apply {
                            position = GeoPoint(place.latitude, place.longitude)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            icon = createTeardropPinDrawable(
                                context = context,
                                score = place.score,
                                fillColor = pinHexColor,
                                isSelected = isSelectedPin
                            )
                            title = if (place.isDemo) "Minh họa: ${place.name}" else place.name
                            setOnMarkerClickListener { _, _ ->
                                isPlaceCardDismissed = false
                                selectedPlaceId = place.id
                                isFollowingUser = false
                                animateCameraTo(
                                    mapView,
                                    GeoPoint(
                                        position.latitude + MAP_CAMERA_BOTTOM_CARD_LAT_OFFSET,
                                        position.longitude
                                    ),
                                    16.3,
                                    500L
                                )
                                true
                            }
                        }
                        mapView.overlays.add(marker)
                    }

                    mapView.invalidate()
                }
            )

            // Legend góc trên bên trái ("• Tốt  • Trung bình")
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(50),
                color = SurfaceWhite,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Tốt",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MapPinAmber)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Trung bình",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // CHANGED: Cụm điều khiển kiểu Google Maps (My Location Follow-Me, Chuyển lớp bản đồ, Zoom +/-) chuẩn 48.dp
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Định vị GPS của tôi" }
                        .clickable(role = Role.Button) {
                            isFollowingUser = true
                            searchedLocation = null
                            pendingLocationFocus = onRefreshUserLocation()
                            if (userLocation.isRealFix) {
                                animateCameraTo(
                                    mapViewRef,
                                    GeoPoint(
                                        userLocation.latitude + cameraLatOffset,
                                        userLocation.longitude
                                    ),
                                    16.5,
                                    550L
                                )
                            }
                        },
                    shape = RoundedCornerShape(15.dp),
                    color = if (isFollowingUser) PrimaryGreen else SurfaceWhite,
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = if (isFollowingUser) Color.White else PrimaryGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = "Đổi kiểu bản đồ ${mapLayerStyle.label}" }
                        .clickable(role = Role.Button) {
                            mapLayerStyle = if (mapLayerStyle == MapLayerStyle.STREET) {
                                MapLayerStyle.SATELLITE
                            } else {
                                MapLayerStyle.STREET
                            }
                        },
                    shape = RoundedCornerShape(15.dp),
                    color = SurfaceWhite,
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = SurfaceWhite,
                    shadowElevation = 4.dp
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = "Phóng to bản đồ" }
                                .clickable(role = Role.Button) { mapViewRef?.controller?.zoomIn() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.width(28.dp),
                            color = CardBorder
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = "Thu nhỏ bản đồ" }
                                .clickable(role = Role.Button) { mapViewRef?.controller?.zoomOut() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // CHANGED: Thẻ trạng thái rỗng dưới đáy bản đồ có nút X đóng thẻ và nút hành động đo Wi-Fi
            if (isEmptyCardVisible) content.emptyMessage?.let { message ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = message,
                                color = TextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 4.dp, end = 6.dp)
                            )
                            MapCardCloseButton(
                                contentDescription = "Đóng thông báo bản đồ",
                                onClick = { isEmptyCardDismissed = true }
                            )
                        }
                        Button(
                            onClick = onMeasureHere,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Text(
                                text = "Đo Wi-Fi tại vị trí này",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            if (selectedPlace != null) {
                // CHANGED: Đồng bộ màu chấm trạng thái và nhãn điểm theo cùng ngưỡng màu của ghim trên bản đồ
                val statusDotColor = when {
                    selectedPlace.isDemo -> TextMuted
                    selectedPlace.score >= 85 -> AccentEmerald
                    else -> MapPinAmber
                }
                val statusTextColor = when {
                    selectedPlace.isDemo -> TextMuted
                    selectedPlace.score >= 85 -> PrimaryGreen
                    else -> Color(0xFFB4690E)
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = SurfaceWhite,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusDotColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedPlace.isDemo) "DỮ LIỆU MINH HỌA" else "${selectedPlace.score} · ${selectedPlace.qualityLabel}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusTextColor
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedPlace.distanceText,
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                MapCardCloseButton(
                                    contentDescription = "Đóng thẻ thông tin điểm Wi-Fi",
                                    onClick = {
                                        isPlaceCardDismissed = true
                                        selectedPlaceId = null
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = selectedPlace.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            if (selectedPlace.isDemo) "Không dùng để khuyến nghị kết nối thực tế" else selectedPlace.district,
                            fontSize = 12.sp, color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Liên kết Wi-Fi: ${linkSpeedText(selectedPlace.linkSpeedMbps)} · ${pingText(selectedPlace.pingMs, selectedPlace.pingSuccessful)}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { onInspectPlace(selectedPlace) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                text = "Xem chi tiết",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapCardCloseButton(
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AppBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
