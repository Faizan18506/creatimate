package com.ahelps.app.ads


import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.CountDownTimer
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.FullScreenContentCallback
//import com.google.android.gms.ads.LoadAdError
//import com.google.android.gms.ads.interstitial.InterstitialAd
//import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.ahelps.app.helpers.Constants.isInterstitialAdShowing
import java.util.Calendar
import java.util.concurrent.TimeUnit

object RewardInterstitial {

    private const val TAG = "InterstitialADTag"
    var interstitialTimeElapsed = 0L
//    private var mInterstitialAd: InterstitialAd? = null
    private var isAdLoading = false
    private var timer: CountDownTimer? = null

    fun showAndLoadInterstitial(activity: Activity, callBack: () -> Unit) {
//        if (mInterstitialAd != null && isNetworkAvailable(activity)) {
//            if (!isPauseActivity) {
//                isInterstitialAdShowing = true
//                mInterstitialAd?.show(activity)
//                mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
//                    override fun onAdImpression() {
//                        super.onAdImpression()
//                        Log.i(TAG, "onAdImpression: Normal")
//                        mInterstitialAd = null
//                    }
//
//                    override fun onAdDismissedFullScreenContent() {
//                        super.onAdDismissedFullScreenContent()
//                        Log.i(TAG, "onAdDismissedFullScreenContent: Normal")
//                        isInterstitialAdShowing = false
//                        callBack()
//                        interstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                        appOpenAndInterstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                    }
//
//                    override fun onAdFailedToShowFullScreenContent(p0: AdError) {
//                        super.onAdFailedToShowFullScreenContent(p0)
//                        Log.i(TAG, "onAdFailedToShowFullScreenContent: Normal ${p0.message}")
                        isInterstitialAdShowing = false
//                    }
//                }
//            }
//        }
    }


    fun loadInterstitialAd(activity: Activity, adId: String, callback: (success: Boolean) -> Unit) {
//        if (mInterstitialAd == null) {
//            isAdLoading = true
//            InterstitialAd.load(activity, adId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
//                override fun onAdFailedToLoad(adError: LoadAdError) {
//                    Log.i(TAG, adError.message)
//                    mInterstitialAd = null
                    isAdLoading = false
//                    timer?.onFinish()
                    callback(false)
//                }
//
//                override fun onAdLoaded(interstitialAd: InterstitialAd) {
//                    mInterstitialAd = interstitialAd
//                    callback(true)
//                    isAdLoading = false
//                }
//            })
//        } else {
//            callback(true)
//        }
    }


    private fun timeDifference(millis: Long): Int {
        val current = Calendar.getInstance().timeInMillis
        val elapsedTime = current - millis
        return TimeUnit.MILLISECONDS.toSeconds(elapsedTime).toInt()
    }

    private fun isNetworkAvailable(context: Context): Boolean {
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