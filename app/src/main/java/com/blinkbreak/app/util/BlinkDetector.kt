package com.blinkbreak.app.util

import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executor

class BlinkDetector(
    private val onBlinkDetected: () -> Unit,
    private val backgroundExecutor: Executor
) {

    private val detector: FaceDetector
    private var lastBlinkTime = 0L
    private val blinkCooldownMs = 500L

    init {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .enableTracking()
            .build()
        detector = FaceDetection.getClient(options)
    }

    fun detect(image: InputImage, imageProxy: ImageProxy) {
        detector.process(image)
            .addOnSuccessListener(backgroundExecutor) { faces ->
                processFaces(faces)
            }
            .addOnFailureListener { e ->
                Log.e("BlinkDetector", "Face detection failed", e)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun processFaces(faces: List<Face>) {
        val now = System.currentTimeMillis()
        if (now - lastBlinkTime < blinkCooldownMs) return

        for (face in faces) {
            val leftProb = face.leftEyeOpenProbability ?: continue
            val rightProb = face.rightEyeOpenProbability ?: continue
            if (leftProb < 0.3f && rightProb < 0.3f) {
                lastBlinkTime = now
                onBlinkDetected()
                break
            }
        }
    }

    fun cleanup() {
        detector.close()
    }
}
