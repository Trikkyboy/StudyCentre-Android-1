package com.studycentre.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val checkInTime: Long = System.currentTimeMillis(),
    val checkOutTime: Long? = null,
    val date: String   // yyyy-MM-dd, for easy day-wise querying
)
