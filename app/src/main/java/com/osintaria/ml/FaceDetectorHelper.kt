package com.osintaria.ml

import android.graphics.RectF
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class FaceDetectorHelper @Inject constructor() {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.12f)
            .enableTracking()
            .build()
    )

    /**
     * Detects faces in the provided image and returns their bounding boxes normalized to [0,1].
     */
    suspend fun detectFaces(imageProxy: ImageProxy): List<Pair<Int, RectF>> =
        suspendCancellableCoroutine { cont ->
            val mediaImage = imageProxy.image
            if (mediaImage == null) {
                cont.resume(emptyList())
                return@suspendCancellableCoroutine
            }

            try {
                val image = InputImage.fromMediaImage(
                    mediaImage,
                    imageProxy.imageInfo.rotationDegrees
                )
                detector.process(image)
                    .addOnSuccessListener { faces ->
                        val width = imageProxy.width.toFloat()
                        val height = imageProxy.height.toFloat()
                        
                        val results = faces.map { face ->
                            val box = face.boundingBox
                            Pair(
                                face.trackingId ?: 0,
                                RectF(
                                    box.left / width,
                                    box.top / height,
                                    box.right / width,
                                    box.bottom / height
                                )
                            )
                        }
                        cont.resume(results)
                    }
                    .addOnFailureListener { cont.resumeWithException(it) }
            } catch (e: Exception) {
                cont.resumeWithException(e)
            }
        }
}
