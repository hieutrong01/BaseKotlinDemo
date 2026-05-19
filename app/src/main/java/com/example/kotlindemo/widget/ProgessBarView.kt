package com.example.kotlindemo.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.graphics.Path
import android.util.TypedValue

class ProgessBarView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    View(context, attrs) {
    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color= Color.BLUE
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = dpToPx(4f)
    }

    private val paintBkg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color= Color.GRAY
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = dpToPx(4f)
    }

    private val paintCircle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color= Color.WHITE
        style = Paint.Style.FILL_AND_STROKE
        strokeWidth = dpToPx(3f)
    }

    private val withToolTip = dpToPx(30f)
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)

        val w = width.toFloat()
        val h = height.toFloat()
        drawProgess(canvas, w, h)
        canvas.drawPath(path, paint)
    }

    private fun drawProgess(canvas: Canvas, width: Float, height: Float) {
        val padding = dpToPx(16f)
        val progress = dpToPx(30f)
        canvas.drawLine(0f+padding,0f+withToolTip, width-padding, 0f+withToolTip, paintBkg)
        canvas.drawCircle(0f+padding+4f,0f+withToolTip, dpToPx(0.24f), paintBkg)
        canvas.drawCircle(width-padding-4f,0f+withToolTip, dpToPx(0.24f), paintBkg)
        canvas.drawLine(0f+padding+progress,0f+withToolTip, width-padding-progress, 0f+withToolTip, paint)
        canvas.drawCircle(0f+padding+progress,0f+withToolTip, dpToPx(4f), paint)
        canvas.drawCircle(0f+padding+progress,0f+withToolTip, dpToPx(3f), paintCircle)
        canvas.drawCircle(width-padding-progress,0f+withToolTip, dpToPx(4f), paint)
        canvas.drawCircle(width-padding-progress,0f+withToolTip, dpToPx(3f), paintCircle)
    }
    private fun dpToPx(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        )
    }
}