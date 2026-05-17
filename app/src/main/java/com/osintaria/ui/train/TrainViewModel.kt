package com.osintaria.ui.train

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osintaria.data.repository.FaceEmbedding
import com.osintaria.data.repository.FaceEmbeddingRepository
import com.osintaria.data.repository.SubjectRepository
import com.osintaria.domain.model.Subject
import com.osintaria.ml.FaceDetectorHelper
import com.osintaria.ml.FaceEmbeddingHelper
import com.osintaria.ml.cropFace
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrainUiState(
    val faceDetected: Boolean = false,
    val capturedAngles: List<String> = emptyList(),
    val captureProgress: Float = 0f,
    val enrollmentComplete: Boolean = false,
    val isProcessing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class TrainViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val embeddingRepository: FaceEmbeddingRepository,
    private val faceDetector: FaceDetectorHelper,
    private val embeddingHelper: FaceEmbeddingHelper
) : ViewModel() {

    private val _state = MutableStateFlow(TrainUiState())
    val state: StateFlow<TrainUiState> = _state.asStateFlow()

    private val REQUIRED_ANGLES = listOf("FRONT", "LEFT_45", "RIGHT_45", "UP_15", "DOWN_15")
    private val tempEmbeddings = mutableListOf<FloatArray>()
    
    private var lastFaceBitmap: Bitmap? = null

    fun getNextAngle(): String? {
        val capturedCount = _state.value.capturedAngles.size
        return if (capturedCount < REQUIRED_ANGLES.size) {
            REQUIRED_ANGLES[capturedCount]
        } else null
    }

    fun onCameraFrame(imageProxy: ImageProxy) {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                val faces = faceDetector.detectFaces(imageProxy)
                val hasFace = faces.isNotEmpty()
                
                if (hasFace) {
                    // Extract face bitmap for potential capture
                    val faceBitmap = imageProxy.cropFace(faces.first().second)
                    lastFaceBitmap?.recycle()
                    lastFaceBitmap = faceBitmap
                }

                _state.update { it.copy(faceDetected = hasFace) }
            } catch (e: Exception) {
                // Ignore detection errors
            } finally {
                imageProxy.close()
            }
        }
    }

    fun captureAngle() {
        val currentAngle = getNextAngle() ?: return
        val bitmap = lastFaceBitmap ?: return
        
        viewModelScope.launch {
            _state.update { it.copy(isProcessing = true, error = null) }
            try {
                val embedding = embeddingHelper.getEmbedding(bitmap)
                tempEmbeddings.add(embedding)
                
                val newCaptures = _state.value.capturedAngles + currentAngle
                _state.update { it.copy(
                    capturedAngles = newCaptures,
                    captureProgress = newCaptures.size.toFloat() / REQUIRED_ANGLES.size,
                    isProcessing = false
                ) }

                if (newCaptures.size >= REQUIRED_ANGLES.size) {
                    finalizeEnrollment()
                }
            } catch (e: Exception) {
                _state.update { it.copy(isProcessing = false, error = e.message) }
            }
        }
    }

    private suspend fun finalizeEnrollment() {
        val name = "SUBJECT_${System.currentTimeMillis() % 10000}"
        
        val subject = Subject(
            id = 0,
            name = name,
            role = "NEW_SUBJECT",
            department = "UNASSIGNED",
            tags = emptyList(),
            lastLocation = "ENROLLMENT_CENTER",
            notes = "Auto-enrolled from TrainScreen",
            thumbnailUri = null,
            enrolledAt = System.currentTimeMillis()
        )

        val subjectId = subjectRepository.insert(subject)
        
        val embeddings = tempEmbeddings.mapIndexed { index, vector ->
            FaceEmbedding(
                subjectId = subjectId,
                vector = vector,
                captureAngle = REQUIRED_ANGLES[index]
            )
        }
        
        embeddingRepository.insertAll(embeddings)
        _state.update { it.copy(enrollmentComplete = true) }
    }

    fun reset() {
        tempEmbeddings.clear()
        _state.value = TrainUiState()
    }

    override fun onCleared() {
        super.onCleared()
        lastFaceBitmap?.recycle()
    }
}
