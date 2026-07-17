package com.studycentre.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

object PaymentStatus {
    const val PAID = "Paid"
    const val PARTIAL = "Partial"
}

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val amount: Double,
    val paymentDate: Long = System.currentTimeMillis(),
    val mode: String = "Cash",      // Cash, UPI, Card, Bank Transfer
    val status: String = PaymentStatus.PAID,
    val attachmentPath: String? = null,   // local path to uploaded proof image/PDF
    val periodStart: Long,
    val periodEnd: Long,
    val note: String = ""
)
