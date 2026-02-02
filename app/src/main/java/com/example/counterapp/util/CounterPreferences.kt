package com.example.counterapp.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CounterPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    suspend fun getCounterValue(): Int = withContext(Dispatchers.IO) {
        prefs.getInt(KEY_COUNTER_VALUE, DEFAULT_VALUE)
    }

    suspend fun setCounterValue(value: Int) = withContext(Dispatchers.IO) {
        prefs.edit {
            putInt(KEY_COUNTER_VALUE, value)
        }
    }

    fun getCounterValueSync(): Int {
        return prefs.getInt(KEY_COUNTER_VALUE, DEFAULT_VALUE)
    }

    fun setCounterValueSync(value: Int) {
        prefs.edit {
            putInt(KEY_COUNTER_VALUE, value)
        }
    }

    fun isAutoResetEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_RESET, DEFAULT_AUTO_RESET)
    }

    companion object {
        private const val PREFS_NAME = "counter_prefs"
        private const val KEY_COUNTER_VALUE = "counter_value"
        private const val KEY_AUTO_RESET = "auto_reset_enabled"
        private const val DEFAULT_VALUE = 0
        private const val DEFAULT_AUTO_RESET = true
    }
}