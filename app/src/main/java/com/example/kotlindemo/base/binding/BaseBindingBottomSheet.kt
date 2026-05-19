package com.example.kotlindemo.base.binding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.example.kotlindemo.base.common.BaseBottomSheet

abstract class BaseBindingBottomSheet<DB : ViewDataBinding>(layoutId: Int) :
    BaseBottomSheet(layoutId) {
    protected val binding get() = _binding!!
    private var _binding: DB? = null

    override fun attachView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }
}
