package com.example.kotlindemo.base.adapter

import androidx.recyclerview.widget.DiffUtil

open class BaseDiffUtilCallback<T : Any>(
    private val oldData: List<T>,
    private val newData: List<T>
) : DiffUtil.Callback() {

    override fun getOldListSize() = oldData.count()

    override fun getNewListSize() = newData.count()

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) = true

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) = false

    fun getOldItem(position: Int) = oldData[position]

    fun getNewItem(position: Int) = newData[position]
}
