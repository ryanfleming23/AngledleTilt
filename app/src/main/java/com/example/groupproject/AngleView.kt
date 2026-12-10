package com.example.groupproject

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class AngleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var guessAngleDeg: Float = 0f
    private var isLocked: Boolean = false
    private var actualAngleDeg: Int? = null

    private val density = resources.displayMetrics.density

    private val beigeColor = ContextCompat.getColor(context, R.color.beige)
    private val teaLimeColor = ContextCompat.getColor(context, R.color.tea_lime)
    private val teaSageColor = ContextCompat.getColor(context, R.color.tea_sage)

    private val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f * density
        strokeCap = Paint.Cap.ROUND
        color = teaLimeColor
    }

    private val guessArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 7f * density
        strokeCap = Paint.Cap.ROUND
        color = teaLimeColor
    }

    private val actualLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 7f * density
        strokeCap = Paint.Cap.ROUND
        color = teaSageColor
        pathEffect = DashPathEffect(floatArrayOf(16f * density, 18f * density), 0f)
    }

    private val outerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 7f * density
        strokeCap = Paint.Cap.ROUND
        color = teaSageColor
        pathEffect = DashPathEffect(floatArrayOf(14f * density, 16f * density), 0f)
    }

    private val arcBounds = RectF()
    private val outerCircleBounds = RectF()
    private var vertexX: Float = 0f
    private var vertexY: Float = 0f
    private var rayLength: Float = 0f

    fun updateMeasuredAngle(degrees: Float) {
        guessAngleDeg = degrees
        invalidate()
    }

    fun revealActualAngle(targetAngle: Int) {
        isLocked = true
        actualAngleDeg = targetAngle
        invalidate()
    }

    fun getMeasuredAngle(): Int {
        return guessAngleDeg.toInt()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        vertexX = w / 2f
        vertexY = h / 2f

        val maxHorizontalRight = (w - vertexX) * 0.85f
        val maxVertical = min(vertexY, h - vertexY) * 0.8f
        rayLength = min(maxHorizontalRight, maxVertical)

        val arcRadius = rayLength * 0.32f
        arcBounds.set(
            vertexX - arcRadius,
            vertexY - arcRadius,
            vertexX + arcRadius,
            vertexY + arcRadius
        )

        val outerRadius = rayLength
        outerCircleBounds.set(
            vertexX - outerRadius,
            vertexY - outerRadius,
            vertexX + outerRadius,
            vertexY + outerRadius
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val baseEndX = vertexX + (rayLength * 0.98f)
        canvas.drawLine(vertexX, vertexY, baseEndX, vertexY, rayPaint)

        val guessRad = Math.toRadians(guessAngleDeg.toDouble())
        val guessEndX = vertexX + ((rayLength * 0.98) * cos(guessRad)).toFloat()
        val guessEndY = vertexY - ((rayLength * 0.98) * sin(guessRad)).toFloat()

        canvas.drawLine(vertexX, vertexY, guessEndX, guessEndY, rayPaint)
        canvas.drawArc(arcBounds, 0f, -guessAngleDeg, false, guessArcPaint)

        canvas.drawArc(outerCircleBounds, 0f, 360f, false, outerCirclePaint)

        if (isLocked && actualAngleDeg != null) {
            val actualRad = Math.toRadians(actualAngleDeg!!.toDouble())
            val actualEndX = vertexX + (rayLength * cos(actualRad)).toFloat()
            val actualEndY = vertexY - (rayLength * sin(actualRad)).toFloat()

            canvas.drawLine(vertexX, vertexY, actualEndX, actualEndY, actualLinePaint)
        }
    }
}