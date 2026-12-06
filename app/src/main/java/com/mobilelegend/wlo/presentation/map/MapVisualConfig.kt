package com.mobilelegend.wlo.presentation.map

import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.MapTileIndex

/**
 * ADDED: Các lớp bản đồ hỗ trợ chuyển đổi nhanh kiểu Google Maps (miễn phí 100%, không cần API Key):
 * - STREET: Bản đồ đường phố Esri World Street Map sáng, sạch, tên đường rõ nét, ổn định (không bị lỗi DNS OSM).
 * - SATELLITE: Ảnh vệ tinh Esri World Imagery sắc nét giống chế độ Vệ tinh của Google Maps.
 */
enum class MapLayerStyle(val label: String) {
    STREET("Đường phố"),
    SATELLITE("Vệ tinh")
}

private val EsriWorldStreetTileSource: ITileSource = object : OnlineTileSourceBase(
    "EsriWorldStreetMap",
    0,
    19,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"),
    "Tiles © Esri"
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        return baseUrl +
            MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" +
            MapTileIndex.getX(pMapTileIndex)
    }
}

private val EsriWorldImageryTileSource: ITileSource = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    0,
    19,
    256,
    "",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"),
    "Tiles © Esri"
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        return baseUrl +
            MapTileIndex.getZoom(pMapTileIndex) + "/" +
            MapTileIndex.getY(pMapTileIndex) + "/" +
            MapTileIndex.getX(pMapTileIndex)
    }
}

fun tileSourceFor(style: MapLayerStyle): ITileSource = when (style) {
    MapLayerStyle.STREET -> EsriWorldStreetTileSource
    MapLayerStyle.SATELLITE -> EsriWorldImageryTileSource
}

/**
 * ADDED: Chuẩn hóa bán kính vòng tròn sai số GPS (mét) để vẽ trực quan trên bản đồ.
 * Trả về null nếu dữ liệu sai số không hợp lệ.
 */
fun clampAccuracyRadiusMeters(accuracyMeters: Float?): Double? {
    val valid = accuracyMeters?.takeIf { it.isFinite() && it > 0f } ?: return null
    return valid.toDouble().coerceIn(5.0, 250.0)
}

/**
 * ADDED: Chỉ nhả chế độ Follow-Me khi người dùng tự kéo bản đồ ngoài cửa sổ thời gian animation camera.
 */
fun shouldReleaseFollowOnScroll(
    nowMs: Long,
    ignoreUntilMs: Long,
    dx: Int,
    dy: Int
): Boolean = nowMs >= ignoreUntilMs && (dx != 0 || dy != 0)
