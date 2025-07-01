package com.ahelps.app.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.ahelps.app.BuildConfig
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.FullScreenContentCallback
//import com.google.android.gms.ads.LoadAdError
//import com.google.android.gms.ads.rewarded.RewardedAd
//import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.Calendar
import java.util.concurrent.TimeUnit

object RewardedAdsHelper {
    var isLoadingRewardedAds = false
    var isRewardedAdsLoaded = false
    var isShowingRewarded = false

    private var interstitialTimeElapsed = 0L
//    var mRewardedAd: RewardedAd? = null
    private var CAPPING_TIME = 1

    private val REWARDED_AD_UNIT_ID = if (BuildConfig.DEBUG) "ca-app-pub-3940256099942544/5224354917" else "ca-app-pub-4628045495959607/2913574652"

    fun loadRewardedInterstitialAd(activity: Activity, callback: (status: Boolean) -> Unit) {
//        if (mRewardedAd == null) {
//            isLoadingRewardedAds = true
//            val adRequest = AdRequest.Builder().build()
//            RewardedAd.load(activity, REWARDED_AD_UNIT_ID, adRequest,
//                object : RewardedAdLoadCallback() {
//                    override fun onAdFailedToLoad(adError: LoadAdError) {
//                        super.onAdFailedToLoad(adError)
                        isLoadingRewardedAds = false
//                        mRewardedAd = null
                        callback(false)
//                    }
//
//                    override fun onAdLoaded(rewardedAd: RewardedAd) {
//                        mRewardedAd = rewardedAd
//                        isLoadingRewardedAds = false
//                        isRewardedAdsLoaded = true
//                        callback(true)
//                        super.onAdLoaded(rewardedAd)
//                    }
//                })
//        } else {
//            callback(true)
//        }
    }

    fun showRewardedAd(activity: Activity, dismissCallback: (Int) -> Unit) {
        if (isNetworkAvailable(activity) && timeDifference(interstitialTimeElapsed) > CAPPING_TIME) {
//            if (mRewardedAd != null) {
//                if (!Constants.isPauseActivity) {
//                    mRewardedAd?.show(activity) {
//                        dismissCallback(2)
//                    }
//                }
//                mRewardedAd!!.fullScreenContentCallback =
//                    object : FullScreenContentCallback() {
//                        override fun onAdDismissedFullScreenContent() {
//                            isShowingRewarded = false
//                            mRewardedAd = null
//
//                        }
//
//                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            dismissCallback(0)
//                            mRewardedAd = null
                            interstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                        }
//
//                        override fun onAdShowedFullScreenContent() {
//                            isShowingRewarded = true
//                            interstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                        }
//                    }
//
//            }
        }

    }

    private fun timeDifference(millis: Long): Int {
        val current = Calendar.getInstance().timeInMillis
        val elapsedTime = current - millis
        return TimeUnit.MILLISECONDS.toSeconds(elapsedTime).toInt()
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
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