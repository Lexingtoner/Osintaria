package com.osintaria.data.repository

import com.osintaria.data.db.ScanEventDao
import com.osintaria.data.model.ScanEventEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

data class ScanEvent(
    val id: Long = 0,
    val subjectId: Long?,
    val confidence: Float,
    val location: String?,
    val timestamp: Long = System.currentTimeMillis()
)

@Singleton
class ScanEventRepository @Inject constructor(
    private val scanEventDao: ScanEventDao
) {

    fun getRecentFlow(): Flow<List<ScanEvent>> = scanEventDao.getAllFlow()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun getBySubjectId(subjectId: Long): List<ScanEvent> = scanEventDao.getBySubjectId(subjectId)
        .map { it.toDomain() }

    suspend fun getRecent(limit: Int = 100): List<ScanEvent> = scanEventDao.getRecent(limit)
        .map { it.toDomain() }

    suspend fun insert(event: ScanEvent): Long {
        val entity = ScanEventEntity(
            subjectId = event.subjectId,
            confidence = event.confidence,
            location = event.location,
            timestamp = event.timestamp
        )
        return scanEventDao.insert(entity)
    }

    suspend fun deleteBySubjectId(subjectId: Long) = scanEventDao.deleteBySubjectId(subjectId)

    private fun ScanEventEntity.toDomain(): ScanEvent = ScanEvent(
        id = id,
        subjectId = subjectId,
        confidence = confidence,
        location = location,
        timestamp = timestamp
    )
}

