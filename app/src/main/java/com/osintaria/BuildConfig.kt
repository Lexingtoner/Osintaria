package com.osintaria

/**
 * Build configuration constants for OSINTARIA.
 * These constants are used for performance tuning and feature flags.
 */
object BuildConfig {
    const val DEBUG_LATENCY = true  // Show latency in HUD
    const val DEBUG_THERMAL = true  // Show thermal status
    const val ENABLE_AR_CORE = true  // Use ARCore if available
    const val ENABLE_GPU_DELEGATE = true  // Use GPU for TFLite
    const val ENABLE_XNNPACK = true  // Use XNNPACK for CPU fallback

    // Performance tuning
    const val RECOGNITION_FRAME_INTERVAL = 3  // Every Nth frame
    const val FACE_BBOX_SMOOTHING_ALPHA = 0.35f
    const val EMBEDDING_CACHE_SIZE = 10  // LRU cache for recent embeddings
    const val EMBEDDING_LOOKUP_BATCH_SIZE = 100

    // ML Thresholds
    const val FACE_DETECTION_MIN_SIZE = 0.12f  // 12% of frame width
    const val FACE_EMBEDDING_THRESHOLD = 0.72f  // Cosine similarity
    const val FACE_CONFIDENCE_MIN = 0.5f

    // Tuning
    const val THERMAL_THROTTLE_LIGHT_INTERVAL = 3
    const val THERMAL_THROTTLE_MODERATE_INTERVAL = 5
    const val THERMAL_THROTTLE_SEVERE_INTERVAL = 10

    // Thread configuration
    const val EMBEDDING_INFERENCE_THREADS = 2
    const val CAMERA_EXECUTOR_THREADS = 1

    // LLM Configuration
    const val LLM_MAX_TOKENS = 256
    const val LLM_TEMPERATURE = 0.3f
    const val LLM_TOP_K = 20
    const val LLM_RANDOM_SEED = 42L

    // Database
    const val DATABASE_NAME = "osintaria.db"
    const val DATABASE_VERSION = 1
}

