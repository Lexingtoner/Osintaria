package com.osintaria.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "face_embeddings",
    foreignKeys = [ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class FaceEmbeddingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val vector: String,  // stored as JSON string, will be converted to FloatArray
    val captureAngle: String,  // "FRONT" | "LEFT_45" | "RIGHT_45" | "UP_15" | "DOWN_15"
    val createdAt: Long = System.currentTimeMillis()
)

