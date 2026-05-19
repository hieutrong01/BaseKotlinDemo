package com.example.kotlindemo.base.common

interface IPermissionListener {
    fun onAllow()
    fun onDenied(neverAskAgainPermissionList: List<String>)
}
