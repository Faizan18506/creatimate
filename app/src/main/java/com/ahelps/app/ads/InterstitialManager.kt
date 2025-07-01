package com.ahelps.app.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.CountDownTimer
import android.util.Log
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.AdRequest
//import com.google.android.gms.ads.FullScreenContentCallback
//import com.google.android.gms.ads.LoadAdError
//import com.google.android.gms.ads.interstitial.InterstitialAd
//import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.ahelps.app.R
import com.ahelps.app.helpers.BillingUtil
import com.ahelps.app.helpers.Constants.appOpenAndInterstitialTime
import com.ahelps.app.helpers.Constants.appOpenAndInterstitialTimeElapsed
import com.ahelps.app.helpers.Constants.interstitial_ad_time
import com.ahelps.app.helpers.Constants.isAppOpenAdShowing
import kotlinx.coroutines.*
import java.util.*
import java.util.concurrent.TimeUnit

object InterstitialManager {

    private const val TAG = "InterstitialADTag"
    var interstitialTimeElapsed = 0L
//    private var mInterstitialAd: InterstitialAd? = null
    private var isAdLoading = false
    private var timer: CountDownTimer? = null

    fun showAndLoadInterstitial(activity: Activity,adId:String, canShowLoading: Boolean = true, callBack: () -> Unit) {
        if (!BillingUtil(activity).isPremium() && isNetworkAvailable(activity) && !isAppOpenAdShowing && (timeDifference(interstitialTimeElapsed) > interstitial_ad_time) && (timeDifference(appOpenAndInterstitialTimeElapsed) > appOpenAndInterstitialTime)) {
            if (canShowLoading) {
                Loading.showLoadingDialog(activity, activity.getString(R.string.loading_ad))
            }
            Log.i(TAG, "Ad Show")
//            startTimer(activity)
//            if (mInterstitialAd != null) {
//
//                CoroutineScope(Dispatchers.IO).launch {
//                    if (canShowLoading) {
//                        delay(1200)
//                    }
//                    withContext(Dispatchers.Main) {
//                        if (!isAppOpenAdShowing && !isPauseActivity) {
//                            Loading.hideLoadingDialog(activity)
//                            isInterstitialAdShowing = true
//                             mInterstitialAd?.show(activity)
//                                mInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
//                                    override fun onAdImpression() {
//                                        super.onAdImpression()
//                                        Log.i(TAG, "onAdImpression: Normal")
//                                        mInterstitialAd = null
//                                        Loading.hideLoadingDialog(activity)
//                                    }
//
//                                    override fun onAdDismissedFullScreenContent() {
//                                        super.onAdDismissedFullScreenContent()
//                                        Log.i(TAG, "onAdDismissedFullScreenContent: Normal")
//                                        isInterstitialAdShowing = false
//                                        Loading.hideLoadingDialog(activity)
//                                        callBack()
//                                        loadInterstitialAd(activity,adId)
//                                        interstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                                        appOpenAndInterstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                                    }
//
//                                    override fun onAdFailedToShowFullScreenContent(p0: AdError) {
//                                        super.onAdFailedToShowFullScreenContent(p0)
//                                        Log.i(TAG, "onAdFailedToShowFullScreenContent: Normal ${p0.message}")
//                                        isInterstitialAdShowing = false
//                                        Loading.hideLoadingDialog(activity)
//                                        callBack()
//                                    }
//                                }
//                        }
//                        Loading.hideLoadingDialog(activity)
//                    }
//                }
//            } else {
//                if (!isAdLoading)
//                    loadInterstitialAd(activity,adId)
                Loading.hideLoadingDialog(activity)
                callBack()
//            }
        } else {
            callBack()
        }
    }



    fun loadInterstitialAd(activity: Activity,adId:String) {
//        if (!BillingUtil(activity).isPremium()) {
//            if (mInterstitialAd == null) {
//                isAdLoading = true
//                Log.i(TAG, "Low Ad load called.")
//                InterstitialAd.load(activity, adId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
//                    override fun onAdFailedToLoad(adError: LoadAdError) {
//                        Log.i(TAG, adError.message)
//                        mInterstitialAd = null
                        isAdLoading = false
                        timer?.onFinish()
//                        Log.i(TAG, "Low Ad failed to load ${adError.message}")
//                    }
//
//                    override fun onAdLoaded(interstitialAd: InterstitialAd) {
//                        Log.i(TAG, "Low Ad Loaded")
//                        mInterstitialAd = interstitialAd
//                        isAdLoading = false
//                    }
//                })
//            }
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

//    private fun startTimer(activity: Activity) {
//        val totalTime: Long = 8000
//        timer = object : CountDownTimer(totalTime, 1000) {
//            override fun onTick(millisUntilFinished: Long) {
//                Log.i(TAG, "onTick: $millisUntilFinished")
//            }
//
//            override fun onFinish() {
//                Log.i(TAG, "onFinish: ")
//                LoadingDialog.hideLoadingDialog(activity)
//                timer?.cancel()
//            }
//        }
//        timer?.start()
//    }

}