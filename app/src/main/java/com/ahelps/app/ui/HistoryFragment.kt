package com.ahelps.app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ahelps.app.BaseFragment
import com.ahelps.app.R
import com.ahelps.app.adapters.HistoryAdapter
import com.ahelps.app.ads.InterstitialManager
import com.ahelps.app.databinding.FragmentHistoryBinding
import com.ahelps.app.db.DbViewModel
import com.ahelps.app.helpers.Extensions.myVisibility
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class HistoryFragment : BaseFragment() {

    private lateinit var binding: FragmentHistoryBinding
    private lateinit var onBackPressedCallback: OnBackPressedCallback
    private val dbViewModel: DbViewModel by activityViewModels()
    private lateinit var historyAdapter: HistoryAdapter



    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHistoryBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initEvent()
        InterstitialManager.showAndLoadInterstitial(requireActivity(), getString(R.string.normal_interstitial),true) {}
    }


    private fun initEvent() {
        historyAdapter = HistoryAdapter(this)
        binding.recyclerViewHistory.adapter = historyAdapter

        lifecycleScope.launch(Dispatchers.IO) {
            dbViewModel.getAllHistory().collect {
                withContext(Dispatchers.Main){
                    if(it.isEmpty()){
                        binding.noHistory.myVisibility(true)
                    }else{
                        historyAdapter.differ.submitList(it.reversed())
                    }
                }

            }

        }

        binding.ivBackHistory.setOnClickListener {
            onBackPressedCallback.handleOnBackPressed()
        }

        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (findNavController().currentDestination?.id == R.id.historyFragment) {
                    findNavController().popBackStack()
                }
            }
        }
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, onBackPressedCallback)
    }

    fun adapterClickListenerHistory(id: String) {
        val bundle = Bundle()
        bundle.putString("id", id)
        navigateToFragment(R.id.chatFragment, null, bundle)
    }

    fun deleteHistory(id: String) {
            dbViewModel.deleteHistory(itemId = id)
            if (historyAdapter.differ.currentList.size == 1) {
                lifecycleScope.launch(Dispatchers.Main) {
                    delay(300)
                    onBackPressedCallback.handleOnBackPressed()
                }

        }
    }

}