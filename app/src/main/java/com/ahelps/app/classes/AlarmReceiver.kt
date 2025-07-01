package com.ahelps.app.classes

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.funsol.iap.billing.FunSolBillingHelper
import com.ahelps.app.MainActivity
import com.ahelps.app.R
import com.ahelps.app.helpers.Constants
import com.ahelps.app.helpers.SharePref
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var pref: SharePref

    override fun onReceive(context: Context?, intent: Intent?) {

        if (context != null && intent != null) {
            when (intent.getIntExtra("requestCodee", 0)) {
                0 -> {
                    if (!FunSolBillingHelper(context).isInAppPremiumUserByInAppKey(Constants.LIFE_TIME)) {
                        makeNotification(context, "Congratulations", "You are awarded 2 free AI Messages, Start chatting NOW!", false)
                        setAlarmAgain0(context)
                    }
                }

                1 -> {
                    makeNotification(context, "Wanna make an AI friend?", "Chat with you AI buddy now!", true)
//                    setAlarmAgain1(context)
                }


            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun makeNotification(context: Context, title: String, text: String, isFriendNotify: Boolean) {
        val notifyIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val notifyPendingIntent = PendingIntent.getActivity(context, 0, notifyIntent, PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)

        val notification: NotificationCompat.Builder =
            NotificationCompat.Builder(context, "Ahelps").apply {
                this.setSmallIcon(R.drawable.splash_icon)
                this.setContentTitle(title)
                this.setContentText(text)
                this.setContentIntent(notifyPendingIntent)
                this.color = ContextCompat.getColor(context, R.color.buttonColor)
                this.setAutoCancel(true)
            }
        val notificationManager = (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "Ahelps",
                "User Engagement Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.setShowBadge(true)
            notificationManager.createNotificationChannel(channel)
        }
        with(NotificationManagerCompat.from(context)) {
            notify((1000..2343).random(), notification.build())
        }
    }

    private fun setAlarmAgain0(context: Context) {
        val i = Intent(context, AlarmReceiver::class.java)
        i.putExtra("requestCodee", 0)
        val pi = PendingIntent.getBroadcast(context, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarmManager: AlarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + (3 * (AlarmManager.INTERVAL_DAY)), pi)
    }


}