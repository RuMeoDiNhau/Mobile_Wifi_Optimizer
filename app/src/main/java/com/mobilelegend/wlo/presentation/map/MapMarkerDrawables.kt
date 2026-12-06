package com.mobilelegend.wlo.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable

/**
 * Tạo Drawable chấm tròn xanh định vị GPS của người dùng có vòng hào quang mờ.
 */
internal fun createUserGpsDotDrawable(context: Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (44f * density).toInt().coerceAtLeast(44)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(46, 59, 130, 246)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, sizePx * 0.48f, haloPaint)

    val whiteRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, sizePx * 0.23f, whiteRingPaint)

    val blueDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(37, 99, 235)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, sizePx * 0.15f, blueDotPaint)

    return BitmapDrawable(context.resources, bitmap)
}

/**
 * Tạo Drawable ghim giọt nước (Teardrop Marker) hiển thị điểm số Wi-Fi sắc nét trên MapView.
 */
internal fun createTeardropPinDrawable(
    context: Context,
    score: Int,
    fillColor: Int,
    isSelected: Boolean
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val dpSize = if (isSelected) 60f else 48f
    val sizePx = (dpSize * density).toInt().coerceAtLeast(48)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val w = sizePx.toFloat()
    val h = sizePx.toFloat()
    val cx = w / 2f
    val cy = h * 0.43f
    val r = w * 0.40f

    val path = AndroidPath().apply {
        moveTo(cx, h * 0.93f)
        cubicTo(
            cx - r * 0.55f, h * 0.77f,
            cx - r, cy + r * 0.35f,
            cx - r, cy
        )
        cubicTo(
            cx - r, cy - r * 0.56f,
            cx - r * 0.56f, cy - r,
            cx, cy - r
        )
        cubicTo(
            cx + r * 0.56f, cy - r,
            cx + r, cy - r * 0.56f,
            cx + r, cy
        )
        cubicTo(
            cx + r, cy + r * 0.35f,
            cx + r * 0.55f, h * 0.77f,
            cx, h * 0.93f
        )
        close()
    }

    // Đổ bóng nhẹ dưới ghim
    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(36, 0, 0, 0)
        style = Paint.Style.FILL
    }
    canvas.save()
    canvas.translate(0f, 2f * density)
    canvas.drawPath(path, shadowPaint)
    canvas.restore()

    // Tô nền màu ghim
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    canvas.drawPath(path, fillPaint)

    // Viền trắng bao ngoài
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.STROKE
        strokeWidth = (if (isSelected) 3.2f else 2.5f) * density
    }
    canvas.drawPath(path, borderPaint)

    // Vẽ biểu tượng sóng Wi-Fi nhỏ phía trên điểm số nếu ghim đang được chọn
    if (isSelected) {
        val wifiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
            strokeCap = Paint.Cap.ROUND
        }
        val wifiCenterY = cy - r * 0.24f
        val arc1 = RectF(cx - 6f * density, wifiCenterY - 5f * density, cx + 6f * density, wifiCenterY + 7f * density)
        val arc2 = RectF(cx - 3.5f * density, wifiCenterY - 2.5f * density, cx + 3.5f * density, wifiCenterY + 4.5f * density)
        canvas.drawArc(arc1, 225f, 90f, false, wifiPaint)
        canvas.drawArc(arc2, 225f, 90f, false, wifiPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, wifiCenterY + 2.2f * density, 1.2f * density, dotPaint)
    }

    // Vẽ điểm số ở giữa ghim
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = (if (isSelected) 13.5f else 12f) * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    val textOffsetY = if (isSelected) cy + r * 0.36f else cy + r * 0.22f
    canvas.drawText(score.toString(), cx, textOffsetY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}
