package com.example.kotlindemo.fragment.datePicker

import android.app.Fragment
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.NumberPicker
import com.example.kotlindemo.R
import com.example.kotlindemo.base.AppFragment
import com.example.kotlindemo.databinding.DialogDatePickerBinding
import java.util.Calendar

class DatePickerDialogFragment: AppFragment<DialogDatePickerBinding>(R.layout.dialog_date_picker) {

    override fun onInitView() {
        super.onInitView()
        val calendar = Calendar.getInstance()
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH) // Tháng bắt đầu từ 0
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        with(binding) {

            // --- Cài đặt cho Month Picker ---
            monthPicker.minValue = 1
            monthPicker.maxValue = 12
            // Hiển thị tên tháng thay vì số
            monthPicker.displayedValues = arrayOf(
                "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
                "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
            )
            monthPicker.value = currentMonth + 1
            yearPicker.value=currentYear
            yearPicker.maxValue=currentYear
            yearPicker.minValue=1900

            // --- Cài đặt cho Day Picker ---
            dayPicker.minValue = 1
            dayPicker.maxValue = 31 // Sẽ cập nhật lại ở dưới
            dayPicker.value = currentDay

            // --- LOGIC QUAN TRỌNG: Cập nhật số ngày khi thay đổi tháng hoặc năm ---
            val onValueChangeListener = NumberPicker.OnValueChangeListener { _, _, _ ->
                updateDaysInMonth(yearPicker, monthPicker, dayPicker)
            }

            yearPicker.setOnValueChangedListener(onValueChangeListener)
            monthPicker.setOnValueChangedListener(onValueChangeListener)

            // Cập nhật số ngày cho lần chạy đầu tiên
            updateDaysInMonth(yearPicker, monthPicker, dayPicker)

            // --- Xử lý sự kiện nút bấm ---
            btnCancel.setOnClickListener {

            }

            btnOk.setOnClickListener {
                // Gửi dữ liệu đã chọn về cho Activity/Fragment cha
//                listener?.onDateSet(dayPicker.value, monthPicker.value, yearPicker.value)

            }
        }
    }

    private fun updateDaysInMonth(yearPicker: NumberPicker, monthPicker: NumberPicker, dayPicker: NumberPicker) {
        val calendar = Calendar.getInstance()
        // Tháng trong Calendar là 0-11, còn picker của chúng ta là 1-12
        calendar.set(Calendar.YEAR, yearPicker.value)
        calendar.set(Calendar.MONTH, monthPicker.value - 1)

        // Lấy số ngày tối đa của tháng và năm đã chọn
        val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Cập nhật lại giá trị max cho dayPicker
        dayPicker.maxValue = maxDays
    }


}