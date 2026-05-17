package com.osintaria.ml

import com.osintaria.data.db.EmbeddingDao
import com.osintaria.domain.model.RecognitionResult
import com.osintaria.util.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmbeddingMatcher @Inject constructor(
    private val embeddingDao: EmbeddingDao
) {
    // Threshold: cosine similarity > 0.72 → same person
    private val MATCH_THRESHOLD = 0.72f

    suspend fun findMatch(queryEmbedding: FloatArray): RecognitionResult? =
        withContext(Dispatchers.Default) {
            val candidates = embeddingDao.getAll()
            if (candidates.isEmpty()) return@withContext null

            var bestScore = 0f
            var bestSubjectId = -1L

            for (candidate in candidates) {
                try {
                    val candidateVector = parseFloatArray(candidate.vector)
                    // Optimization: For L2-normalized vectors, cosine similarity = dot product
                    val score = dotProduct(queryEmbedding, candidateVector)
                    
                    if (score > bestScore) {
                        bestScore = score
                        bestSubjectId = candidate.subjectId
                    }
                } catch (e: Exception) {
                    continue
                }
            }

            if (bestScore >= MATCH_THRESHOLD) {
                RecognitionResult(
                    subjectId = bestSubjectId,
                    confidence = bestScore,
                    matchedAt = System.currentTimeMillis()
                )
            } else null
        }

    private fun dotProduct(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dot = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
        }
        return dot
    }

    private fun parseFloatArray(jsonString: String): FloatArray {
        return try {
            Json.decodeFromString<FloatArray>(jsonString)
        } catch (e: Exception) {
            Logger.error("Failed to parse embedding vector from JSON", e)
            FloatArray(128)
        }
    }
}
