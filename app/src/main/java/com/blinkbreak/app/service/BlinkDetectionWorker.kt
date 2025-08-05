package com.blinkbreak.app.service

// File: blinkbreak/app/service/BlinkDetectionWorker.kt

import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters


class BlinkDetectionWorker(
    private val ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // Only restart if device is awake (user active)
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
        if (pm.isInteractive) {
            Intent(ctx, BlinkTrackingService::class.java).also { intent ->
                ContextCompat.startForegroundService(ctx, intent)
            }
        }
        return Result.success()
    }
}
