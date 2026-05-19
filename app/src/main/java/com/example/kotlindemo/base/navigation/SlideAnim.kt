package com.example.kotlindemo.base.navigation

import com.example.kotlindemo.R


class SlideAnim : IScreenAnim {
    override fun enter() = R.anim.slide_enter_right_to_left
    override fun exit() = R.anim.slide_exit_left_to_right
    override fun popEnter() = R.anim.slide_pop_enter_right_to_left
    override fun popExit() = R.anim.slide_pop_exit_left_to_right
}
