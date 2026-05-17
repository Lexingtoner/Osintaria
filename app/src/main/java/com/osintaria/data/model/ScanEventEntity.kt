package com.osintaria.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "scan_events",
    foreignKeys = [ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"],
        childColumns = ["subjectId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ScanEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long?,  // null if incognito mode or no match
    val confidence: Float,  // match confidence if recognized
    val location: String?,  // null if anonymousScan is enabled
    val timestamp: Long = System.currentTimeMillis()
)

