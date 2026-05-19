package com.example.kotlindemo.base

import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.databinding.ViewDataBinding
import com.example.kotlindemo.base.binding.BaseBindingActivity
import com.example.kotlindemo.base.eventbus.IEvent
import com.example.kotlindemo.base.eventbus.IEventHandler

abstract class AppActivity<DB : ViewDataBinding>(layoutId: Int) :
    BaseBindingActivity<DB>(layoutId), IEventHandler {
    
    protected var initSetFullScreen = false

    override fun onEvent(event: IEvent) {
        //
    }

    override fun onInitView() {
        super.onInitView()
        if (initSetFullScreen) {
            setFullScreen()
        } else {
            setNormalScreen();
        }
    }
    
    fun setInitFullscreen(value: Boolean) {
        initSetFullScreen = value
    }
    
    private fun setFullScreen() {
        window?.apply {
            WindowCompat.setDecorFitsSystemWindows(this, false)
        }
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v: View, windowInsets: WindowInsetsCompat ->
            if (!initSetFullScreen) {
                val systemBarInset = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.updatePadding(0, systemBarInset.top, 0, systemBarInset.bottom)
                initSetFullScreen = true
            }
            windowInsets
        }
    }
    
    private fun setNormalScreen() {
        window?.apply {
            WindowCompat.setDecorFitsSystemWindows(this, true)
            //reset view
            (binding.root.layoutParams as ViewGroup.MarginLayoutParams).setMargins(0, 0, 0, 0)
            binding.root.requestLayout()
        }
    }
}
