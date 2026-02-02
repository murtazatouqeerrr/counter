package com.example.counterapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.counterapp.util.MonthlyResetScheduler

class CounterApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        MonthlyResetScheduler.scheduleMonthlyReset(this)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Counter App",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Counter app notifications"
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "counter_app_channel"
    }
}