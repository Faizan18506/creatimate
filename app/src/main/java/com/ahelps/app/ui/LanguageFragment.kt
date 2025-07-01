package com.ahelps.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.adapters.LanguagesAdapter
import com.ahelps.app.databinding.FragmentLanguageBinding
import com.ahelps.app.helpers.Constants.hide
import com.ahelps.app.helpers.SharePref
import com.ahelps.app.helpers.languages
import com.ahelps.app.model.LanguagesModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject


@AndroidEntryPoint
class LanguagesFragment : BaseFragment() {

    @Inject
    lateinit var pref: SharePref

    lateinit var binding: FragmentLanguageBinding
    private lateinit var adapter: LanguagesAdapter
    private val myList = ArrayList<LanguagesModel>()
    var code = Locale.getDefault().language.toString()
    var name = Locale.getDefault().displayName.toString()
    private var matched = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentLanguageBinding.inflate(layoutInflater)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        code = pref.getString(SharePref.lang, Locale.getDefault().language) ?: "en"
        name = pref.getString(SharePref.langName, Locale.getDefault().displayName) ?: "English"

        checkLanguages()
        setAdapter()

        if (pref.getBoolean("first", true)) {
            binding.ivBack.hide()
        }
        binding.ivDone.setOnClickListener {

            if (code != pref.getString(SharePref.lang, Locale.getDefault().language)) {
                pref.setBoolean("first",false)
                pref.setString(SharePref.lang, code)
                pref.setString(SharePref.langName, name)
                requireActivity().overridePendingTransition(0, 0)
                requireActivity().finish()
                startActivity(Intent(requireActivity(), MainActivity::class.java))
            } else {
                navigateNext()
            }
        }

        binding.defaultLangTv.setOnClickListener {
            code = pref.getString(SharePref.lang, Locale.getDefault().language) ?: "en"
            adapter.notifyDataSetChanged()
        }
        binding.ivBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun navigateNext() {
        if (pref.getBoolean("first", true)) {
            pref.setBoolean("first",false)
            navigateToFragment(R.id.mainFragment, null)
        } else {
            findNavController().popBackStack()
        }
    }

    private fun checkLanguages() {
        languages.forEach {
            if (it.code == code) {
                binding.defaultLangTv.text = it.name
                binding.defaultLangTv.isChecked = true
                matched = true
            } else {
                myList.add(it)
            }
        }

        if (!matched) {
            binding.defaultLangTv.text = "English"
            binding.defaultLangTv.isChecked = true
            code = "en"
            name = "English"
            myList.remove(LanguagesModel("English", "en"))
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    private fun setAdapter() {
        adapter = LanguagesAdapter(this) { itemCode, itemName ->
            code = itemCode
            name = itemName
            binding.defaultLangTv.isChecked = false
            adapter.notifyDataSetChanged()

        }
        binding.allLangRv.adapter = adapter
        adapter.setList(myList)
    }
}