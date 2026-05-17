package com.osintaria.data.db

import androidx.room.*
import com.osintaria.data.model.ScanEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanEventDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ScanEventEntity): Long

    @Delete
    suspend fun delete(event: ScanEventEntity)

    @Query("SELECT * FROM scan_events WHERE id = :id")
    suspend fun getById(id: Long): ScanEventEntity?

    @Query("SELECT * FROM scan_events WHERE subjectId = :subjectId ORDER BY timestamp DESC")
    suspend fun getBySubjectId(subjectId: Long): List<ScanEventEntity>

    @Query("SELECT * FROM scan_events ORDER BY timestamp DESC")
    fun getAllFlow(): Flow<List<ScanEventEntity>>

    @Query("SELECT * FROM scan_events ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 100): List<ScanEventEntity>

    @Query("DELETE FROM scan_events WHERE subjectId = :subjectId")
    suspend fun deleteBySubjectId(subjectId: Long)

    @Query("SELECT COUNT(*) FROM scan_events WHERE subjectId = :subjectId")
    suspend fun countBySubjectId(subjectId: Long): Int
}

