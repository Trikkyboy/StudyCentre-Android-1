package com.studycentre.app.data.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "seats", indices = [Index(value = ["seatNumber"], unique = true)])
data class Seat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val seatNumber: String,       // e.g. "A1", "12"
    val hasLocker: Boolean = false,
    val isOccupied: Boolean = false,
    val occupiedByMemberId: Long? = null,
    val shift: String = "Full Day"
)
