package com.riprog.launcher.core.theme

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Animatable
import android.graphics.drawable.GradientDrawable

class AcrylicReflectionDrawable(
    private val baseDrawable: GradientDrawable,
    private val isNight: Boolean
) : GradientDrawable(), Animatable {

    private var radius: Float = 0f
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val highlightPath = Path()
    private val highlightRect = RectF()

    override fun setCornerRadius(radius: Float) {
        super.setCornerRadius(radius)
        this.radius = radius
        updateHighlight(bounds)
    }

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        baseDrawable.bounds = bounds
        updateHighlight(bounds)
    }

    private fun updateHighlight(bounds: Rect) {
        if (bounds.isEmpty) {
            highlightPath.reset()
            highlightPaint.shader = null
            return
        }

        val width = bounds.width().toFloat()
        val height = bounds.height().toFloat()
        highlightRect.set(0f, 0f, width, height)
        highlightPath.reset()
        highlightPath.addRoundRect(highlightRect, radius, radius, Path.Direction.CW)
        highlightPaint.shader = LinearGradient(
            0f, 0f, width, height,
            intArrayOf(
                if (isNight) 0x33FFFFFF else 0x66FFFFFF,
                0x00FFFFFF,
                0x00FFFFFF
            ),
            floatArrayOf(0f, 0.4f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun draw(canvas: Canvas) {
        if (bounds.isEmpty) return
        baseDrawable.draw(canvas)
        canvas.drawPath(highlightPath, highlightPaint)
    }

    override fun setAlpha(alpha: Int) {
        baseDrawable.alpha = alpha
        highlightPaint.alpha = alpha
        super.setAlpha(alpha)
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        baseDrawable.colorFilter = colorFilter
        highlightPaint.colorFilter = colorFilter
        super.setColorFilter(colorFilter)
    }

    override fun start() {}

    override fun stop() {}

    override fun isRunning(): Boolean = false
}
