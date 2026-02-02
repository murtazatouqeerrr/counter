package com.example.counterapp

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Menu
import android.view.MenuItem
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.lifecycle.lifecycleScope
import com.example.counterapp.databinding.ActivityMainBinding
import com.example.counterapp.util.CounterPreferences
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var counterPreferences: CounterPreferences
    private var currentCount = 0
    private var countAnimator: ValueAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        counterPreferences = CounterPreferences(this)
        
        setupToolbar()
        setupButtons()
        loadCounterValue()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }

    private fun setupButtons() {
        binding.btnAdd.setOnClickListener {
            performHapticFeedback()
            incrementCounter()
        }

        binding.btnRemove.setOnClickListener {
            performHapticFeedback()
            decrementCounter()
        }
    }

    private fun loadCounterValue() {
        lifecycleScope.launch {
            currentCount = counterPreferences.getCounterValue()
            binding.counterValue.text = currentCount.toString()
        }
    }

    private fun incrementCounter() {
        val oldValue = currentCount
        currentCount++
        saveAndAnimateCounter(oldValue, currentCount)
    }

    private fun decrementCounter() {
        val oldValue = currentCount
        currentCount--
        saveAndAnimateCounter(oldValue, currentCount)
    }

    private fun saveAndAnimateCounter(fromValue: Int, toValue: Int) {
        lifecycleScope.launch {
            counterPreferences.setCounterValue(toValue)
        }
        animateCounterChange(fromValue, toValue)
    }

    private fun animateCounterChange(fromValue: Int, toValue: Int) {
        countAnimator?.cancel()
        
        countAnimator = ValueAnimator.ofInt(fromValue, toValue).apply {
            duration = 300
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { animator ->
                binding.counterValue.text = animator.animatedValue.toString()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    binding.counterValue.text = toValue.toString()
                }
            })
            start()
        }
    }

    private fun performHapticFeedback() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        loadCounterValue()
    }

    override fun onDestroy() {
        super.onDestroy()
        countAnimator?.cancel()
    }
}