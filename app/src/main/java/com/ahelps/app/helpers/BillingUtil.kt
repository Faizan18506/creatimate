package com.ahelps.app.helpers

import android.app.Activity
import com.funsol.iap.billing.FunSolBillingHelper

class BillingUtil constructor(private val context: Activity) {

    fun isPremium(): Boolean {
        val inApp = isInApp()
        val subs = isSubscription()

        return inApp || subs
    }

    private fun isSubscription(): Boolean {
        return FunSolBillingHelper(context).isSubsPremiumUser()
    }

    private fun isInApp(): Boolean {
        return FunSolBillingHelper(context).isInAppPremiumUserByInAppKey(Constants.LIFE_TIME)
    }
}