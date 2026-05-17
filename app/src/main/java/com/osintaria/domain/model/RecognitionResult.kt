package com.osintaria.domain.model

/**
 * Result of face recognition matching against database.
 */
data class RecognitionResult(
    val subjectId: Long,
    val confidence: Float,  // 0.0 - 1.0, cosine similarity score
    val matchedAt: Long = System.currentTimeMillis()
)

