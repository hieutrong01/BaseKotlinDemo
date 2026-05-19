package com.example.kotlindemo.utils

import android.app.Activity
import android.content.Context

import android.view.View
import android.view.inputmethod.InputMethodManager

import java.lang.ref.WeakReference

object KeyboardUtility {
    fun showKeyBoard(context: Context) {
        val weakContext = WeakReference(context)
        val imm =
            weakContext.get()?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, 0)
    }
    fun hideSoftKeyboard(activity: Activity) {
        try {
            val weakContext = WeakReference(activity)
            val inputMethodManager: InputMethodManager =
                weakContext.get()
                    ?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(
                weakContext.get()?.currentFocus?.windowToken,
                0
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    fun showKeyboardWithView(context: Context, view: View) {
        view.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }
}
