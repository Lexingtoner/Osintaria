package com.osintaria.util

import android.util.Log

/**
 * Simple logging utility for OSINTARIA.
 */
object Logger {
    private const val TAG = "OSINTARIA"
    
    @Volatile
    private var isDebugEnabled = true

    fun debug(message: String, throwable: Throwable? = null) {
        if (isDebugEnabled) {
            Log.d(TAG, message, throwable)
        }
    }

    fun info(message: String, throwable: Throwable? = null) {
        Log.i(TAG, message, throwable)
    }

    fun warning(message: String, throwable: Throwable? = null) {
        Log.w(TAG, message, throwable)
    }

    fun error(message: String, throwable: Throwable? = null) {
        Log.e(TAG, message, throwable)
    }

    fun setDebugEnabled(enabled: Boolean) {
        isDebugEnabled = enabled
    }

    // Specialized logging
    fun logFaceDetection(faceCount: Int, latencyMs: Long) {
        debug("Face Detection: $faceCount faces detected in ${latencyMs}ms")
    }

    fun logEmbeddingGeneration(latencyMs: Long) {
        debug("Embedding Generation: completed in ${latencyMs}ms")
    }

    fun logRecognitionMatch(subjectName: String, confidence: Float, latencyMs: Long) {
        info("Recognition Match: $subjectName (${confidence * 100}%) in ${latencyMs}ms")
    }

    fun logRecognitionNoMatch(confidence: Float) {
        debug("Recognition No Match: best confidence ${confidence * 100}% below threshold")
    }

    fun logLlmSynthesis(duration: Long) {
        debug("LLM Synthesis: completed in ${duration}ms")
    }

    fun logThermalThrottling(level: String) {
        warning("Thermal Throttling Applied: $level")
    }

    fun logDatabaseOperation(operation: String, duration: Long) {
        debug("Database Operation: $operation completed in ${duration}ms")
    }

    fun logCameraFrame(frameNumber: Long, width: Int, height: Int) {
        debug("Camera Frame #$frameNumber: $width x $height")
    }
}

/**
 * Timing utility for performance analysis.
 */
class Timer {
    private var startTime = System.currentTimeMillis()

    fun elapsed(): Long = System.currentTimeMillis() - startTime

    fun reset() {
        startTime = System.currentTimeMillis()
    }

    fun logAndReset(label: String) {
        val duration = elapsed()
        Logger.debug("$label: ${duration}ms")
        reset()
    }
}

/**
 * App state manager.
 */
object AppState {
    enum class State {
        INITIALIZING,
        READY,
        SCANNING,
        TRAINING,
        ERROR,
        SHUTDOWN
    }

    private var currentState = State.INITIALIZING

    fun setState(state: State) {
        val old = currentState
        currentState = state
        Logger.info("State change: $old → $state")
    }

    fun getState(): State = currentState

    fun isReady(): Boolean = currentState == State.READY

    fun isScanning(): Boolean = currentState == State.SCANNING

    fun isTraining(): Boolean = currentState == State.TRAINING
}
