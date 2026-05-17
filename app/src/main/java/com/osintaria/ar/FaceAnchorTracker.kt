package com.osintaria.ar

import android.graphics.RectF
import com.osintaria.domain.model.RecognitionResult
import com.osintaria.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class TrackedFace(
    val id: Int,
    val boundingBox: RectF,           // normalized [0,1] coordinates
    val recognitionResult: RecognitionResult?,
    val subject: Subject?,
    val trackingConfidence: Float,
    val isLocked: Boolean = false,
    val bioText: String = "",
    val isStreaming: Boolean = false
)

@Singleton
class FaceAnchorTracker @Inject constructor() {

    private val _trackedFaces = MutableStateFlow<List<TrackedFace>>(emptyList())
    val trackedFaces: StateFlow<List<TrackedFace>> = _trackedFaces

    // Kalman-style smoothing per face ID
    private val smoothedBoxes = mutableMapOf<Int, RectF>()
    private val ALPHA = 0.35f   // smoothing factor — lower = smoother, higher = more responsive

    fun updateFaces(
        detected: List<Pair<Int, RectF>>,
        results: Map<Int, Pair<RecognitionResult, Subject>?>
    ) {
        val updated = dete`cted.map { (id, rawBox) ->
            val smoothed = smoothedBoxes[id]?.let { prev ->
                RectF(
                    lerp(prev.left, rawBox.left, ALPHA),
                    lerp(prev.top, rawBox.top, ALPHA),
                    lerp(prev.right, rawBox.right, ALPHA),
                    lerp(prev.bottom, rawBox.bottom, ALPHA)
                )
            } ?: rawBox
            smoothedBoxes[id] = smoothed

            val resultData = results[id]
            TrackedFace(
                id = id,
                boundingBox = smoothed,
                recognitionResult = resultData?.first,
                subject = resultData?.second,
                trackingConfidence = 0.95f,
                isLocked = resultData != null
            )
        }
        // Evict stale entries
        smoothedBoxes.keys.retainAll(detected.map { it.first }.toSet())
        _trackedFaces.value = updated
    }

    fun updateBioText(faceId: Int, bioText: String, isStreaming: Boolean = false) {
        _trackedFaces.value = _trackedFaces.value.map { face ->
            if (face.id == faceId) {
                face.copy(bioText = bioText, isStreaming = isStreaming)
            } else face
        }
    }

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
}

