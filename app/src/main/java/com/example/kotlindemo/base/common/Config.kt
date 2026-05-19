package com.example.kotlindemo.base.common

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes

const val LAYOUT_INVALID = -1

class StatusBar(
    @ColorRes var color: Int = android.R.color.transparent,
    var isDarkText: Boolean = true,
)

class DialogScreen(
    var mode: DIALOG_MODE = DIALOG_MODE.NORMAL,
    var isFullWidth: Boolean = true,
    var isFullHeight: Boolean = true,
    var isDismissByTouchOutSide: Boolean = true,
    var isDismissByOnBackPressed: Boolean = true
) {
    enum class DIALOG_MODE {
        SCALE,
        NORMAL,
        BOTTOM
    }
}

class BottomSheetOption(
    var isCancelable: Boolean = true, // enable dismiss bottom sheet when back press, touch out side, drag
    var isDismissByOnBackPressed: Boolean = true,
    var isDismissByTouchOutSide: Boolean = true,
    var isDraggable: Boolean = true,
    var maxHeight: Int = NO_MAX_HEIGHT, // extended height
    var peekHeight: Int = NO_PEEK, // collapse height,
    @ColorInt var barrierColor: Int = Color.TRANSPARENT,
    var isAdjustResize: Boolean = false,
) {
    companion object {
        const val NO_MAX_HEIGHT: Int = -1
        const val NO_PEEK: Int = -1
    }

    fun enableDismissByOnBackPressed(): Boolean {
        return isCancelable && isDismissByOnBackPressed
    }

    fun enableDismissByTouchOutSide(): Boolean {
        return isCancelable && isDismissByTouchOutSide
    }

    fun enableDrag(): Boolean {
        return isCancelable && isDraggable
    }
}
