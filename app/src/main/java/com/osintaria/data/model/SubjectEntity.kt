package com.osintaria.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val department: String,
    val tags: String,  // stored as JSON via TypeConverter
    val lastLocation: String,
    val notes: String,
    val thumbnailUri: String?,
    val enrolledAt: Long,
    val isPublic: Boolean = false,
    val scanCount: Int = 0
)

