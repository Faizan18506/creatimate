package com.ahelps.app.ui

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
//import com.google.android.gms.ads.AdListener
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.AdSize
//import com.google.android.gms.ads.AdView
//import com.google.android.gms.ads.LoadAdError
import com.ahelps.app.BaseFragment
import com.ahelps.app.R
import com.ahelps.app.adapters.CharacterAdapter
import com.ahelps.app.ads.NativeManager2
import com.ahelps.app.databinding.FragmentCharacterBinding
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Extensions.myVisibility
import com.ahelps.app.model.CharacterModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CharacterFragment : BaseFragment() {

    private lateinit var binding: FragmentCharacterBinding
    private var mRootView: ViewGroup? = null
    private var mIsFirstLoad = false
    lateinit var characterAdapter: CharacterAdapter


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        if (mRootView == null) {
            binding = FragmentCharacterBinding.inflate(layoutInflater)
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
            activity?.let {
                if (!BillingUtil(it).isPremium()) {
                    binding.containerCollapsable.myVisibility(true)
                    loadBanner(it, binding.containerCollapsable, binding.admobContainerCollapsable, getString(R.string.banner_all))
                }
            }
            loadAd()
            setAdapter()
        }
    }

    private fun loadAd() {
        activity?.let {
            if (!BillingUtil(it).isPremium()) {
                val nativeVideoSites = NativeManager2(it)
                binding.parentNativeContainerHome.myVisibility(true)
                nativeVideoSites.loadAdsWithConfiguration(
                    binding.parentNativeContainerHome,
                    binding.admobContainer,
                    1,
                    it.getString(R.string.native_all)
                )
            }
        }
    }

    private fun setAdapter() {
        val characterList = ArrayList<CharacterModel>()
        characterList.add(
            CharacterModel(
                "Simon Ghost Riley",
                "Lieutenant Simon Ghost Riley was a British special forces operator in Call of Duty: Modern Warfare 2",
                R.drawable.c1
            )
        )
        characterList.add(
            CharacterModel(
                "Suntzu",
                "Sun Tzu was a Chinese military general, strategist, philosopher, and writer.",
                R.drawable.c2
            )
        )
        characterList.add(
            CharacterModel(
                "Bart Simpson",
                "Bart Simpson is a fictional character in the American animated television series",
                R.drawable.c3
            )
        )
        characterList.add(
            CharacterModel(
                "Harry Potter",
                "Harry Potter is a wizard, the only child of James and Lily Potter. He is famous for having survived an attack by Lord Voldemort.",
                R.drawable.c4
            )
        )
        characterList.add(
            CharacterModel(
                "Donald Trump",
                "Donald John Trump is an American politician, media personality, and businessman who served as the 45th president of the United States.",
                R.drawable.c5
            )
        )
        characterList.add(
            CharacterModel(
                "Joe Biden",
                "Joe Biden is an American politician who is the 46th and current president of the United States.",
                R.drawable.c6
            )
        )
        characterList.add(
            CharacterModel(
                "Peter Griffin",
                "Peter Griffen is a fictional character and the main protagonist of the American animated sitcom Family Guy",
                R.drawable.c7
            )
        )
        characterList.add(
            CharacterModel(
                "Andrew Tate",
                "Emory Andrew Tate III is an American-British media personality, businessman, and former professional kickboxer.",
                R.drawable.c8
            )
        )
        characterList.add(
            CharacterModel(
                "Darth Vader",
                "Darth Vader is a fictional character in the Star Wars franchise. The character is the central antagonist of the original trilogy.",
                R.drawable.c9
            )
        )
        characterList.add(
            CharacterModel(
                "Scooby Doo",
                "Scooby-Doo is the eponymous character and protagonist of the animated television franchise.",
                R.drawable.c10
            )
        )
        characterList.add(
            CharacterModel(
                "Sponge Bob",
                "SpongeBob is a childish, joyful, and clumsy sea sponge who lives under sea in a pineapple.",
                R.drawable.c11
            )
        )
        characterList.add(
            CharacterModel(
                "Stewie Griffin",
                "Stewie Griffin is a fictional character from the animated television series Family Guy",
                R.drawable.c12
            )
        )
        characterList.add(
            CharacterModel(
                "Joker",
                "The Joker is a supervillain appearing in American comic books published by DC Comics.",
                R.drawable.c13
            )
        )

        characterAdapter = CharacterAdapter(requireContext()) {
            val bundle = Bundle()
            bundle.putString("character", it)
            navigateToFragment(R.id.chatFragment, R.id.action_mainFragment_to_chatFragment, bundle)
        }


        binding.characterRv.adapter = characterAdapter

        characterAdapter.differ.submitList(characterList)
    }

    private fun loadBanner(activity: Activity, nativeContainer: ConstraintLayout, adMobContainer: FrameLayout, adMobId: String) {
//        val bannerAdView = AdView(activity)
//        adMobContainer.removeAllViews()
//        adMobContainer.addView(bannerAdView)
//        bannerAdView.adUnitId = adMobId
////        val extras = Bundle()
////        extras.putString("collapsible", "bottom")
//        val adRequest: AdRequest = AdRequest.Builder().build()
//        val adSize = getAdSize(activity)
//        bannerAdView.setAdSize(adSize)
//        bannerAdView.loadAd(adRequest)
//        val loadingAD = nativeContainer.findViewById<TextView>(R.id.loading_ad_collapsable)
//        loadingAD.visibility = View.VISIBLE
//        bannerAdView.adListener = object : AdListener() {
//            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
//                super.onAdFailedToLoad(loadAdError)
                nativeContainer.visibility = View.GONE
//            }
//
//            override fun onAdLoaded() {
//                super.onAdLoaded()
//                loadingAD.visibility = View.GONE
//                nativeContainer.visibility = View.VISIBLE
//                adMobContainer.visibility = View.VISIBLE
//            }
//        }
    }

//    private fun getAdSize(activity: Activity): AdSize {
//        //Determine the screen width to use for the ad width.
//        val display: Display = activity.windowManager.defaultDisplay
//        val outMetrics = DisplayMetrics()
//        display.getMetrics(outMetrics)
//        val widthPixels = outMetrics.widthPixels.toFloat()
//        val density = outMetrics.density
//
//        //you can also pass your selected width here in dp
//        val adWidth = (widthPixels / density).toInt()
//
//        //return the optimal size depends on your orientation (landscape or portrait)
//        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth)
//    }

}