package com.mobilelegend.wlo.presentation.theme

import androidx.compose.ui.graphics.Color

// CHANGED: Chuẩn hóa bảng màu Light Emerald Green theo chuẩn tương phản WCAG >= 4.5:1 (ui-ux-pro-max)
val AppBackground = Color(0xFFF6F9F7)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSoftGray = Color(0xFFF0F5F2)

val PrimaryGreen = Color(0xFF0E6C50)
val PrimaryGreenDark = Color(0xFF084B37)
val ForestDarkCard = Color(0xFF103C2E)
val ForestDarkCardEnd = Color(0xFF0E5740)

val AccentEmerald = Color(0xFF28C78E)
val LightGreenSurface = Color(0xFFE5F4EE)
val MintBannerSurface = Color(0xFFDDF2E8)
val SelectedNeedBorder = Color(0xFF0E6C50)
val SelectedNeedBg = Color(0xFFECF7F2)

// Màu thẻ thumbnail danh sách quán
val ThumbnailMint = Color(0xFFDCEEE7)
val ThumbnailBlue = Color(0xFFDDEAF0)
val ThumbnailLavender = Color(0xFFE6E4F0)

// Màu tín hiệu & huy hiệu
val SignalGreen = Color(0xFF0E6C50)
val SignalYellow = Color(0xFFC87F1E) // CHANGED: Tăng độ tương phản cho chữ/icon vàng trên nền sáng
val MapPinAmber = Color(0xFFDF9A3B)
val SignalRed = Color(0xFFDC2626)
val NotificationDotOrange = Color(0xFFEA580C)

// Nút nổi "Đo Wi-Fi tại đây"
val DarkFabBackground = Color(0xFF14221D)

// CHANGED: Nâng độ tương phản chữ đạt chuẩn WCAG AA (>= 4.5:1 trên nền trắng & nền sáng)
val TextPrimary = Color(0xFF111C18)      // ~16.8:1
val TextSecondary = Color(0xFF4A5852)    // ~7.2:1
val TextMuted = Color(0xFF5D6B65)        // ~5.4:1 (thay #9AA5A0 chỉ đạt 2.56:1)

val CardBorder = Color(0xFFE2ECE6)
val DividerLight = Color(0xFFEAF1ED)

// Các biến alias tương thích ngược với các component cũ
val DarkBackground = AppBackground
val SurfaceDark = SurfaceWhite
val SurfaceDarkElevated = LightGreenSurface
val PrimaryBlue = PrimaryGreen
val PrimaryBlueVariant = PrimaryGreenDark
val SecondaryTeal = AccentEmerald
