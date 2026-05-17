package com.osintaria.data.repository

import com.osintaria.data.db.EmbeddingDao
import com.osintaria.data.model.FaceEmbeddingEntity
import com.osintaria.ml.EmbeddingMatcher
import com.osintaria.util.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class FaceEmbedding(
    val id: Long = 0,
    val subjectId: Long,
    val vector: FloatArray,
    val captureAngle: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Singleton
class FaceEmbeddingRepository @Inject constructor(
    private val embeddingDao: EmbeddingDao,
    private val embeddingMatcher: EmbeddingMatcher
) {

    suspend fun insert(embedding: FaceEmbedding): Long = withContext(Dispatchers.IO) {
        val entity = FaceEmbeddingEntity(
            subjectId = embedding.subjectId,
            vector = Json.encodeToString(embedding.vector),
            captureAngle = embedding.captureAngle,
            createdAt = embedding.createdAt
        )
        embeddingDao.insert(entity)
    }

    suspend fun insertAll(embeddings: List<FaceEmbedding>): Unit = withContext(Dispatchers.IO) {
        val entities = embeddings.map { embedding ->
            FaceEmbeddingEntity(
                subjectId = embedding.subjectId,
                vector = Json.encodeToString(embedding.vector),
                captureAngle = embedding.captureAngle,
                createdAt = embedding.createdAt
            )
        }
        embeddingDao.insertAll(entities)
    }

    suspend fun getBySubjectId(subjectId: Long): List<FaceEmbedding> = withContext(Dispatchers.IO) {
        embeddingDao.getBySubjectId(subjectId).map { entity ->
            FaceEmbedding(
                id = entity.id,
                subjectId = entity.subjectId,
                vector = parseFloatArray(entity.vector),
                captureAngle = entity.captureAngle,
                createdAt = entity.createdAt
            )
        }
    }

    suspend fun deleteBySubjectId(subjectId: Long): Unit = withContext(Dispatchers.IO) {
        embeddingDao.deleteBySubjectId(subjectId)
    }

    suspend fun findMatch(queryEmbedding: FloatArray) = embeddingMatcher.findMatch(queryEmbedding)

    private fun parseFloatArray(jsonString: String): FloatArray {
        return try {
            Json.decodeFromString<FloatArray>(jsonString)
        } catch (e: Exception) {
            Logger.error("Failed to parse embedding vector from JSON", e)
            FloatArray(128)
        }
    }
}
