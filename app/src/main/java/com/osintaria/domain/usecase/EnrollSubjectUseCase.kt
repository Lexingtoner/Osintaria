package com.osintaria.domain.usecase

import android.graphics.Bitmap
import com.osintaria.data.db.ScanEventDao
import com.osintaria.data.model.ScanEventEntity
import com.osintaria.data.repository.FaceEmbeddingRepository
import com.osintaria.data.repository.FaceEmbedding
import com.osintaria.data.repository.SubjectRepository
import com.osintaria.data.model.SubjectEntity
import com.osintaria.domain.model.Subject
import com.osintaria.ml.FaceEmbeddingHelper
import javax.inject.Inject

class EnrollSubjectUseCase @Inject constructor(
    private val subjectRepository: SubjectRepository,
    private val embeddingRepository: FaceEmbeddingRepository,
    private val scanEventDao: ScanEventDao
) {

    suspend operator fun invoke(
        name: String,
        role: String,
        department: String = "Unknown",
        embeddings: List<Pair<String, FloatArray>>,
        tags: List<String> = emptyList(),
        lastLocation: String = "Unknown"
    ): Long {
        // 1. Create subject entity
        val subject = Subject(
            id = 0,  // Will be auto-generated
            name = name,
            role = role,
            department = department,
            tags = tags,
            lastLocation = lastLocation,
            notes = "",
            thumbnailUri = null,
            enrolledAt = System.currentTimeMillis(),
            isPublic = false
        )

        // 2. Insert subject and get ID
        val subjectId = subjectRepository.insert(subject)

        // 3. Store face embeddings
        val faceEmbeddings = embeddings.map { (angle, vector) ->
            FaceEmbedding(
                subjectId = subjectId,
                vector = vector,
                captureAngle = angle,
                createdAt = System.currentTimeMillis()
            )
        }
        embeddingRepository.insertAll(faceEmbeddings)

        // 4. Log enrollment event
        val event = ScanEventEntity(
            subjectId = subjectId,
            confidence = 1.0f,
            location = null,
            timestamp = System.currentTimeMillis()
        )
        scanEventDao.insert(event)

        return subjectId
    }
}

