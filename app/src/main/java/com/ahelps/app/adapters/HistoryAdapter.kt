package com.ahelps.app.adapters

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.ahelps.app.databinding.ItemHistoryBinding
import com.ahelps.app.db.entity.Histories
import com.ahelps.app.ui.HistoryFragment

class HistoryAdapter(private val fragment: HistoryFragment) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryAdapter.ViewHolder {

        return ViewHolder(
            ItemHistoryBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindView(differ.currentList[position])
    }


    override fun getItemCount(): Int {
        return differ.currentList.size
    }


    inner class ViewHolder(private val itemBinding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(itemBinding.root) {
        fun bindView(item: Histories) {
            itemBinding.apply {
                tvTitle.text = item.receiverFirstMessage
                tvDes.paintFlags = tvDes.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                ivDelete.setOnClickListener {
                    fragment.deleteHistory(item.id)
                }
                root.setOnClickListener {
                    fragment.adapterClickListenerHistory(item.id)

                }
            }
        }

    }


    private val diffCallBack = object : DiffUtil.ItemCallback<Histories>() {
        override fun areItemsTheSame(oldItem: Histories, newItem: Histories): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Histories, newItem: Histories): Boolean {
            return oldItem == newItem
        }
    }

    val differ = AsyncListDiffer(this, diffCallBack)

}