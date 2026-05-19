package com.example.kotlindemo.base.extension

fun <T> List<T>.toArrayList(): ArrayList<T> {
    return ArrayList(this)
}