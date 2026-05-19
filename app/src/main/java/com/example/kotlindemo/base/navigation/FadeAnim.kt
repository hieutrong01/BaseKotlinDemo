package com.example.kotlindemo.base.navigation

import android.R

class FadeAnim : IScreenAnim {
    override fun enter() = R.anim.fade_in
    override fun exit() = R.anim.fade_out
    override fun popEnter() = R.anim.fade_in
    override fun popExit() = R.anim.fade_out
}
