package com.ahelps.app.ui

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.ads.NativeManager2
import com.ahelps.app.databinding.FragmentSettingsBinding
import com.ahelps.app.databinding.RateUsDialogBinding
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.Extensions.launchMarket
import com.ahelps.app.helpers.Extensions.shareApp
import com.ahelps.app.helpers.SharePref
import com.ahelps.app.helpers.languages
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject


@AndroidEntryPoint
class SettingsFragment : BaseFragment() {
    @Inject
    lateinit var pref: SharePref
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    var code = Locale.getDefault().language.toString()
    var name = Locale.getDefault().displayName.toString()
    private var matched = false

    private lateinit var binding: FragmentSettingsBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentSettingsBinding.inflate(layoutInflater)
            mRootView = binding.root
            mIsFirstLoad = true
        } else {
            mIsFirstLoad = false
        }
        return mRootView as ViewGroup
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (mIsFirstLoad) {
            loadAd()
            code = pref.getString(SharePref.lang, Locale.getDefault().language) ?: "en"
            name = pref.getString(SharePref.langName, Locale.getDefault().displayName) ?: "English"
            checkLanguages()
            binding.shareApp.setOnClickListener {
                requireContext().shareApp()
            }
            binding.rateUs.setOnClickListener {
                showRateUsDialog()
            }
            binding.premiumCard.setOnClickListener {
                navigateToFragment(R.id.premiumFragment,null)
            }
            binding.language.setOnClickListener {
                navigateToFragment(R.id.languagesFragment, null)
            }
            binding.history.setOnClickListener {
                navigateToFragment(R.id.historyFragment, null)
            }
            binding.privacy.setOnClickListener {
                val uri =
                    Uri.parse("https://docs.google.com/document/d/11w5x7DwNccJDGL-O3WznqI8y1RMIVvPWBSgA-zHOV2M/edit?usp=sharing") // missing 'http://' will cause crashed
                val intent = Intent(Intent.ACTION_VIEW, uri)
                startActivity(intent)
            }
            binding.shareFriends.setOnClickListener {
                if (pref.getLong(SharePref.shareAvail,0L)==0L
                    ||Constants.dayAgoMatch(pref.getLong(SharePref.shareAvail,System.currentTimeMillis()))){
                    pref.setLong(SharePref.shareAvail,System.currentTimeMillis())
                    requireContext().shareApp()
                    CoroutineScope(Dispatchers.IO).launch {
                        delay(20000)
                        activity?.let {
                            (it as MainActivity).addImagesCount(1)
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    it,
                                    getString(R.string.congrats_you_got_a_free_message),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }
    private fun loadAd() {
        activity?.let {
            if (!BillingUtil(it).isPremium()) {
                val nativeVideoSites = NativeManager2(it)
                nativeVideoSites.loadAdsWithConfiguration(
                    binding.parentNativeContainerHome,
                    binding.admobContainer,
                    1,
                    it.getString(R.string.native_all)
                )
            }
        }
    }

    private fun showRateUsDialog() {
        val popUpBinding: RateUsDialogBinding =
            RateUsDialogBinding.inflate(layoutInflater)
        val builder: AlertDialog.Builder =
            AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog)
                .setView(popUpBinding.root)
        val rateUsDialog = builder.create()
        rateUsDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        rateUsDialog.setCancelable(true)
        rateUsDialog.show()

        popUpBinding.btnSubmit.setOnClickListener {
            if (popUpBinding.ratingRate.rating > 0f) {
                rateUsDialog.dismiss()
                requireActivity().launchMarket()
            }
        }
        popUpBinding.btnRateCancel.setOnClickListener {
            rateUsDialog.dismiss()
        }
    }


    private fun checkLanguages() {
        languages.forEach {
            if (it.code == code) {
                binding.currentLang.text = it.name
                matched = true
            }
        }

        if (!matched) {
            binding.currentLang.text = "English"
        }
    }

}