package com.osintaria.ui.scan

import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.osintaria.ar.FaceAnchorTracker
import com.osintaria.domain.model.RecognitionResult
import com.osintaria.domain.model.Subject
import com.osintaria.domain.usecase.RecognizeFaceUseCase
import com.osintaria.ml.FaceDetectorHelper
import com.osintaria.ml.LlmInferenceHelper
import com.osintaria.ml.cropFace
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanUiState(
    val isAnalyzing: Boolean = false,
    val latencyMs: Long = 0L,
    val systemStatus: SystemStatus = SystemStatus.ONLINE,
    val arCoreAvailable: Boolean = false,
    val currentResult: Pair<RecognitionResult, Subject>? = null
)

enum class SystemStatus { ONLINE, SCANNING, LOCKED, OFFLINE }

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val faceDetector: FaceDetectorHelper,
    private val recognizeFace: RecognizeFaceUseCase,
    private val anchorTracker: FaceAnchorTracker,
    private val llmInference: LlmInferenceHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    val trackedFaces = anchorTracker.trackedFaces

    private var frameCounter = 0
    private val RECOGNITION_INTERVAL = 3
    
    private val activeBioJobs = mutableMapOf<Int, Job>()

    fun onCameraFrame(imageProxy: ImageProxy) {
        viewModelScope.launch(Dispatchers.Default) {
            val t0 = System.currentTimeMillis()

            try {
                val faces = faceDetector.detectFaces(imageProxy)

                frameCounter++
                val recognitionMap = if (frameCounter % RECOGNITION_INTERVAL == 0) {
                    faces.associate { (id, box) ->
                        try {
                            val crop = imageProxy.cropFace(box)
                            val result = recognizeFace(crop)
                            id to result
                        } catch (e: Exception) {
                            id to null
                        }
                    }
                } else emptyMap()

                anchorTracker.updateFaces(
                    detected = faces,
                    results = recognitionMap
                )

                // Start bio synthesis only for the most relevant face (e.g., first one recognized)
                // to avoid LLM concurrency issues on mobile hardware.
                recognitionMap.forEach { (id, result) ->
                    if (result != null && !activeBioJobs.containsKey(id) && activeBioJobs.isEmpty()) {
                        startBioSynthesis(id, result.second)
                    }
                }
                
                // Cleanup stale bio jobs
                val currentIds = faces.map { it.first }.toSet()
                activeBioJobs.keys.toList().forEach { id ->
                    if (!currentIds.contains(id)) {
                        activeBioJobs[id]?.cancel()
                        activeBioJobs.remove(id)
                    }
                }

                val latestResult = recognitionMap.values.filterNotNull().firstOrNull()

                val latency = System.currentTimeMillis() - t0
                _uiState.update {
                    it.copy(
                        latencyMs = latency,
                        isAnalyzing = faces.isNotEmpty(),
                        systemStatus = if (faces.isNotEmpty()) SystemStatus.SCANNING else SystemStatus.ONLINE,
                        currentResult = latestResult ?: it.currentResult
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(systemStatus = SystemStatus.OFFLINE) }
            } finally {
                imageProxy.close()
            }
        }
    }

    private fun startBioSynthesis(faceId: Int, subject: Subject) {
        activeBioJobs[faceId] = viewModelScope.launch {
            var lastBio = ""
            try {
                llmInference.synthesizeBio(subject).collect { bio ->
                    lastBio = bio
                    anchorTracker.updateBioText(faceId, bio, isStreaming = true)
                }
            } finally {
                anchorTracker.updateBioText(faceId, lastBio, isStreaming = false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeBioJobs.values.forEach { it.cancel() }
        llmInference.release()
    }
}
