package com.studycentre.app.data.dao

import androidx.room.*
import com.studycentre.app.data.entities.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE memberId = :memberId ORDER BY paymentDate DESC")
    fun getPaymentsForMember(memberId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY paymentDate DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE paymentDate BETWEEN :start AND :end")
    suspend fun getTotalCollectedBetween(start: Long, end: Long): Double

    @Insert
    suspend fun insertPayment(payment: Payment): Long

    @Insert
    suspend fun insertAll(payments: List<Payment>)

    @Query("DELETE FROM payments")
    suspend fun clearAll()

    @Delete
    suspend fun deletePayment(payment: Payment)
}
