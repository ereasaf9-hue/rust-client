package com.aether.client.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.hypot

/**
 * The floating button. Deliberately a plain [View]: it draws one circle and one
 * path with cached [Paint] objects and allocates nothing per frame, so it costs
 * less than a single Compose recomposition while Minecraft is in the foreground.
 */
@SuppressLint("ViewConstructor")
class FloatingButtonView(
    context: Context,
    private val accent: Int,
    private val haptics: Boolean,
) : View(context) {

    interface Listener {
        fun onTap()
        fun onDragEnd(x: Int, y: Int)
        fun onLongPress()
    }

    var listener: Listener? = null

    /** Set by the service to move the window while dragging. */
    var dragCallback: ((Int, Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
        color = Color.argb(120, 255, 255, 255)
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val star = Path()

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()

    private var downX = 0f
    private var downY = 0f
    private var startWindowX = 0
    private var startWindowY = 0
    private var dragging = false
    private var longPressFired = false
    private var pressStartedAt = 0L
    private var pressed = false

    /** Supplies the current window offset so drags stay relative to it. */
    var windowOffset: () -> Pair<Int, Int> = { 0 to 0 }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val cx = w / 2f
        val cy = h / 2f
        val radius = minOf(w, h) / 2f
        circle.shader = RadialGradient(
            cx, cy - radius * 0.2f, radius,
            intArrayOf(lighten(accent, 0.18f), accent, darken(accent, 0.35f)),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        buildStar(cx, cy, radius * 0.46f)
    }

    private fun buildStar(cx: Float, cy: Float, outer: Float) {
        val inner = outer * 0.18f
        star.reset()
        star.moveTo(cx, cy - outer)
        star.cubicTo(cx + inner, cy - inner, cx + inner, cy - inner, cx + outer, cy)
        star.cubicTo(cx + inner, cy + inner, cx + inner, cy + inner, cx, cy + outer)
        star.cubicTo(cx - inner, cy + inner, cx - inner, cy + inner, cx - outer, cy)
        star.cubicTo(cx - inner, cy - inner, cx - inner, cy - inner, cx, cy - outer)
        star.close()
    }

    override fun onDraw(canvas: Canvas) {
        val radius = minOf(width, height) / 2f - 2f * density
        val cx = width / 2f
        val cy = height / 2f
        val scale = if (pressed) 0.94f else 1f
        canvas.save()
        canvas.scale(scale, scale, cx, cy)
        canvas.drawCircle(cx, cy, radius, circle)
        canvas.drawCircle(cx, cy, radius - 0.8f * density, ring)
        canvas.drawPath(star, starPaint)
        canvas.restore()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                val offset = windowOffset()
                startWindowX = offset.first
                startWindowY = offset.second
                dragging = false
                longPressFired = false
                pressStartedAt = System.currentTimeMillis()
                pressed = true
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - downX
                val dy = event.rawY - downY
                if (!dragging && hypot(dx, dy) > touchSlop) {
                    dragging = true
                    pressed = false
                    invalidate()
                }
                if (dragging) {
                    dragCallback?.invoke((startWindowX + dx).toInt(), (startWindowY + dy).toInt())
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                pressed = false
                invalidate()
                val elapsed = System.currentTimeMillis() - pressStartedAt
                if (!dragging && !longPressFired && elapsed >= longPressTimeout) {
                    longPressFired = true
                    if (haptics) performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    listener?.onLongPress()
                } else if (dragging) {
                    listener?.onDragEnd(
                        (startWindowX + (event.rawX - downX)).toInt(),
                        (startWindowY + (event.rawY - downY)).toInt(),
                    )
                } else {
                    if (haptics) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    listener?.onTap()
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                pressed = false
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun lighten(color: Int, amount: Float): Int = blend(color, Color.WHITE, amount)

    private fun darken(color: Int, amount: Float): Int = blend(color, Color.BLACK, amount)

    private fun blend(base: Int, target: Int, amount: Float): Int {
        val r = (Color.red(base) + (Color.red(target) - Color.red(base)) * amount).toInt().coerceIn(0, 255)
        val g = (Color.green(base) + (Color.green(target) - Color.green(base)) * amount).toInt().coerceIn(0, 255)
        val b = (Color.blue(base) + (Color.blue(target) - Color.blue(base)) * amount).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    fun isDragging(): Boolean = dragging
}
