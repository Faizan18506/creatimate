package com.ahelps.app.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ahelps.app.R
import com.ahelps.app.databinding.ItemLanguageBinding
import com.ahelps.app.model.LanguagesModel
import com.ahelps.app.ui.LanguagesFragment

class LanguagesAdapter(val fragment: LanguagesFragment, val clickCallBack: ((code: String, name: String) -> Unit)) :
    RecyclerView.Adapter<LanguagesAdapter.MyViewHolder>() {

    var languagesList = ArrayList<LanguagesModel>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.bindViews()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setList(list: ArrayList<LanguagesModel>) {
        languagesList.clear()
        languagesList.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return languagesList.size
    }

    inner class MyViewHolder(private val binding: ItemLanguageBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bindViews() {
            val item = languagesList[adapterPosition]
            binding.tvLanguage.text = item.name
            binding.tvLanguage.setOnClickListener {
                clickCallBack(item.code, item.name)
            }


                if (item.code == fragment.code) {
                    binding.tvLanguage.isChecked = true
                    binding.parentLang.setBackgroundResource(R.drawable.border_art_style)
                } else {
                    binding.tvLanguage.isChecked = false
                    binding.parentLang.background = null
                }
            }

    }
}