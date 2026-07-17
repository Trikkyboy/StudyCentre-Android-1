package com.studycentre.app.data.dao

import androidx.room.*
import com.studycentre.app.data.entities.Seat
import kotlinx.coroutines.flow.Flow

@Dao
interface SeatDao {
    @Query("SELECT * FROM seats ORDER BY seatNumber ASC")
    fun getAllSeats(): Flow<List<Seat>>

    @Query("SELECT * FROM seats WHERE isOccupied = 0 ORDER BY seatNumber ASC")
    fun getFreeSeats(): Flow<List<Seat>>

    @Query("SELECT * FROM seats WHERE id = :id")
    suspend fun getSeatById(id: Long): Seat?

    @Insert
    suspend fun insertSeat(seat: Seat): Long

    @Insert
    suspend fun insertAll(seats: List<Seat>)

    @Query("DELETE FROM seats")
    suspend fun clearAll()

    @Update
    suspend fun updateSeat(seat: Seat)

    @Delete
    suspend fun deleteSeat(seat: Seat)
}
