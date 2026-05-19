package com.example.kotlindemo.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator

class CanvasGraphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val graphData = listOf(150f, 50f, 110f, 150f, 200f, 250f, 400f, 200f, 460f, 500f)
    private val path = Path()
    private val fillPath = Path()
    private val paintLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.GREEN
        strokeWidth = dpToPx(2f)
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
    }

    private val toolTipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.LTGRAY
        strokeWidth = dpToPx(1f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        textSize = dpToPx(12f)
        textAlign = Paint.Align.LEFT
    }

    private var animationProgress: Float = 0f
    val offsetX = calculateOffsetX(labelPaint)//  dịch sang phải toàn bộ
    val offsetY = dpToPx(18f)

    private var touchX: Float? = null

    init {
        startAnimation()
    }

    private fun calculateOffsetX(labelPaint: Paint): Float {
        val maxValue = graphData.maxOrNull() ?: 1f
        val maxLabel = String.format("%.0f", maxValue)
        val textWidth = labelPaint.measureText(maxLabel)
        return textWidth + dpToPx(9f) // thêm padding 12dp
    }

    private fun startAnimation() {
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 3000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener {
            animationProgress = it.animatedValue as Float
            invalidate()
        }
        animator.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.GRAY)

        val w = width.toFloat()
        val h = height.toFloat()

        drawGrid(canvas, w, h)
        drawLabelX(canvas, h)
        drawLabelY(canvas, w, h)
        buildPath(w, h)



        // Clip path theo animationProgress
        canvas.save()
        canvas.clipRect(0f, 0f, w * animationProgress, h)

        canvas.drawPath(path, paintLine)
        canvas.drawPath(fillPath, fillPaint)

        canvas.restore()
        drawToolTip(canvas, w, h)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                touchX = event.x
                invalidate()
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                touchX = null
                invalidate()
            }
        }
        return true

    }

    private fun drawGrid(canvas: Canvas, width: Float, height: Float) {

        val verticalLines = 5
        val verticalSize = (width - offsetX) / (verticalLines + 1)
        for (i in 1..verticalLines) {
            val x = offsetX + i * verticalSize
            canvas.drawLine(x, 0f, x, height - offsetY, gridPaint)
        }

        val horizontalLines = 4

        val horizontalSize = (height - offsetY) / (horizontalLines + 1)
        for (i in 1..horizontalLines) {
            val y = i * horizontalSize
            canvas.drawLine(offsetX, y, width, y, gridPaint)

        }
        canvas.drawLine(offsetX, height - offsetY, width, height - offsetY, gridPaint)
        canvas.drawLine(offsetX, 0f, width, 0f, gridPaint)

        canvas.drawLine(offsetX, 0f, offsetX, height - offsetY, gridPaint)
    }

    private fun drawLabelX(canvas: Canvas, height: Float) {

        val maxValue = graphData.maxOrNull() ?: 1f
        val fontMetrics = labelPaint.fontMetrics
        val textHeight = fontMetrics.descent - fontMetrics.ascent
        val textOffset = (textHeight / 2) - fontMetrics.descent
        val horizontalLines = 4
        val horizontalSize = (height - offsetY) / (horizontalLines + 1)
        for (i in 1..horizontalLines) {
            val y = i * horizontalSize
            val value = maxValue - (i * (maxValue / (horizontalLines + 1)))
            canvas.drawText(
                String.format("%.0f", value),
                dpToPx(4f),
                y + textOffset,
                labelPaint
            )
        }
    }

    private fun drawLabelY(canvas: Canvas, width: Float, height: Float) {
        val maxValue = 10


        val verticalLines = 5
        val verticalSize = (width - offsetX) / (verticalLines + 1)

        val labelY = height - dpToPx(4f)

        for (i in 1..verticalLines) {
            val x = offsetX + i * verticalSize
            val value = i * (maxValue / (verticalLines + 1)) - 1
            canvas.drawText(
                String.format("%.0f", value.toFloat()),
                x - dpToPx(3f), // Dịch trái 1 chút để căn giữa cột
                labelY,
                labelPaint
            )
        }
    }

    private fun drawToolTip(canvas: Canvas, width: Float, height: Float) {
        touchX?.let {
            val index = ((it - offsetX) / (width - offsetX) * (graphData.size - 1))
                .toInt()
                .coerceIn(0, graphData.size - 1)
            val value = graphData[index]

            val fontMetrics = labelPaint.fontMetrics
            val textHeight = fontMetrics.descent - fontMetrics.ascent
            val textOffset = (textHeight / 2) - fontMetrics.descent

            val cx = offsetX + index * (width - offsetX) / (graphData.size - 1)
            val cy = height - offsetY - (value / graphData.maxOrNull()!!) * (height - offsetY)

            for (i in 1..4) {
                canvas.drawCircle(cx, cy, dpToPx(i.toFloat()), paintLine)
            }

            canvas.drawLine(cx, 0f, cx, height - offsetY, paintLine)
            canvas.drawLine(offsetX, cy, width, cy, paintLine)

            val padding = dpToPx(6f)
            val textWidth = labelPaint.measureText(value.toInt().toString())
            val tooltipWidth = textWidth + padding * 2
            val tooltipHeight = dpToPx(24f)

            val left = cx - tooltipWidth / 2
            val top = cy - tooltipHeight - dpToPx(8f)
            val right = cx + tooltipWidth / 2
            val bottom = top + tooltipHeight

            val rect = RectF(left, top, right, bottom)
            canvas.drawRoundRect(rect, dpToPx(8f), dpToPx(8f), toolTipPaint)

            canvas.drawText(
                value.toInt().toString(),
                left + padding,
                top + tooltipHeight / 2 + textOffset,
                labelPaint
            )


        }
    }

    private fun buildPath(width: Float, height: Float) {
        path.reset()
        fillPath.reset()

        if (graphData.size < 2) return

        val maxValue = graphData.maxOrNull() ?: 1f
        val pointGap = (width - offsetX) / (graphData.size - 1)

        val points = graphData.mapIndexed { index, value ->
            val x = offsetX + index * pointGap
            val y = height - offsetY - (value / maxValue) * (height - offsetY)
            PointF(x, y)
        }

        path.moveTo(points[0].x, points[0].y)

        for (i in 1 until points.size) {
            val p0 = points[i - 1]
            val p1 = points[i]

            val cp1x = p0.x + (p1.x - p0.x) / 3
            val cp1y = p0.y

            val cp2x = p0.x + 2 * (p1.x - p0.x) / 3
            val cp2y = p1.y

            path.cubicTo(cp1x, cp1y, cp2x, cp2y, p1.x, p1.y)
        }

        // Fill path
        fillPath.set(path)
        fillPath.lineTo(points.last().x, height - offsetY)
        fillPath.lineTo(offsetX, height - offsetY)
        fillPath.close()

        val gradient = LinearGradient(
            0f, 0f, 0f, height - offsetY,
            Color.GREEN and 0x66FFFFFF.toInt(), Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        fillPaint.shader = gradient
    }


    private fun dpToPx(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        )
    }
}