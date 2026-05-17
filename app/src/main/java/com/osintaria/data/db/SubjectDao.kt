package com.osintaria.data.db

import androidx.room.*
import com.osintaria.data.model.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity): Long

    @Update
    suspend fun update(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getById(id: Long): SubjectEntity?

    @Query("SELECT * FROM subjects ORDER BY enrolledAt DESC")
    fun getAllFlow(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY enrolledAt DESC")
    suspend fun getAll(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE name LIKE '%' || :query || '%' ORDER BY enrolledAt DESC")
    suspend fun search(query: String): List<SubjectEntity>

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun count(): Int
}

