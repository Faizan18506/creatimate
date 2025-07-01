package com.ahelps.app.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.activity.OnBackPressedCallback
import androidx.core.content.res.ResourcesCompat
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.FullScreenContentCallback
//import com.google.android.gms.ads.LoadAdError
//import com.google.android.gms.ads.interstitial.InterstitialAd
//import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.ahelps.app.BaseFragment
import com.ahelps.app.BuildConfig
import com.ahelps.app.R
import com.ahelps.app.databinding.FragmentSplashBinding
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.SharePref
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class SplashFragment : BaseFragment() {

    @Inject
    lateinit var pref: SharePref

    private lateinit var binding: FragmentSplashBinding
    private lateinit var handler: Handler
    private lateinit var runnable: Runnable
    private var isPaused = false
    private var adFailed = false
    private var pauseProgress: Int = 0
    private var adShown = false
//    var mInterstitialAdSplash: InterstitialAd? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSplashBinding.inflate(layoutInflater)
        setStatusBarColorStart()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activity?.let {
            Constants.apiAuthenticationOne = BuildConfig.apiAuthenticationOne
            Constants.apiAuthenticationTwo = BuildConfig.apiAuthenticationTwo
            Constants.apiAuthenticationThree = BuildConfig.apiAuthenticationThree
            loadInterstitialAdSplash(it, it.getString(R.string.splash_interstitial))
            initEvent(it)
            Constants.isSplash=true
            it.onBackPressedDispatcher.addCallback(viewLifecycleOwner,
                object : OnBackPressedCallback(true) {
                    override fun handleOnBackPressed() {
                    }
                })
        }
    }

    override fun onPause() {
        super.onPause()
        isPaused = true
        pauseProgress = binding.progressBar.progress
        runnable.let { handler.removeCallbacks(it) }
    }

    override fun onResume() {
        super.onResume()
        if (isPaused) {
            binding.progressBar.progress = pauseProgress
            handler.postDelayed(runnable, 1)
        }
    }


    private fun initEvent(activity: Activity) {
        handler = Handler(Looper.getMainLooper())
        binding.progressBar.max = 900
        runnable = Runnable {
            binding.progressBar.progress = binding.progressBar.progress.plus(5)
            if (binding.progressBar.progress < binding.progressBar.max) {
//                if (mInterstitialAdSplash != null) {
//                    binding.progressBar.progress = 900
//                    decideWhereToGo(activity)
//                }else{
//                    if (adFailed) {
//                        decideWhereToGo(activity)
//                    }
                    runnable.let { handler.postDelayed(it, 10) }
//                }
            } else if (binding.progressBar.progress >= binding.progressBar.max) {
                decideWhereToGo(activity)
            }
        }
        handler.postDelayed(runnable, 1)


    }

    private fun decideWhereToGo(activity: Activity){
        handler.removeCallbacks(runnable)
//        if (mInterstitialAdSplash!=null && !adShown){
//            showInterstitialSplash(activity)
//        }else{
            navigateNext(activity)
//        }
    }
//    private fun showInterstitialSplash(activity: Activity) {
//        if (!adShown) {
//            adShown = true
//            if (!BillingUtil(activity).isPremium()) {
//                activity.let {
//                    CoroutineScope(Dispatchers.IO).launch {
//                        withContext(Dispatchers.Main) {
//                            Loading.showLoadingDialog(it, it.getString(R.string.loading_ad))
//                        }
//                        delay(700)
//                        withContext(Dispatchers.Main) {
//                            Loading.hideLoadingDialog(it)
//                            if (!Constants.isAppOpenAdShowing && !Constants.isInterstitialAdShowing) {
//                                Constants.isInterstitialAdShowing = true
//                                mInterstitialAdSplash?.show(it)
//                            }
//
//                            mInterstitialAdSplash?.fullScreenContentCallback =
//                                object : FullScreenContentCallback() {
//                                    override fun onAdImpression() {
//                                        super.onAdImpression()
//                                        Loading.hideLoadingDialog(it)
//                                        mInterstitialAdSplash = null
//                                        Constants.isInterstitialAdShowing = true
//                                        navigateNext(it)
//                                    }
//
//                                    override fun onAdDismissedFullScreenContent() {
//                                        super.onAdDismissedFullScreenContent()
//                                        Loading.hideLoadingDialog(it)
//                                        Constants.isInterstitialAdShowing = false
//                                        InterstitialManager.interstitialTimeElapsed =
//                                            Calendar.getInstance().timeInMillis
//                                        Constants.appOpenAndInterstitialTimeElapsed =
//                                            Calendar.getInstance().timeInMillis
//
//                                    }
//
//                                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
//                                        super.onAdFailedToShowFullScreenContent(error)
//                                        Loading.hideLoadingDialog(it)
//                                        Constants.isInterstitialAdShowing = false
//                                        InterstitialManager.interstitialTimeElapsed =
//                                            Calendar.getInstance().timeInMillis
//                                        Constants.appOpenAndInterstitialTimeElapsed =
//                                            Calendar.getInstance().timeInMillis
//
//                                    }
//                                }
//                        }
//                    }
//                }
//            } else {
//                Log.i("dakjbfjda", "showInterstitialSplash: else")
//                navigateNext(activity)
//            }
//        }
//    }

    @Suppress("DEPRECATION")
    private fun navigateNext(activity: Activity) {
        activity.let {
            lifecycleScope.launchWhenResumed {
                if (isAdded && findNavController().currentDestination?.id == R.id.splashFragment) {
                    if (pref.getBoolean("first",true)){
                        val navOptions =
                            NavOptions.Builder().setPopUpTo(R.id.splashFragment, true).build()
                        navigateToFragment(R.id.languagesFragment, null, bundleOf(), navOptions)
                    }else{
                        setStatusBarColorEnd()
                        val navOptions =
                            NavOptions.Builder().setPopUpTo(R.id.splashFragment, true).build()
                        navigateToFragment(R.id.mainFragment, null, bundleOf(), navOptions)
                    }
                }
            }
        }
    }

    @SuppressLint("VisibleForTests")
    private fun loadInterstitialAdSplash(activity: Activity, AdID: String) {
//        InterstitialAd.load(
//            activity,
//            AdID,
//            AdRequest.Builder().build(),
//            object : InterstitialAdLoadCallback() {
//                override fun onAdFailedToLoad(adError: LoadAdError) {
//                    mInterstitialAdSplash = null
                    adFailed = true
//                    handler.postDelayed(runnable, 1)
//                }
//
//                override fun onAdLoaded(interstitialAd: InterstitialAd) {
//                    mInterstitialAdSplash = interstitialAd
//                    handler.postDelayed(runnable, 1)
//                }
//            })
    }

    private fun setStatusBarColorStart() {
        activity?.apply {
            Glide.with(this).load(R.drawable.splash_icon).into(binding.imageView)

            val window: Window = this.window
            window.statusBarColor =
                ResourcesCompat.getColor(resources, R.color.toolBarBackgroundColor, null)
            window.navigationBarColor =
                ResourcesCompat.getColor(resources, R.color.toolBarBackgroundColor, null)
        }
    }

    private fun setStatusBarColorEnd() {
        activity?.apply {
            val window: Window = this.window
            window.statusBarColor =
                ResourcesCompat.getColor(resources, R.color.toolBarBackgroundColor, null)
            window.navigationBarColor =
                ResourcesCompat.getColor(resources, R.color.toolBarBackgroundColor, null)
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val nw = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
        return when {
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

}