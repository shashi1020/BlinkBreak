package com.blinkbreak.app.service


import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.blinkbreak.app.R
import com.blinkbreak.app.util.BlinkDetector
import com.blinkbreak.app.util.BlinkRateTracker
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject
import kotlinx.coroutines.*


@AndroidEntryPoint
@OptIn(ExperimentalGetImage::class)
class BlinkTrackingService : LifecycleService() {

    @Inject lateinit var blinkDetector: BlinkDetector
    @Inject lateinit var blinkRateTracker: BlinkRateTracker
    private lateinit var cameraProvider: ProcessCameraProvider
    private lateinit var imageAnalysis: ImageAnalysis

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        try {
            createNotificationChannel()
            blinkRateTracker.start()
            startForeground(NOTIFICATION_ID, buildNotification())
            startCameraStream()

            // Stop service after 1 minute
            serviceScope.launch {
                delay(60_000L)
                stopSelf()
            }

        } catch (e: Exception) {
            Log.e("BlinkTrackingService", "Service start failed", e)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        blinkDetector.cleanup()
        blinkRateTracker.stop()
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BlinkBreak")
            .setContentText("Monitoring blink rate in background")
            .setSmallIcon(R.drawable.ic_eye)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Blink Detection",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCameraStream() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()

            val analyzerExecutor = ContextCompat.getMainExecutor(this)

            imageAnalysis = ImageAnalysis.Builder()
                .setTargetResolution(android.util.Size(640, 480))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(analyzerExecutor) { imageProxy ->
                        try {
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                blinkDetector.detect(image, imageProxy)
                            } else {
                                imageProxy.close()
                            }
                        } catch (e: Exception) {
                            imageProxy.close()
                            Log.e("BlinkTrackingService", "Image processing failed", e)
                        }
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    imageAnalysis
                )
            } catch (e: Exception) {
                Log.e("BlinkTrackingService", "Camera binding failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }


    companion object {
        const val CHANNEL_ID = "blinkbreak_channel"
        const val NOTIFICATION_ID = 1
    }
}
