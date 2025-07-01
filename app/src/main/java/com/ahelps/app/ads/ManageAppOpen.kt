package com.ahelps.app.ads

import android.app.Activity
import android.util.Log
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
//import com.google.android.gms.ads.appopen.AppOpenAd
//import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback
import com.ahelps.app.helpers.ApplicationClass
import com.ahelps.app.helpers.Constants.appOpenAndInterstitialTime
import com.ahelps.app.helpers.Constants.appOpenAndInterstitialTimeElapsed
import com.ahelps.app.helpers.Constants.appOpen_Ad_Time
import com.ahelps.app.helpers.Constants.isPremium
import java.util.*
import java.util.concurrent.TimeUnit

//*Prefetches App Open Ads.
class ManageAppOpen(private val myApplication: ApplicationClass) : LifecycleObserver
//    ActivityLifecycleCallbacks
{
//    private var appOpenAd: AppOpenAd? = null
//    private lateinit var loadCallback: AppOpenAdLoadCallback
    private var currentActivity: Activity? = null
    private var constraintLayout: ConstraintLayout? = null
    private var blackView: View? = null
    private var loadTime: Long = 0 // to keep track of time because ad expires 4 hours after loading
    var appOpenAdTimeElapsed = 0L

    //*LifecycleObserver methods
    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onStart() {
        if (!isPremium) {
            showAdIfAvailable("ca-app-pub-4628045495959607/5173740633")
        }
        Log.d(LOG_TAG, "onStart")
    }

    //*Request an ad
    fun fetchAd(adId: String) {
        if (!isPremium) {
            // Have unused ad, no need to fetch another.
//            if (isAdAvailable) {
//                return
//            }
//            loadCallback = object : AppOpenAdLoadCallback() {
//                //**Called when an app open ad has loaded.**@param ad the loaded app open ad.
//                override fun onAdLoaded(appOpenAd: AppOpenAd) {
//                    //   super.onAdLoaded(appOpenAd);
//                    this@ManageAppOpen.appOpenAd = appOpenAd
//                    loadTime = Date().time
//                }
//
//                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
//                    // super.onAdFailedToLoad(loadAdError);
//                    Log.i("fdsfdsff", "onAdFailedToLoad: app open ad ${loadAdError.message} ")
//                }
//            }
//            try {
//                val request = adRequest
//                AppOpenAd.load(myApplication, adId, request, AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT, loadCallback)
//            } catch (e: Exception) {
//                Log.i("exception", "fetchAd: \$e")
//            }
        }
    }

    //*Utility method to check if ad was loaded more than n hours ago.
    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long): Boolean {
        val dateDifference = Date().time - loadTime
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < numMilliSecondsPerHour * numHours
    }

    //*Utility method that checks if ad exists and can be shown.
//    private val isAdAvailable: Boolean
//        get() = appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4) && !isSplash

    //*Shows the ad if one isn't already showing.
    private fun showAdIfAvailable(placementId: String) {
        Log.i("dakjfndj", "showAdIfAvailable: show")
        if (!isPremium && (timeDifference(appOpenAdTimeElapsed) > appOpen_Ad_Time)
            && (timeDifference(appOpenAndInterstitialTimeElapsed) > appOpenAndInterstitialTime)
        ) {
            Log.i("dakjfndj", "showAdIfAvailable: show 2")
            // Only show ad if there is not already an app open ad currently showing
            // and an ad is available.
//            if (!isShowingAd && isAdAvailable && !isInterstitialAdShowing) {
//                Log.i("dakjfndj", "showAdIfAvailable: show 3")
//                Log.d(LOG_TAG, "Will show ad.")
//                val fullScreenContentCallback: FullScreenContentCallback = object : FullScreenContentCallback() {
//                    override fun onAdDismissedFullScreenContent() {
//                        // Set the reference to null so isAdAvailable() returns false.
//                        try {
//                            if (blackView != null || constraintLayout != null) {
//                                constraintLayout!!.removeView(blackView)
//                            }
//                        } catch (e: Exception) {
//                            e.printStackTrace()
//                        }
//                        appOpenAd = null
//                        isShowingAd = false
//                        isAppOpenAdShowing = false
//                        appOpenAdTimeElapsed = Calendar.getInstance().timeInMillis
//                        appOpenAndInterstitialTimeElapsed = Calendar.getInstance().timeInMillis
//                        fetchAd(placementId)
//                    }
//
//                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {}
//                    override fun onAdShowedFullScreenContent() {
//                        isShowingAd = true
//                        isAppOpenAdShowing = true
//                        try {
//                            blackView = View(currentActivity)
//                            val lp = WindowManager.LayoutParams()
//                            lp.width = WindowManager.LayoutParams.MATCH_PARENT
//                            lp.height = WindowManager.LayoutParams.MATCH_PARENT
//                            ViewCompat.setElevation(blackView!!, 50f)
//                            blackView!!.elevation = 50f
//                            blackView!!.layoutParams = lp
//                            blackView!!.setBackgroundColor(Color.BLACK)
//                            blackView!!.invalidate()
//                            constraintLayout = currentActivity!!.findViewById(R.id.main_layout)
//                            if (constraintLayout != null && blackView != null) {
//                                constraintLayout!!.addView(blackView)
//                            }
//                        } catch (e: Exception) {
//                            e.printStackTrace()
//                        }
//                    }
//                }
//                appOpenAd!!.fullScreenContentCallback = fullScreenContentCallback
//                if (currentActivity != null && !isInterstitialAdShowing) {
//                    appOpenAd!!.show(currentActivity!!)
//                }
//            } else {
//                Log.d(LOG_TAG, "Can not show ad.")
//                fetchAd(placementId)
//            }
        }
    }

    private fun timeDifference(millis: Long): Int {
        val current = Calendar.getInstance().timeInMillis
        val elapsedTime = current - millis
        return TimeUnit.MILLISECONDS.toSeconds(elapsedTime).toInt()
    }

    //*Creates and returns ad request .
//    private val adRequest: AdRequest
//        get() = AdRequest.Builder().build()
//
//    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivityStarted(activity: Activity) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivityResumed(activity: Activity) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivityPaused(activity: Activity) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivityStopped(activity: Activity) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
//        if (activity !is AdActivity) currentActivity = activity
//    }
//
//    override fun onActivityDestroyed(activity: Activity) {
//        currentActivity = null
//    }

    companion object {
        private const val LOG_TAG = "AppOpenManager"
        private var isShowingAd = false
    }

    //*Constructor
    init {
//        myApplication.registerActivityLifecycleCallbacks(this) //register interface for current activity to listen to all current activity events.
        ProcessLifecycleOwner.get().lifecycle.addObserver(this) //listen for foregrounding events in your app
    }
}