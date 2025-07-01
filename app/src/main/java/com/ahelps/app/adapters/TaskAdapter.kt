package com.ahelps.app.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ahelps.app.databinding.ItemAiTaskBinding
import com.ahelps.app.model.TaskModel

class TaskAdapter(val fragment: Fragment, val callbackClick: (item: TaskModel) -> Unit) : RecyclerView.Adapter<TaskAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {

        return MyViewHolder(ItemAiTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bindViews(differ.currentList[position])
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    inner class MyViewHolder(private val binding: ItemAiTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bindViews(item: TaskModel) {

            Glide.with(binding.root).load(item.icon).into(binding.icon)
            binding.title.text = item.title
            binding.desc.text = item.desc

            binding.root.setOnClickListener {
                callbackClick(item)
            }
        }
    }


    private val differCallback = object : DiffUtil.ItemCallback<TaskModel>() {
        override fun areItemsTheSame(oldItem: TaskModel, newItem: TaskModel): Boolean {
            return oldItem == newItem
        }

        @SuppressLint("DiffUtilEquals")
        override fun areContentsTheSame(oldItem: TaskModel, newItem: TaskModel): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, differCallback)
}