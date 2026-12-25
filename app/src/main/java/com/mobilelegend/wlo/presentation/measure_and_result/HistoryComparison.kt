package com.mobilelegend.wlo.presentation.measure_and_result

import com.mobilelegend.wlo.domain.model.UseCaseCategory
import com.mobilelegend.wlo.presentation.components.MISSING_METRIC
import com.mobilelegend.wlo.presentation.components.networkName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class HistoryComparisonRow(val spot: SavedSpotItem, val bestLabel: String?)
data class HistoryComparisonGroup(
    val category: UseCaseCategory,
    val rows: List<HistoryComparisonRow>,
    val savedCount: Int
)

/** All history stays visible, but only bookmarked snapshots compete within their own category. */
fun historyComparison(spots: List<SavedSpotItem>): List<HistoryComparisonGroup> =
    UseCaseCategory.values().mapNotNull { category ->
        val group = spots.filter { it.score.category == category }
        if (group.isEmpty()) return@mapNotNull null
        val saved = group.filter { it.isSaved && it.score.measurement != null }
        val highest = saved.maxOfOrNull { it.score.finalScore }
        val winnerSpots = saved.filter { it.score.finalScore == highest }
        val winners = winnerSpots.map { it.id }.toSet()
        // When high-signal 5GHz spots tie on total score (e.g., 98 vs 98), surface the
        // strictly lowest successful TCP latency as a practical secondary decision hint.
        val validWinnerPings = winnerSpots.filter { it.score.pingSuccessful == true && it.score.rawPingMs >= 0 }
        val bestTiePingMs = if (winners.size > 1 && validWinnerPings.size == winnerSpots.size) {
            val minPing = validWinnerPings.minOf { it.score.rawPingMs }
            val maxPing = validWinnerPings.maxOf { it.score.rawPingMs }
            if (minPing < maxPing) minPing else null
        } else null
        val rows = group.sortedWith(compareByDescending<SavedSpotItem> { it.score.finalScore }
            .thenByDescending { it.score.measurement?.measuredAtMillis }
            .thenBy { it.id }).map { spot ->
            val label = when {
                saved.size < 2 || spot.id !in winners -> null
                winners.size == 1 -> "Tốt nhất trong các điểm đã lưu cho nhu cầu này"
                bestTiePingMs != null && spot.score.rawPingMs == bestTiePingMs ->
                    "Đồng điểm cao nhất trong các điểm đã lưu cho nhu cầu này · Độ trễ TCP thấp hơn (${bestTiePingMs} ms)"
                else -> "Đồng điểm cao nhất trong các điểm đã lưu cho nhu cầu này"
            }
            HistoryComparisonRow(spot, label)
        }
        HistoryComparisonGroup(category, rows, saved.size)
    }

data class HistoryMeasurementDetails(
    val categoryTitle: String,
    val ssid: String,
    val bssid: String,
    val measuredAtText: String
)

fun historyMeasurementDetails(
    spot: SavedSpotItem,
    timeZone: TimeZone = TimeZone.getDefault()
): HistoryMeasurementDetails {
    val snapshot = spot.score.measurement
    val time = snapshot?.measuredAtMillis?.let {
        SimpleDateFormat("dd/MM/yyyy HH:mm:ss z", Locale.ROOT).apply { this.timeZone = timeZone }.format(Date(it))
    } ?: MISSING_METRIC
    return HistoryMeasurementDetails(spot.score.category.title, networkName(snapshot?.ssid),
        snapshot?.bssid?.takeIf { it.isNotBlank() } ?: MISSING_METRIC, time)
}
