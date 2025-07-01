package com.ahelps.app.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ahelps.app.BaseFragment
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.ads.InterstitialManager
import com.ahelps.app.databinding.FragmentMainBinding
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.Constants.dayAgoMatch
import com.ahelps.app.helpers.Constants.hide
import com.ahelps.app.helpers.Constants.myToast
import com.ahelps.app.helpers.Constants.show
import com.ahelps.app.helpers.Extensions.isRtl
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.helpers.Extensions.setOnOneClickListener
import com.ahelps.app.helpers.SharePref
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainFragment : BaseFragment() {
    @Inject
    lateinit var pref: SharePref

    private lateinit var binding: FragmentMainBinding
    private val homeFragment = HomeFragment()
    private val imageFragment = ImageFragment()
    private val characterFragment = CharacterFragment()
    private lateinit var currentFragment: Fragment
    private lateinit var onBackPressedCallback: OnBackPressedCallback
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentMainBinding.inflate(layoutInflater)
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

            initialFragmentTransaction()
            binding.tvMainTitle.isSelected = true
            binding.linearLayoutHome.setOnClickListener {
                InterstitialManager.showAndLoadInterstitial(
                    requireActivity(),
                    getString(R.string.normal_interstitial),
                    true
                ) {}
                navigateToFragment(R.id.chatFragment, null, Bundle().apply {
                    putString("homeToChat", "")
                })
            }
            binding.ivMainMore.setOnClickListener {
                InterstitialManager.showAndLoadInterstitial(
                    requireActivity(),
                    getString(R.string.normal_interstitial),
                    true
                ) {}
                findNavController().navigate(R.id.action_mainFragment_to_settingsFragment)
            }
            binding.ivMainPremium.setOnClickListener {
                findNavController().navigate(R.id.action_mainFragment_to_premiumFragment)
            }
            if (requireContext().isRtl()) {
                binding.ivHomeSubmit.rotation = 180f
            }
            binding.imagesLeftTv.setOnOneClickListener(500) {
                if (pref.getLong(SharePref.freeGift, 0L) == 0L
                    || dayAgoMatch(
                        pref.getLong(
                            SharePref.freeGift,
                            System.currentTimeMillis()
                        )
                    )
                ) {
                    (requireActivity() as MainActivity).showRewardAd(this)
                }else{
                    myToast(getString(R.string.please_wait_for_one_hour_before_trying_again))
                }
            }
        }
        Constants.isSplash = false
        Constants.isPremium = BillingUtil(requireActivity()).isPremium()
        showHideRedIcon()

        onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentFragment != homeFragment) {
                    goToFragment(homeFragment, R.id.home)
                } else {
                    requireActivity().finishAffinity()
                }
            }
        }
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, onBackPressedCallback)
    }

    private fun showHideRedIcon() {
        if (pref.getLong(SharePref.shareAvail, 0L) == 0L) {
            binding.redIcon.show()
        } else {
            if (dayAgoMatch(pref.getLong(SharePref.shareAvail, System.currentTimeMillis()))) {
                binding.redIcon.show()
            } else {
                binding.redIcon.hide()
            }
        }
    }


    private fun initialFragmentTransaction() {
        val fm = childFragmentManager
        try {

            fm.findFragmentByTag("2")?.let {
                fm.beginTransaction().remove(it).commit()
            }
//            fm.findFragmentByTag("1")?.let {
//                fm.beginTransaction().remove(it).commit()
//            }
            fm.findFragmentByTag("0")?.let {
                fm.beginTransaction().remove(it).commit()
            }
        } catch (_: java.lang.Exception) {
        } catch (_: Exception) {
        }
        fm.beginTransaction().add(binding.fragmentContainer.id, characterFragment, "2").commit()
        fm.beginTransaction().hide(characterFragment).commit()
//        fm.beginTransaction().add(binding.fragmentContainer.id, imageFragment, "1").commit()
//        fm.beginTransaction().hide(imageFragment).commit()
        fm.beginTransaction().add(binding.fragmentContainer.id, homeFragment, "0").commit()
        currentFragment = homeFragment
        lifecycleScope.launch(Dispatchers.Main) {
            kotlin.runCatching {
                delay(100)
                binding.bottomNavigation.selectedItemId = R.id.home
            }
        }

        binding.bottomNavigation.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    goToFragment(homeFragment)
                }

//                R.id.art -> {
//                    goToFragment(imageFragment)
//                }

                R.id.charr -> {
                    goToFragment(characterFragment)
                }

            }
            true
        }
    }

    private fun goToFragment(fragment: Fragment, id: Int = 1) {
        try {
            childFragmentManager.beginTransaction().setCustomAnimations(
                R.anim.zoom_in, R.anim.zoom_out, R.anim.zoom_in, R.anim.zoom_out
            ).hide(currentFragment).show(fragment).commit()
            currentFragment = fragment

            when (fragment) {
                homeFragment -> {
                    binding.tvMainTitle.elevation = 2f
                    binding.tvMainTitle.text = getString(R.string.app_name)
                    binding.linearLayoutHome.myVisibility(true)
//                    binding.ivMainPremium.myVisibility(!BillingUtil(requireActivity()).isPremium())
                }

                imageFragment -> {
                    binding.tvMainTitle.elevation = 2f
                    binding.tvMainTitle.text = getString(R.string.ai_art)
                    binding.linearLayoutHome.myVisibility(false)
//                    binding.ivMainPremium.myVisibility(!BillingUtil(requireActivity()).isPremium())
                }

                characterFragment -> {
                    binding.tvMainTitle.elevation = 2f
                    binding.tvMainTitle.text = getString(R.string.ai_character)
                    binding.linearLayoutHome.myVisibility(false)
//                    binding.ivMainPremium.myVisibility(!BillingUtil(requireActivity()).isPremium())
                }

            }
            if (id != 1) {
                lifecycleScope.launch(Dispatchers.Main) {
                    kotlin.runCatching {
                        delay(100)
                        binding.bottomNavigation.selectedItemId = id
                    }
                }
            }
        } catch (_: java.lang.Exception) {
        } catch (_: Exception) {
        }
    }

    override fun onResume() {
        super.onResume()
        val count = pref.getInt(SharePref.messageCount, 5)
//        binding.imagesLeftTv.text=count.toString()
    }

}