package com.blinkbreak.app.di

import com.blinkbreak.app.util.BlinkDetector
import com.blinkbreak.app.util.BlinkRateTracker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    @Provides
    @Singleton
    fun provideExecutor(): Executor =
        Executors.newSingleThreadExecutor()

    @Provides
    @Singleton
    fun provideBlinkRateTracker(): BlinkRateTracker =
        BlinkRateTracker()

    @Provides
    @Singleton
    fun provideBlinkDetector(
        executor: Executor,
        blinkRateTracker: BlinkRateTracker
    ): BlinkDetector {
        return BlinkDetector(
            onBlinkDetected = { blinkRateTracker.onBlink() },
            backgroundExecutor = executor
        )
    }
}
