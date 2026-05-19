package com.example.kotlindemo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlindemo.databinding.ItemWithPosterBinding
import com.example.kotlindemo.databinding.ItemWithoutPosterBinding

const val ITEM_WITH_POSTER=0
const val ITEM_WITHOUT_POSTER=1

class MainAdapter (private val mList:List<DateItem>,private val isCheck:Boolean): RecyclerView.Adapter<RecyclerView.ViewHolder>(){

    inner  class ItemWithPosterViewHolder(private val binding: ItemWithPosterBinding) : RecyclerView.ViewHolder(binding.root){
        fun bindPosterView(dateItem: DateItem){
            dateItem.poster?.let { binding.posterIv.setImageResource(it) }
            binding.movieDescTv.text=dateItem.title
            binding.movieDescTv.text=dateItem.desc
            if (isCheck){
                if (dateItem.status==1){
                    binding.movieDescTv.visibility
                }else{
                    binding.movieDescTv.visibility
                }
            }else{

            }
        }
    }
    inner class ItemWithoutPosterViewHolder(private val  binding: ItemWithoutPosterBinding):RecyclerView.ViewHolder(binding.root){
        fun bindWithoutPosterView(dateItem: DateItem){
            binding.movieTitleTv.text=dateItem.title
            dateItem.logo?.let { binding.logoIv.setImageResource(it) }


        }
    }

    override fun getItemViewType(position: Int): Int {
       if (mList[position].poster!=null){
           return ITEM_WITH_POSTER
       }else {
           return ITEM_WITHOUT_POSTER
       }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType== ITEM_WITH_POSTER){
            val binding=ItemWithPosterBinding.inflate(LayoutInflater.from(parent.context),parent,false)
            return ItemWithPosterViewHolder(binding)
        }else{
            val binding=ItemWithoutPosterBinding.inflate(LayoutInflater.from(parent.context),parent,false)
            return ItemWithoutPosterViewHolder(binding)
        }

    }

    override fun getItemCount(): Int {
        return mList.size
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
      if (getItemViewType(position)== ITEM_WITH_POSTER){
          (holder as ItemWithPosterViewHolder).bindPosterView(mList[position])
      }else{
          (holder as ItemWithoutPosterViewHolder).bindWithoutPosterView(mList[position])
      }
    }
}