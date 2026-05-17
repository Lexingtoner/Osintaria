package com.osintaria.domain.usecase

import android.graphics.Bitmap
import com.osintaria.data.repository.FaceEmbeddingRepository
import com.osintaria.data.repository.SubjectRepository
import com.osintaria.domain.model.RecognitionResult
import com.osintaria.domain.model.Subject
import com.osintaria.ml.FaceEmbeddingHelper
import javax.inject.Inject

class RecognizeFaceUseCase @Inject constructor(
    private val embeddingHelper: FaceEmbeddingHelper,
    private val embeddingRepository: FaceEmbeddingRepository,
    private val subjectRepository: SubjectRepository
) {

    suspend operator fun invoke(faceBitmap: Bitmap): Pair<RecognitionResult, Subject>? {
        // 1. Generate embedding
        val embedding = embeddingHelper.getEmbedding(faceBitmap)

        // 2. Find match in database
        val recognitionResult = embeddingRepository.findMatch(embedding) ?: return null

        // 3. Fetch subject details
        val subject = subjectRepository.getById(recognitionResult.subjectId) ?: return null

        return Pair(recognitionResult, subject)
    }
}

