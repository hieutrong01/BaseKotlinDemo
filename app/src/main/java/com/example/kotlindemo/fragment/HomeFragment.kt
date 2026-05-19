package com.example.kotlindemo.fragment

import com.example.kotlindemo.base.AppFragment
import com.example.kotlindemo.databinding.HomeFragmentBinding
import com.example.kotlindemo.R
import com.example.kotlindemo.widget.CanvasDemo

class HomeFragment : AppFragment<HomeFragmentBinding>(R.layout.home_fragment) {

    override fun onInitView() {
        super.onInitView()
        binding.composeCanvas.setContent {
            CanvasDemo()
        }
    }

    override fun onObserverViewModel() {
        super.onObserverViewModel()
    }

}