package com.studycentre.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String = "",
    val idProofNumber: String = "",
    val photoPath: String? = null,
    val joinDate: Long = System.currentTimeMillis(),
    val shift: String = "Full Day",       // e.g. Morning, Evening, Night, Full Day
    val seatId: Long? = null,
    val feePlan: String = "Monthly",      // Monthly, Quarterly, Yearly
    val monthlyFee: Double = 0.0,
    val feeDueDate: Long = System.currentTimeMillis(),
    val pendingAmount: Double = 0.0,      // > 0 means the last payment was partial
    val isActive: Boolean = true,
    val notes: String = ""
) {
    /** Human-friendly member ID for display, receipts, and QR codes. */
    val memberCode: String get() = "NDL-%04d".format(id)
}
