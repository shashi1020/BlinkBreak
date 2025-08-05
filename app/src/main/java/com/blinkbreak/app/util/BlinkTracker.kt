package com.blinkbreak.app.util

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Singleton

@Singleton
class BlinkRateTracker {
    private val blinkCount = AtomicInteger(0)
    private val _blinkRate = MutableStateFlow(0)
    val blinkRate: StateFlow<Int> = _blinkRate

    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    /** Start or restart the 30 s ticker. */
    fun start() {
        job?.cancel()
        job = scope.launch {
            while (isActive) {
                delay(60_000L)
                val count = blinkCount.getAndSet(0)
                _blinkRate.value = count   // scaled to “per minute”
            }
        }
    }

    /** Increment on each blink. */
    fun onBlink() {
        blinkCount.incrementAndGet()
    }

    /** Stop tracking. */
    fun stop() {
        job?.cancel()
        job = null
    }
}
