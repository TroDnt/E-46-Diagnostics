package com.e46.diagnostics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Live read-only RPM display. Needle animation interpolates between actual ECU samples. */
class AmberTachometer(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val amber = Color.rgb(255, 154, 30)
    private val muted = Color.rgb(112, 69, 32)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var current = 0f
    private var from = 0f
    private var target = 0f
    private var start = 0L
    private var lastSample = 0L
    private var hasSample = false

    fun setRpm(value: Float) {
        if (!value.isFinite()) return
        updateAnimation()
        from = current
        target = value.coerceIn(0f, 7000f)
        start = SystemClock.uptimeMillis()
        lastSample = start
        hasSample = true
        invalidate()
    }

    fun clear() {
        hasSample = false
        current = 0f
        target = 0f
        invalidate()
    }

    private fun updateAnimation() {
        val elapsed = (SystemClock.uptimeMillis() - start).coerceAtLeast(0).toFloat()
        val t = (elapsed / 220f).coerceIn(0f, 1f)
        current = from + (target - from) * (t * t * (3f - 2f * t))
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(width, (width * 0.58f).toInt().coerceAtLeast((155 * density).toInt()))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        updateAnimation()
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h * 0.92f
        val radius = minOf(w * 0.44f, h * 0.80f)
        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = 8f * density
        paint.color = muted
        canvas.drawArc(rect, 180f, 180f, false, paint)
        paint.color = amber
        canvas.drawArc(rect, 180f, 180f * (current / 7000f), false, paint)
        paint.color = Color.rgb(228, 62, 31)
        canvas.drawArc(rect, 180f + 180f * 6000f / 7000f, 180f * 1000f / 7000f, false, paint)
        for (i in 0..28) {
            val angle = Math.toRadians((180.0 + i * 180.0 / 28.0))
            val major = i % 4 == 0
            val inner = radius * if (major) 0.79f else 0.85f
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = if (major) 2.6f * density else 1.2f * density
            paint.color = if (i >= 24) Color.rgb(242, 80, 44) else amber
            canvas.drawLine(cx + cos(angle).toFloat() * inner, cy + sin(angle).toFloat() * inner, cx + cos(angle).toFloat() * radius * 0.93f, cy + sin(angle).toFloat() * radius * 0.93f, paint)
        }
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = amber
        paint.typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD)
        paint.textSize = 15f * density
        for (i in 0..7) {
            val angle = Math.toRadians(180.0 + i * 180.0 / 7.0)
            val r = radius * 0.66f
            canvas.drawText(i.toString(), cx + cos(angle).toFloat() * r, cy + sin(angle).toFloat() * r + 5f * density, paint)
        }
        val fresh = hasSample && SystemClock.uptimeMillis() - lastSample < 2500L
        paint.textSize = 35f * density
        paint.color = if (fresh) amber else Color.rgb(145, 115, 87)
        canvas.drawText(if (fresh) current.toInt().toString() else "—", cx, cy - radius * 0.30f, paint)
        paint.textSize = 12f * density
        canvas.drawText("об/мин", cx, cy - radius * 0.16f, paint)
        if (fresh) {
            val angle = Math.toRadians(180.0 + current / 7000.0 * 180.0)
            paint.strokeWidth = 3.5f * density
            paint.color = amber
            canvas.drawLine(cx, cy, cx + cos(angle).toFloat() * radius * 0.72f, cy + sin(angle).toFloat() * radius * 0.72f, paint)
        }
        if (hasSample && SystemClock.uptimeMillis() - lastSample < 2500L) postInvalidateDelayed(40L)
    }
}
