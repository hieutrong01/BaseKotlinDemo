package com.example.kotlindemo.base.binding

import com.example.kotlindemo.base.common.BaseActivity
import com.example.kotlindemo.base.common.BaseView
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding

abstract class BaseBindingActivity<DB : ViewDataBinding>(layoutId: Int) : BaseActivity(layoutId), BaseView {

    protected val binding
        get() = _binding!!
    private var _binding: DB? = null

    override fun attachView() {
        _binding = DataBindingUtil.setContentView(this, layoutId)
        binding.lifecycleOwner = this
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
