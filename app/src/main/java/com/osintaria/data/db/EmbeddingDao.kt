package com.osintaria.data.db

import androidx.room.*
import com.osintaria.data.model.FaceEmbeddingEntity

@Dao
interface EmbeddingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(embedding: FaceEmbeddingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(embeddings: List<FaceEmbeddingEntity>)

    @Delete
    suspend fun delete(embedding: FaceEmbeddingEntity)

    @Query("SELECT * FROM face_embeddings WHERE id = :id")
    suspend fun getById(id: Long): FaceEmbeddingEntity?

    @Query("SELECT * FROM face_embeddings WHERE subjectId = :subjectId")
    suspend fun getBySubjectId(subjectId: Long): List<FaceEmbeddingEntity>

    @Query("SELECT * FROM face_embeddings ORDER BY createdAt DESC")
    suspend fun getAll(): List<FaceEmbeddingEntity>

    @Query("DELETE FROM face_embeddings WHERE subjectId = :subjectId")
    suspend fun deleteBySubjectId(subjectId: Long)

    @Query("SELECT COUNT(*) FROM face_embeddings WHERE subjectId = :subjectId")
    suspend fun countBySubjectId(subjectId: Long): Int
}

