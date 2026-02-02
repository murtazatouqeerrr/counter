package com.example.counterapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.counterapp.util.MonthlyResetScheduler

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            MonthlyResetScheduler.rescheduleIfNeeded(context)
        }
    }
}