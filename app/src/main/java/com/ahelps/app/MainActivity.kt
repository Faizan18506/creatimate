package com.ahelps.app

import android.app.AlarmManager
import android.app.AlertDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.res.Configuration
import android.content.res.Resources
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.navigation.fragment.NavHostFragment
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.MyContextWrapper
import com.ahelps.app.helpers.SharePref
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.ahelps.app.ads.Loading
import com.ahelps.app.ads.RewardInterstitial
import com.ahelps.app.ads.RewardedAdsHelper
import com.ahelps.app.classes.AlarmReceiver
import com.ahelps.app.databinding.WatchAdDialogBinding
import com.ahelps.app.helpers.Extensions.setOnOneClickListener
import com.ahelps.app.ui.MainFragment
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var pref: SharePref
    private var rewardedAdDialog: AlertDialog? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        forceUpdate()
        setAlarm()

//        GlobalScope.launch {
//            try {
//                FileDownloader.setup(this@MainActivity)
//                FileDownloader.init(this@MainActivity)
//                delay(100)
//                FileDownloader.getImpl().bindService()
//            } catch (_: java.lang.Exception) {
//            }
//        }

    }

    override fun attachBaseContext(context: Context) {
        pref = SharePref(context)
        val language: String = pref.getString(SharePref.lang, Locale.getDefault().language) ?: "en"
        super.attachBaseContext(MyContextWrapper.wrap(context, language))
        val locale = Locale(language)
        val resources: Resources = baseContext.resources
        val config: Configuration = resources.configuration
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
    }

    fun getImagesCount(): Int {
        return pref.getInt(SharePref.imageCount, 0)
    }

    fun addImagesCount(no: Int) {
        var count = pref.getInt(SharePref.imageCount, 0)
        count += no
        pref.setInt(SharePref.imageCount, count)
        Constants.imagePurchaseCallback()
    }

    fun deductImageCount() {
        val count = pref.getInt(SharePref.imageCount, 0)
        if (count > 0) {
            pref.setInt(SharePref.imageCount, count - 1)
        }
        Constants.imagePurchaseCallback()
    }

    fun addMessageCount(no: Int) {
        var count = pref.getInt(SharePref.messageCount, 5)
        count += no
        pref.setInt(SharePref.messageCount, count)
    }

    private fun resetMessageCount() {

        if (pref.getLong(SharePref.lastMsgTime, 10L) == 10L) {
            pref.setLong(SharePref.lastMsgTime, System.currentTimeMillis())
        } else {
            if (Constants.dayAgoMatch(
                    pref.getLong(
                        SharePref.lastMsgTime,
                        System.currentTimeMillis()
                    )
                )
            ) {
                if (pref.getInt(SharePref.messageCount, 5) < 5) {
                    pref.setLong(SharePref.lastMsgTime, System.currentTimeMillis())
                    pref.setInt(SharePref.messageCount, 5)
                }

            }
        }

    }

    fun deductMessageCount() {
        val count = pref.getInt(SharePref.messageCount, 5)
        if (count > 0) {
            pref.setInt(SharePref.messageCount, count - 1)
        }
    }

    private fun forceUpdate() {
        val appUpdateManager = AppUpdateManagerFactory.create(this)
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo
        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo: AppUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && appUpdateInfo.isUpdateTypeAllowed(
                    AppUpdateType.IMMEDIATE
                )
            ) {
                try {
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        AppUpdateType.IMMEDIATE,
                        this,
                        1000
                    )
                } catch (e: IntentSender.SendIntentException) {
                    e.printStackTrace()
                }
            }
        }
    }

//    fun downloadImage(url: String, callBack: (success: Boolean) -> Unit) {
//        try {
//            if (!File(Constants.APP_DIR).exists()) {
//                File(Constants.APP_DIR).mkdirs()
//            }
//        } catch (_: Exception) {
//        } catch (_: java.lang.Exception) {
//        }
//        val file = File(Constants.APP_DIR + File.separator + System.currentTimeMillis().toString() + ".jpg")
//        FileDownloader.getImpl().create(url).setWifiRequired(false).addHeader("cookie", "")
//            .setPath(file.absolutePath.toString()).setTag(file.name)
//            .setListener(object : FileDownloadListener() {
//                override fun pending(task: BaseDownloadTask?, soFarBytes: Int, totalBytes: Int) {}
//
//                override fun progress(task: BaseDownloadTask?, soFarBytes: Int, totalBytes: Int) {}
//
//                override fun completed(task: BaseDownloadTask?) {
//                    Toast.makeText(this@MainActivity, getString(R.string.downloaded), Toast.LENGTH_SHORT).show()
//                    callBack(true)
//                    try {
//                        this@MainActivity.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file))
//                        )
//                    } catch (_: java.lang.Exception) {
//                    } catch (_: Exception) {
//                    }
//                }
//
//                override fun paused(task: BaseDownloadTask?, soFarBytes: Int, totalBytes: Int) {}
//
//                override fun error(task: BaseDownloadTask?, e: Throwable?) {
//                    callBack(false)
//                    Toast.makeText(this@MainActivity, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show()
//                }
//
//                override fun warn(task: BaseDownloadTask?) {}
//            }).start()
//    }

    fun showRewardDialog() {
        rewardedAdDialog?.let {
            if (it.isShowing) {
                it.dismiss()
            }
        }
        val popUpBinding: WatchAdDialogBinding = WatchAdDialogBinding.inflate(layoutInflater)
        val builder: AlertDialog.Builder =
            AlertDialog.Builder(this, R.style.CustomAlertDialog).setView(popUpBinding.root)
        rewardedAdDialog = builder.create()
        rewardedAdDialog?.window?.setBackgroundDrawableResource(R.drawable.round_app_20_corner)
        rewardedAdDialog?.setCancelable(true)
        rewardedAdDialog?.show()
        popUpBinding.tvPremiumGetMore.setOnClickListener {
            rewardedAdDialog?.dismiss()
            val navHostFragment =
                supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
            val navController = navHostFragment.navController
            navController.navigate(R.id.premiumFragment)


        }
        popUpBinding.tvAdGetMore.setOnOneClickListener(500) {
            rewardedAdDialog?.dismiss()
            if (RewardedAdsHelper.isNetworkAvailable(this)) {
                Loading.showLoadingDialog(this, this.getString(R.string.loading_ad))
                RewardedAdsHelper.loadRewardedInterstitialAd(this) {
                    if (it) {
                        Loading.hideLoadingDialog(this)
                        RewardedAdsHelper.showRewardedAd(this) { number ->
                            when (number) {
                                2 -> {
                                    addMessageCount(2)
                                    Toast.makeText(
                                        this,
                                        "Congratulations, you got 2 free message.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                }
                            }
                        }
                    } else {
                        RewardInterstitial.loadInterstitialAd(
                            this,
                            getString(R.string.normal_interstitial)
                        ) { success ->
                            Loading.hideLoadingDialog(this)
                            if (success) {
                                RewardInterstitial.showAndLoadInterstitial(this) {
                                    addMessageCount(2)
                                    Toast.makeText(
                                        this,
                                        "Congratulations, you got 2 free message.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                Toast.makeText(this, "Try again later", Toast.LENGTH_SHORT).show()
                            }

                        }
                    }
                }
            } else {
                Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    fun showRewardAd(fragment:MainFragment) {
        if (RewardedAdsHelper.isNetworkAvailable(this)) {
            Loading.showLoadingDialog(this, this.getString(R.string.loading_ad))
            RewardedAdsHelper.loadRewardedInterstitialAd(this) {
                if (it) {
                    Loading.hideLoadingDialog(this)
                    RewardedAdsHelper.showRewardedAd(this) { number ->
                        when (number) {
                            2 -> {
                                addMessageCount(3)
                                Toast.makeText(
                                    this,
                                    "Congratulations, you got 2 free message.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                pref.setLong(SharePref.freeGift,System.currentTimeMillis())
                            }
                        }
                    }
                } else {
                    RewardInterstitial.loadInterstitialAd(
                        this,
                        getString(R.string.normal_interstitial)
                    ) { success ->
                        Loading.hideLoadingDialog(this)
                        if (success) {
                            RewardInterstitial.showAndLoadInterstitial(this) {

                                addMessageCount(2)
                                Toast.makeText(
                                    this,
                                    "Congratulations, you got 2 free message.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                pref.setLong(SharePref.freeGift,System.currentTimeMillis())
                            }
                        } else {
                            Toast.makeText(this, "Try again later", Toast.LENGTH_SHORT).show()
                        }

                    }
                }
            }
        } else {
            Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun setAlarm() {
        val i = Intent(this, AlarmReceiver::class.java)
        i.putExtra("requestCodee", 0)
        val pi = PendingIntent.getBroadcast(
            this,
            0,
            i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager: AlarmManager =
            this.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    override fun onPause() {
        super.onPause()
        Constants.isPauseActivity=true
    }

    override fun onResume() {
        super.onResume()
        Constants.isPauseActivity=false
    }
}

