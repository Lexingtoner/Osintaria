package com.osintaria.domain.model

/**
 * Domain model representing a subject for face recognition.
 * This is the clean architecture representation independent of database/UI specifics.
 */
data class Subject(
    val id: Long,
    val name: String,
    val role: String,
    val department: String,
    val tags: List<String>,
    val lastLocation: String,
    val notes: String,
    val thumbnailUri: String?,
    val enrolledAt: Long,
    val isPublic: Boolean = false,
    val scanCount: Int = 0
)

