package com.jootaanim.bigclock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 큰 아날로그 시계 — 화면 크기에 맞춰 정사각형으로 커지고, 시·분·초침을 그린다.
 */
class AnalogClockView(context: Context) : View(context) {

    var hour: Int = 0
    var minute: Int = 0
    var second: Int = 0

    var ringColor: Int = 0xFFC9D3DF.toInt()
    var tickColor: Int = 0xFF0B1220.toInt()
    var hourHandColor: Int = 0xFF0B1220.toInt()
    var minuteHandColor: Int = 0xFF1F6FEB.toInt()
    var secondHandColor: Int = 0xFFE5484D.toInt()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun setTime(h: Int, m: Int, s: Int) {
        if (hour == h && minute == m && second == s) return
        hour = h
        minute = m
        second = s
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val size = if (w <= 0 || h <= 0) min(w, h).coerceAtLeast(0) else min(w, h)
        setMeasuredDimension(size, size)
    }

    private fun drawHand(canvas: Canvas, cx: Float, cy: Float, angleDeg: Float, length: Float, width: Float, color: Int) {
        paint.color = color
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        val rad = Math.toRadians(angleDeg.toDouble())
        val dx = sin(rad).toFloat()
        val dy = -cos(rad).toFloat()
        canvas.drawLine(cx, cy, cx + dx * length, cy + dy * length, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val cx = w / 2f
        val cy = h / 2f
        val r = min(w, h) / 2f * 0.9f

        // 바깥 링
        paint.style = Paint.Style.STROKE
        paint.color = ringColor
        paint.strokeWidth = r * 0.045f
        canvas.drawCircle(cx, cy, r, paint)

        // 60분 눈금(5분마다 굵게)
        for (i in 0 until 60) {
            val major = i % 5 == 0
            val angle = Math.toRadians((i * 6).toDouble())
            val dx = sin(angle).toFloat()
            val dy = -cos(angle).toFloat()
            val outer = r * 0.9f
            val inner = if (major) r * 0.78f else r * 0.855f
            paint.color = if (major) tickColor else ringColor
            paint.strokeWidth = if (major) r * 0.04f else r * 0.014f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(cx + dx * inner, cy + dy * inner, cx + dx * outer, cy + dy * outer, paint)
        }

        // 시침·분침·초침
        val secAngle = second * 6f
        val minAngle = minute * 6f + second * 0.1f
        val hourAngle = (hour % 12) * 30f + minute * 0.5f + second / 120f
        drawHand(canvas, cx, cy, hourAngle, r * 0.48f, r * 0.06f, hourHandColor)
        drawHand(canvas, cx, cy, minAngle, r * 0.68f, r * 0.042f, minuteHandColor)
        drawHand(canvas, cx, cy, secAngle, r * 0.78f, r * 0.02f, secondHandColor)

        // 중심 축
        paint.style = Paint.Style.FILL
        paint.color = hourHandColor
        canvas.drawCircle(cx, cy, r * 0.06f, paint)
        paint.color = secondHandColor
        canvas.drawCircle(cx, cy, r * 0.025f, paint)
    }
}
