package com.example.kotlindemo.base.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlindemo.base.common.LAYOUT_INVALID

abstract class BaseAdapter : RecyclerView.Adapter<BaseVH<Any>>() {
    companion object {
        private const val INVALID_RESOURCE = -1
        private const val NORMAL_VIEW_TYPE = 103
        private const val EMPTY_VIEW_TYPE = 102
    }

    var dataList: MutableList<Any> = mutableListOf()
        private set

    private lateinit var myInflater: LayoutInflater

    abstract fun getLayoutResource(viewType: Int): Int

    abstract fun onCreateViewHolder(viewType: Int, binding: ViewDataBinding): BaseVH<*>

    inline fun <reified T> getDataAs(position: Int): T? {
        return dataList[position] as? T
    }

    fun getDataAtPosition(position: Int): Any {
        return dataList[position]
    }
    open fun getLayoutEmpty(): Int = LAYOUT_INVALID

    open fun getItemViewTypeCustom(position: Int): Int = NORMAL_VIEW_TYPE

    open fun getDiffUtil(oldList: List<Any>, newList: List<Any>): DiffUtil.Callback {
        return BaseDiffUtilCallback(oldList, newList)
    }

    override fun onCreateViewHolder(
            parent: ViewGroup, viewType: Int
    ): BaseVH<Any> {
        if (!::myInflater.isInitialized) {
            myInflater = LayoutInflater.from(parent.context)
        }
        val binding: ViewDataBinding
        return when (viewType) {
            EMPTY_VIEW_TYPE -> {
                binding = DataBindingUtil.inflate(
                        myInflater, getLayoutEmpty(), parent, false
                )
                EmptyVH(binding)
            }

            else            -> {
                if (getLayoutResource(viewType) != INVALID_RESOURCE) {
                    binding = DataBindingUtil.inflate(
                            myInflater, getLayoutResource(viewType), parent, false
                    )
                    onCreateViewHolder(viewType, binding) as BaseVH<Any>
                } else {
                    throw IllegalArgumentException("Can not find layout for type: $viewType")
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    @Deprecated("không override func này, muốn dùng view type thì override func #getItemViewTypeCustom(position: Int)")
    override fun getItemViewType(position: Int): Int {
        return when (dataList[position]) {
            is Empty -> EMPTY_VIEW_TYPE
            else     -> getItemViewTypeCustom(position)
        }
    }

    override fun onBindViewHolder(holder: BaseVH<Any>, position: Int) {
        holder.onBind(getDataAtPosition(position))
    }

    override fun onBindViewHolder(
        holder: BaseVH<Any>, position: Int, payloads: List<Any>
    ) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
        } else {
            holder.onBind(getDataAtPosition(position), payloads)
        }
    }

    fun submitList(newData: List<Any>?) {
        val newList = newData?.toMutableList()
        if (newList != null) {
            val callback = getDiffUtil(dataList, newList)
            val diffResult = DiffUtil.calculateDiff(callback)
            this.dataList = newList
            diffResult.dispatchUpdatesTo(this)
        }
    }

    fun refreshData(newData: List<Any>?){
        val newList = newData?.toMutableList()
        if (newList != null) {
            this.dataList = newList
            notifyDataSetChanged()
        }
    }

    fun showEmptyState() {
        val layoutRes = getLayoutEmpty()
        if (layoutRes == INVALID_RESOURCE) {
            throw IllegalArgumentException("must override getLayoutEmpty() to show empty")
        } else {
            submitList(listOf(Empty()))
        }
    }

    inner class EmptyVH(binding: ViewDataBinding) : BaseVH<Any>(binding)

    private inner class Empty
}
