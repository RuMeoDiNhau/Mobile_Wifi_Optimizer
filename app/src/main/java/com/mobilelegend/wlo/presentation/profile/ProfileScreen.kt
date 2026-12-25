package com.mobilelegend.wlo.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mobilelegend.wlo.presentation.components.AppTopHeader
import com.mobilelegend.wlo.presentation.components.WifiNeedOption
import com.mobilelegend.wlo.presentation.theme.AccentEmerald
import com.mobilelegend.wlo.presentation.theme.AppBackground
import com.mobilelegend.wlo.presentation.theme.CardBorder
import com.mobilelegend.wlo.presentation.theme.DividerLight
import com.mobilelegend.wlo.presentation.theme.ForestDarkCard
import com.mobilelegend.wlo.presentation.theme.ForestDarkCardEnd
import com.mobilelegend.wlo.presentation.theme.LightGreenSurface
import com.mobilelegend.wlo.presentation.theme.PrimaryGreen
import com.mobilelegend.wlo.presentation.theme.SurfaceWhite
import com.mobilelegend.wlo.presentation.theme.TextMuted
import com.mobilelegend.wlo.presentation.theme.TextPrimary
import com.mobilelegend.wlo.presentation.theme.TextSecondary

private data class SessionLevel(
    val number: String,
    val title: String,
    val hint: String,
    val progress: Float
)

@Composable
fun ProfileScreen(
    selectedNeed: WifiNeedOption,
    totalMeasurements: Int,
    savedCount: Int,
    bestScore: Int?,
    analyticsAvailable: Boolean,
    analyticsEnabled: Boolean,
    onAnalyticsChanged: (Boolean) -> Unit,
    onCycleNeed: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
    hasUnreadNotification: Boolean = false,
    onNotificationClick: () -> Unit = {}
) {
    var showAccountDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val level = when {
        totalMeasurements >= 6 -> SessionLevel("04", "Chuyên gia tối ưu Wi-Fi", "Bạn đã đo $totalMeasurements vị trí trong phiên này", 1f)
        totalMeasurements >= 3 -> SessionLevel("03", "Nhà khám phá Wi-Fi", "Thêm ${6 - totalMeasurements} lượt đo để đạt cấp 04", (totalMeasurements - 3) / 3f)
        totalMeasurements >= 1 -> SessionLevel("02", "Người đo thực địa", "Thêm ${3 - totalMeasurements} lượt đo để đạt cấp 03", totalMeasurements / 3f)
        else -> SessionLevel("01", "Người mới bắt đầu", "Đo 1 vị trí Wi-Fi để bắt đầu so sánh", 0.08f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        // 1. Header
        AppTopHeader(
            overline = "PHIÊN CỤC BỘ",
            title = "Cá nhân",
            hasUnreadNotification = hasUnreadNotification,
            onNotificationClick = onNotificationClick
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Thẻ Thông tin phiên (không yêu cầu đăng nhập)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = 0.03f),
                    spotColor = Color.Black.copy(alpha = 0.05f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceWhite)
                .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
                .clickable { showAccountDialog = true }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PrimaryGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "WLO",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Phiên đo cục bộ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Không cần tài khoản · Lưu trong phiên",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Thẻ tiến độ đo trong phiên (tính động theo số lượt đo thật)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = ForestDarkCard.copy(alpha = 0.25f),
                    spotColor = ForestDarkCard.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ForestDarkCard,
                            ForestDarkCardEnd
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TIẾN ĐỘ PHIÊN ĐO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = AccentEmerald
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = level.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = level.hint,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = level.number,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(level.progress.coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(AccentEmerald)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Thẻ Thống kê 3 Cột thực tế từ phiên đo hiện tại
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = 0.03f),
                    spotColor = Color.Black.copy(alpha = 0.05f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(SurfaceWhite)
                .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
                .padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStatColumn(
                value = "$totalMeasurements",
                label = "Lượt đo",
                modifier = Modifier.weight(1f)
            )
            VerticalStatDivider()
            ProfileStatColumn(
                value = "$savedCount",
                label = "Đã lưu",
                modifier = Modifier.weight(1f)
            )
            VerticalStatDivider()
            ProfileStatColumn(
                value = bestScore?.let { "$it" } ?: "—",
                label = "Điểm cao nhất",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // 5. Danh sách "Cài đặt"
        Text(
            text = "Cài đặt",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        ProfileSettingRow(
            icon = Icons.Outlined.LocationOn,
            title = "Quyền vị trí",
            subtitle = "Xem và đổi trong cài đặt Android",
            onClick = onOpenAppSettings
        )
        SettingRowDivider()

        ProfileSettingRow(
            icon = Icons.Outlined.Notifications,
            title = "Chia sẻ thống kê phép đo",
            subtitle = when {
                !analyticsAvailable -> "Chưa cấu hình máy chủ ở bản build này"
                analyticsEnabled -> "Đang bật · Chạm để tắt"
                else -> "Đang tắt · Chạm để bật"
            },
            onClick = { if (analyticsAvailable) onAnalyticsChanged(!analyticsEnabled) }
        )
        SettingRowDivider()

        ProfileSettingRow(
            icon = Icons.Outlined.WorkOutline,
            title = "Nhu cầu mặc định",
            subtitle = selectedNeed.label,
            onClick = onCycleNeed
        )
        SettingRowDivider()

        ProfileSettingRow(
            icon = Icons.Outlined.PersonOutline,
            title = "Quyền riêng tư & Dữ liệu",
            subtitle = "Lịch sử đo chỉ lưu trong phiên trên máy",
            onClick = { showPrivacyDialog = true }
        )
        SettingRowDivider()
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(text = "Thông tin phiên cục bộ", fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Text(
                    text = "Ứng dụng hoạt động không cần tài khoản.\nCấp độ hiện tại: ${level.title} (Cấp ${level.number})\nTổng lượt đo trong phiên: $totalMeasurements lượt\nSố vị trí đang lưu: $savedCount vị trí.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 21.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text(text = "Đóng", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(text = "Quyền riêng tư & Dữ liệu", fontWeight = FontWeight.Bold, color = TextPrimary)
            },
            text = {
                Text(
                    text = "Ứng dụng dùng quyền Vị trí để đọc thông tin Wi-Fi và hiển thị bản đồ. Lịch sử đo chỉ có trong phiên trên máy. Dịch vụ gợi ý nhận nhu cầu và điểm khi bạn xem kết quả. Nếu bạn bật chia sẻ thống kê, dịch vụ nhận loại sự kiện đo và nhu cầu. Wi-Fi Optimizer không gửi SSID, BSSID, tọa độ hoặc lịch sử đo tới hai API này.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 21.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text(text = "Đã hiểu", fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextMuted
        )
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(DividerLight)
    )
}

@Composable
private fun ProfileSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LightGreenSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = PrimaryGreen,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingRowDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerLight)
    )
}
