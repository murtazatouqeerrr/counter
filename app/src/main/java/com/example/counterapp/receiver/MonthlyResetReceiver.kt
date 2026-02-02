package com.example.counterapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.counterapp.util.CounterPreferences
import com.example.counterapp.util.MonthlyResetScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MonthlyResetReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.example.counterapp.ACTION_MONTHLY_RESET") {
            CoroutineScope(Dispatchers.IO).launch {
                val preferences = CounterPreferences(context)
                
                // Only reset if auto-reset is enabled
                if (preferences.isAutoResetEnabled()) {
                    preferences.setCounterValue(0)
                    
                    // Reschedule for next month
                    MonthlyResetScheduler.scheduleMonthlyReset(context)
                }
            }
        }
    }
}