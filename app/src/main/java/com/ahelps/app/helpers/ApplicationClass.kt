package com.ahelps.app.helpers

import android.app.Application
import android.os.Build
import android.webkit.WebView
//import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp
import com.ahelps.app.ads.ManageAppOpen
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ApplicationClass : Application() {
    private var manageAppOpen: ManageAppOpen? = null
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (packageName != getProcessName()) {
                WebView.setDataDirectorySuffix(getProcessName())
            }
        }
//        MobileAds.initialize(this)
        FirebaseApp.initializeApp(this)
        manageAppOpen = ManageAppOpen(this)// Theme Mode


    }

}