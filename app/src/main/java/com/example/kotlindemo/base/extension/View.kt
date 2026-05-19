package com.example.kotlindemo.base.extension

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import android.view.WindowManager
import android.widget.PopupWindow
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat

const val DEFAULT_DEBOUNCE_INTERVAL = 350L

abstract class DebouncedOnClickListener(
    private val delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL
) : View.OnClickListener {
    private var lastClickTimestamp = -1L

    abstract fun onDebouncedClick(v: View)

    override fun onClick(v: View) {
        val now = System.currentTimeMillis()
        if (lastClickTimestamp == -1L || now >= (lastClickTimestamp + delayBetweenClicks)) {
            onDebouncedClick(v)
        }
        lastClickTimestamp = now
    }
}

fun View.setOnSafeClick(
    delayBetweenClicks: Long = DEFAULT_DEBOUNCE_INTERVAL,
    click: (view: View) -> Unit
) {
    setOnClickListener(object : DebouncedOnClickListener(delayBetweenClicks) {
        override fun onDebouncedClick(v: View) = click(v)
    })
}

fun View.show() {
    this.visibility = View.VISIBLE
}

fun View.hide() {
    this.visibility = View.INVISIBLE
}

fun View.gone() {
    this.visibility = View.GONE
}

fun View.setSize(width: Int = -1, height: Int = -1) {
    val layoutParams = this.layoutParams
    if (width >= 0) {
        layoutParams.width = width
    }
    if (height >= 0) {
        layoutParams.height = height
    }
    this.layoutParams = layoutParams
}

fun View.setSize(width: Float = -1f, height: Float = -1f) {
    val layoutParams = this.layoutParams
    if (width >= 0) {
        layoutParams.width = width.toInt()
    }
    if (height >= 0) {
        layoutParams.height = height.toInt()
    }
    this.layoutParams = layoutParams
}

fun View.setMargin(
    left: Number? = null,
    top: Number? = null,
    right: Number? = null,
    bottom: Number? = null,
) {
    var params = layoutParams as? MarginLayoutParams
    if (params == null) {
        params = MarginLayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
    if (left != null) {
        params.leftMargin = left.toInt()
    }
    if (top != null) {
        params.topMargin = top.toInt()
    }
    if (right != null) {
        params.rightMargin = right.toInt()
    }
    if (bottom != null) {
        params.bottomMargin = bottom.toInt()
    }
    this.layoutParams = params
}

fun getAppString(
    @StringRes stringId: Int,
    vararg formatArgs: Any,
    context: Context? = getApplication(),
): String {
    return context?.getString(stringId, *formatArgs) ?: ""
}

fun getAppDrawable(
    @DrawableRes drawableId: Int,
    context: Context? = getApplication()
): Drawable? {
    return context?.let {
        ContextCompat.getDrawable(it, drawableId)
    }
}

fun getAppDimension(
    @DimenRes dimenId: Int,
    context: Context? = getApplication()
): Float {
    return context?.resources?.getDimension(dimenId) ?: -1f
}

fun getAppColor(
    @ColorRes colorRes: Int,
    context: Context? = getApplication()
): Int {
    return context?.let {
        ContextCompat.getColor(it, colorRes)
    } ?: Color.TRANSPARENT
}

val View.layoutInflater: LayoutInflater get() = LayoutInflater.from(context)

fun PopupWindow.dimBehind() {
    val container = contentView.rootView
    val context = contentView.context
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val p = container.layoutParams as WindowManager.LayoutParams
    p.flags =
        WindowManager.LayoutParams.FLAG_DIM_BEHIND or WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM
    p.dimAmount = 0.3f
    wm.updateViewLayout(container, p)
}

fun TextView.autoScrollEnable() {
    ellipsize = TextUtils.TruncateAt.MARQUEE
    isFocusable = true
    isFocusableInTouchMode = true
    marqueeRepeatLimit = -1
    isSingleLine = true
    isSelected = true
}


