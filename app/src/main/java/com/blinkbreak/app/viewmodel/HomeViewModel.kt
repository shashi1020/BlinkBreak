package com.blinkbreak.app.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.work.*
import com.blinkbreak.app.service.BlinkDetectionWorker
import com.blinkbreak.app.service.BlinkTrackingService
import com.blinkbreak.app.util.BlinkRateTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val blinkRateTracker: BlinkRateTracker
) : AndroidViewModel(application) {

    private val WORK_NAME = "blink_periodic_work"
    private val _serviceActive = MutableStateFlow(false)
    val serviceActive: StateFlow<Boolean> = _serviceActive
    val blinkRate: StateFlow<Int> = blinkRateTracker.blinkRate

    fun toggleBlinkService() {
        if (_serviceActive.value) stopBlinkService() else startBlinkService()
        _serviceActive.value = !_serviceActive.value
    }

    private fun startBlinkService() {
        // 1-minute foreground service
        Intent(getApplication(), BlinkTrackingService::class.java).also {
            ContextCompat.startForegroundService(getApplication(), it)
        }
        // periodic hourly restart (only if device awake)
        val req = PeriodicWorkRequestBuilder<BlinkDetectionWorker>(1, TimeUnit.HOURS)
            .setInitialDelay(1, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(getApplication())
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.REPLACE, req)

        blinkRateTracker.start()
    }

    private fun stopBlinkService() {
        // stop service & cancel work
        Intent(getApplication(), BlinkTrackingService::class.java).also {
            getApplication<Application>().stopService(it)
        }
        WorkManager.getInstance(getApplication())
            .cancelUniqueWork(WORK_NAME)

        blinkRateTracker.stop()
    }
}
