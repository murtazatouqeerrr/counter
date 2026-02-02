package com.example.counterapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.example.counterapp.util.CounterPreferences
import com.example.counterapp.util.MonthlyResetScheduler
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings_container, SettingsFragment())
                .commit()
        }
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    class SettingsFragment : PreferenceFragmentCompat() {

        private lateinit var counterPreferences: CounterPreferences

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.preferences, rootKey)
            
            counterPreferences = CounterPreferences(requireContext())
            
            setupAutoResetPreference()
            setupManualResetPreference()
        }

        private fun setupAutoResetPreference() {
            val autoResetPref = findPreference<SwitchPreferenceCompat>("auto_reset_enabled")
            autoResetPref?.setOnPreferenceChangeListener { _, newValue ->
                val enabled = newValue as Boolean
                if (enabled) {
                    MonthlyResetScheduler.scheduleMonthlyReset(requireContext())
                    Toast.makeText(
                        requireContext(),
                        R.string.auto_reset_enabled,
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    MonthlyResetScheduler.cancelMonthlyReset(requireContext())
                    Toast.makeText(
                        requireContext(),
                        R.string.auto_reset_disabled,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                true
            }
        }

        private fun setupManualResetPreference() {
            val manualResetPref = findPreference<Preference>("manual_reset")
            manualResetPref?.setOnPreferenceClickListener {
                lifecycleScope.launch {
                    counterPreferences.setCounterValue(0)
                    Toast.makeText(
                        requireContext(),
                        R.string.counter_reset,
                        Toast.LENGTH_SHORT
                    ).show()
                }
                true
            }
        }
    }
}