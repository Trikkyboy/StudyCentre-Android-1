package com.studycentre.app.data.dao

import androidx.room.*
import com.studycentre.app.data.entities.AttendanceLog
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY checkInTime DESC")
    fun getAttendanceForDate(date: String): Flow<List<AttendanceLog>>

    @Query("SELECT * FROM attendance WHERE memberId = :memberId AND date = :date LIMIT 1")
    suspend fun getOpenLogForMemberToday(memberId: Long, date: String): AttendanceLog?

    @Query("SELECT * FROM attendance WHERE memberId = :memberId ORDER BY checkInTime DESC")
    fun getAttendanceHistoryForMember(memberId: Long): Flow<List<AttendanceLog>>

    @Query("SELECT COUNT(*) FROM attendance WHERE date = :date")
    suspend fun getAttendanceCountForDate(date: String): Int

    @Insert
    suspend fun insertLog(log: AttendanceLog): Long

    @Update
    suspend fun updateLog(log: AttendanceLog)
}
