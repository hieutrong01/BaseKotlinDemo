package com.example.kotlindemo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat

class VerticalBarChartView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private val barPaint: Paint = Paint()
    private val axisPaint: Paint = Paint()
    private val labelPaint: Paint = Paint()
    private val grayPaint: Paint = Paint()

    private var data = listOf<Int>(1, 2, 4, 5, 10, 1)  // Data for the bars
    private var maxValue = data.maxOrNull() ?: 10
    private var selectedBarIndex = -1  // -1 means no bar is selected

    private val barWidthPx: Float
    private val barSpacePx: Float
    private var currentPopupWindow: PopupWindow? = null
    private val xLabels = listOf(1, 5, 10, 15, 20, 25, 30)

    // Khởi tạo Paint cho text hiển thị trên cột
    private val valuePaint = Paint().apply {
        color = Color.WHITE               // Màu chữ
        textSize = dpToPx(14f)          // Kích thước chữ
        typeface = Typeface.DEFAULT_BOLD // Kiểu chữ
        textAlign = Paint.Align.CENTER   // Căn giữa text theo chiều ngang
        isAntiAlias = true              // Khử răng cưa
    }

    private val borderPaint = Paint().apply {
        color = Color.WHITE              // Màu viền
        style = Paint.Style.STROKE       // Chế độ vẽ viền
        strokeWidth = dpToPx(1f)         // Độ dày viền
        isAntiAlias = true               // Khử răng cưa
    }

    private val averageLinePaint = Paint().apply {
        color = Color.parseColor("#10B981") // Màu xanh lá cho đường trung bình
        strokeWidth = 3f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
    }
    private val averageLabelPaint = Paint().apply {
        color = Color.WHITE
        textSize = 30f
        textAlign = Paint.Align.LEFT
        isAntiAlias = true
    }

    private val averageBackgroundPaint = Paint().apply {
        color = Color.parseColor("#10B981") // Màu nền của nhãn TB
        style = Paint.Style.FILL
        isAntiAlias = true
    }


    private val backgroundDrawable =
        ContextCompat.getDrawable(context, R.drawable.uiv2_bkg_brand_corner_48dp_top)

    init {
        // Set default colors for paints
        barPaint.color = Color.parseColor("#FFFFFF")  // Default color for bars
        grayPaint.color = Color.parseColor("#FFFFFF")  // Gray color for other bars
        axisPaint.color = Color.parseColor("#E0E0E0") // Black axis
        axisPaint.strokeWidth = 2f
        labelPaint.color = Color.parseColor("#717981")
        labelPaint.textAlign = Paint.Align.RIGHT
        labelPaint.textSize = 30f

        // Convert dp to pixels
        barWidthPx = dpToPx(5f)  // Bar width in pixels (5dp)
        barSpacePx = dpToPx(4f)  // Space between bars in pixels (4dp)
    }

    // Helper function to convert dp to pixels
    private fun dpToPx(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Get view dimensions
        val width = width
        val height = height

        // Margin and padding
        val paddingLeft = dpToPx(35f)
        val paddingBottom = dpToPx(20f)
        val labelPaddingX = dpToPx(4f)

        // Draw Y axis
        canvas.drawLine(paddingLeft, paddingBottom, paddingLeft, height - paddingBottom, axisPaint)

        // Draw X axis
        canvas.drawLine(
            paddingLeft,
            height - paddingBottom,
            width.toFloat(),
            height - paddingBottom,
            axisPaint
        )

        // Y-axis labels
        val yLabels = listOf(0, (0.25 * maxValue).toInt(), (0.5 * maxValue).toInt(), maxValue)
        val yLabelPositions = listOf(0f, 0.25f, 0.5f, 1f)

        for (i in yLabels.indices) {
            val labelY =
                height - paddingBottom - (yLabelPositions[i] * (height - 2 * paddingBottom))
            canvas.drawLine(paddingLeft, labelY, width.toFloat(), labelY, axisPaint)
            canvas.drawText(
                yLabels[i].toString(),
                paddingLeft - 20f,
                labelY + labelPaint.textSize / 2,
                labelPaint
            )
        }

        // X-axis labels
        for (label in xLabels) {
            if (label in listOf(1, 5, 10, 15, 20, 25, 30)) {
                val columnIndex = label - 1
                if (columnIndex < data.size) {
                    val left = paddingLeft + columnIndex * (barWidthPx + barSpacePx)
                    val xPosition = left + barWidthPx / 2
                    canvas.drawText(
                        label.toString(),
                        xPosition,
                        height - paddingBottom + 40f,
                        labelPaint
                    )
                }
            }
        }

        val drawableSelected =
            ContextCompat.getDrawable(context, R.drawable.uiv2_bkg_brand_corner_48dp_top)
        val drawableUnSelected =
            ContextCompat.getDrawable(context, R.drawable.ic_launcher_background)

        for (i in data.indices) {
            val barHeight = (data[i].toFloat() / maxValue) * (height - 2 * paddingBottom)
            val left = paddingLeft + i * (barWidthPx + barSpacePx)
            val top = height - paddingBottom - barHeight
            val right = left + barWidthPx
            val bottom = height - paddingBottom

            val drawable = if (selectedBarIndex == -1 || i == selectedBarIndex) {
                drawableSelected
            } else {
                drawableUnSelected
            }

            val paint = if (i == selectedBarIndex) barPaint else grayPaint
            canvas.drawRect(left, top, right, bottom, paint)

            drawable?.setBounds(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
            drawable?.draw(canvas)

            // Draw the value above the selected bar
//            if (i == selectedBarIndex) {
//                val columnNumber = "Cột ${i + 1}"    // Số cột hiển thị
//                val valueText = data[i].toString()   // Giá trị của cột
//                val xPosition = left + barWidthPx / 2
//                val yPosition = top - 10f            // Đặt khung cách đỉnh cột một chút
//
//                // Đo chiều rộng lớn nhất giữa hai text
//                val maxTextWidth = maxOf(
//                    valuePaint.measureText(columnNumber),
//                    valuePaint.measureText(valueText)
//                )
//                val textHeight = valuePaint.textSize
//
//                // Tạo padding cho khung viền
//                val padding = dpToPx(4f)
//                val borderLeft = xPosition - maxTextWidth / 2 - padding
//                val borderTop =
//                    yPosition - textHeight * 2 - padding  // Tăng chiều cao khung để chứa cả hai dòng
//                val borderRight = xPosition + maxTextWidth / 2 + padding
//                val borderBottom = yPosition + padding / 2
//                canvas.drawRect(
//                    borderLeft + padding,
//                    borderTop + padding,
//                    borderRight - padding,
//                    borderBottom - padding,
//                    borderPaint
//                )
//
//                // Đặt bounds cho Drawable nền để nó nằm trong khung
//                backgroundDrawable?.setBounds(
//                    borderLeft.toInt(),
//                    borderTop.toInt(),
//                    borderRight.toInt(),
//                    borderBottom.toInt()
//                )
//
//                // Vẽ Drawable nền
//                backgroundDrawable?.draw(canvas)
//
//                // Vẽ khung viền bên ngoài Drawable
//                canvas.drawRect(borderLeft, borderTop, borderRight, borderBottom, borderPaint)
//
//                // Tính vị trí y cho số cột và giá trị để chúng ở giữa khung theo chiều dọc
//                val columnTextY = borderTop + (borderBottom - borderTop) / 4 + textHeight / 2
//                val valueTextY = borderTop + 3 * (borderBottom - borderTop) / 4 + textHeight / 2
//
//                // Vẽ số cột ở vị trí căn giữa trong khung
//                canvas.drawText(
//                    columnNumber,
//                    xPosition,
//                    columnTextY,  // Vị trí y ở trên giữa khung
//                    valuePaint
//                )
//
//                // Vẽ giá trị ở vị trí căn giữa trong khung
//                canvas.drawText(
//                    valueText,
//                    xPosition,
//                    valueTextY,  // Vị trí y ở dưới giữa khung
//                    valuePaint
//                )
//            }
        }

        val drawableAver = ContextCompat.getDrawable(context, R.drawable.uiv2_lines_green)

// Tính giá trị trung bình
        val averageValue = data.average().toFloat()
        // Vẽ đường trung bình
        val maxBarHeight = height - 2 * paddingBottom
        val averageYPosition = height - paddingBottom - (averageValue / maxValue) * maxBarHeight
        canvas.drawLine(0f, averageYPosition, width.toFloat(), averageYPosition, averageLinePaint)

        // Vẽ nhãn "TB: [giá trị trung bình]" bên trái đường trung bình
        val labelText = "TB: ${averageValue.toInt()} MB"
        val labelPadding = 20f

        val labelWidth = averageLabelPaint.measureText(labelText) + 2 * labelPadding
        val labelHeight = averageLabelPaint.textSize + labelPadding

        // Vẽ nền cho nhãn
        canvas.drawRoundRect(
            paddingLeft - labelWidth - 10f + dpToPx(30f),
            averageYPosition - labelHeight / 2,
            paddingLeft - 10f  + dpToPx(30f),
            averageYPosition + labelHeight / 2,
            20f, 20f, averageBackgroundPaint
        )

        // Vẽ text của nhãn
        canvas.drawText(
            labelText,
            paddingLeft - labelWidth / 2 - 10f+dpToPx(5f) ,
            averageYPosition + averageLabelPaint.textSize / 3,
            averageLabelPaint
        )

        //     drawableAver?.draw(canvas)
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val paddingLeft = dpToPx(16f)  // Padding bên trái
            val barSpace = barWidthPx + barSpacePx  // Tổng khoảng cách giữa các thanh

            // Xác định thanh nào được nhấn
            val clickedBarIndex = ((event.x - paddingLeft) / barSpace).toInt()

            // Kiểm tra nếu vị trí thanh hợp lệ
            if (clickedBarIndex in data.indices) {
                selectedBarIndex = clickedBarIndex
                showPopupWithBarValue(clickedBarIndex)
                invalidate()  // Cập nhật lại biểu đồ để phản ánh thanh đã chọn
            }
        }
        return true
    }

    private fun showPopupTooltip(x: Float, y: Int, date: String, value: String) {
        val inflater = LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.uiv2_popup_bar_value, null)

        // Gán giá trị cho TextView trong tooltip
        val dateTextView = popupView.findViewById<TextView>(R.id.tooltip_date)
        val valueTextView = popupView.findViewById<TextView>(R.id.tooltip_value)
        dateTextView.text = date
        valueTextView.text = value

        // Khởi tạo PopupWindow
        val popupWindow = PopupWindow(popupView, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT)
        popupWindow.isOutsideTouchable = true
        popupWindow.isFocusable = true

        // Tính vị trí hiển thị `PopupWindow`
        val rootView = this.rootView as View
        val location = IntArray(2)
        rootView.getLocationOnScreen(location)
        val screenX = location[0] + x.toInt()

        // Tính toán `y` với khoảng cách cố định từ đỉnh của thanh
        // `y` là vị trí đỉnh thanh đã được tính từ trước
        val offsetY = dpToPx(4f)  // Khoảng cách cố định từ đỉnh của thanh đến tooltip
        val screenY = location[1] + y

        // Hiển thị popup tại vị trí được tính toán
        popupWindow.showAtLocation(rootView, Gravity.NO_GRAVITY, screenX, screenY)
    }

    private fun showPopupWithBarValue(barIndex: Int) {
        val date = "Ngày ${barIndex + 1}"
        val value = "${data[barIndex]} MB"

        // Xác định tọa độ của thanh được nhấn để hiển thị tooltip
        val leftMargin = dpToPx(4f)  // Lấy giá trị `marginStart` của view
        val left = leftMargin + barIndex * (barWidthPx + barSpacePx)
        val xPosition = left + barWidthPx / 2

        // Lấy vị trí Y của `VerticalBarChartView` trên màn hình
        val location = IntArray(2)
        this.getLocationOnScreen(location)
        val viewTop = location[1]  // Y của `VerticalBarChartView` trên màn hình

        // Tính yPosition là đỉnh của thanh trong view, sau đó cộng thêm viewTop
        val yPositionInView = height - paddingBottom - ((data[barIndex] / maxValue.toFloat()) * (height - 2 * paddingBottom)).toInt()
        val yPosition = viewTop + yPositionInView

        // Hiển thị tooltip với khoảng cách cố định từ đỉnh thanh (4dp)
        showPopupTooltip(xPosition, yPosition - dpToPx(40f).toInt(), date, value)
    }
    // Method to update the data and re-render the chart
    fun setData(newData: List<Int>) {
        data = newData
        maxValue = data.maxOrNull() ?: 10
        selectedBarIndex = -1  // Reset selection
        invalidate()  // Request to re-draw the view
    }

    fun dimit() {
        currentPopupWindow?.dismiss()
    }
}
