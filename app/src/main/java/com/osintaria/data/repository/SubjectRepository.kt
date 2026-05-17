package com.osintaria.data.repository

import com.osintaria.data.db.SubjectDao
import com.osintaria.data.model.SubjectEntity
import com.osintaria.domain.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(
    private val subjectDao: SubjectDao
) {

    fun getAllFlow(): Flow<List<Subject>> = subjectDao.getAllFlow()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun getAll(): List<Subject> = subjectDao.getAll()
        .map { it.toDomain() }

    suspend fun getById(id: Long): Subject? = subjectDao.getById(id)
        ?.toDomain()

    suspend fun search(query: String): List<Subject> = subjectDao.search(query)
        .map { it.toDomain() }

    suspend fun insert(subject: Subject): Long {
        val entity = subject.toEntity()
        return subjectDao.insert(entity)
    }

    suspend fun update(subject: Subject) {
        val entity = subject.toEntity()
        subjectDao.update(entity)
    }

    suspend fun delete(subject: Subject) {
        val entity = subject.toEntity()
        subjectDao.delete(entity)
    }

    suspend fun count(): Int = subjectDao.count()

    private fun SubjectEntity.toDomain(): Subject = Subject(
        id = id,
        name = name,
        role = role,
        department = department,
        tags = tags.split(",").filter { it.isNotEmpty() },
        lastLocation = lastLocation,
        notes = notes,
        thumbnailUri = thumbnailUri,
        enrolledAt = enrolledAt,
        isPublic = isPublic,
        scanCount = scanCount
    )

    private fun Subject.toEntity(): SubjectEntity = SubjectEntity(
        id = id,
        name = name,
        role = role,
        department = department,
        tags = tags.joinToString(","),
        lastLocation = lastLocation,
        notes = notes,
        thumbnailUri = thumbnailUri,
        enrolledAt = enrolledAt,
        isPublic = isPublic,
        scanCount = scanCount
    )
}

