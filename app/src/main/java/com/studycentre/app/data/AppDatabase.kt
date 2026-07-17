package com.studycentre.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.studycentre.app.data.dao.AttendanceDao
import com.studycentre.app.data.dao.MemberDao
import com.studycentre.app.data.dao.PaymentDao
import com.studycentre.app.data.dao.SeatDao
import com.studycentre.app.data.entities.AttendanceLog
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Payment
import com.studycentre.app.data.entities.Seat

@Database(
    entities = [Member::class, Seat::class, Payment::class, AttendanceLog::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun seatDao(): SeatDao
    abstract fun paymentDao(): PaymentDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "study_centre_db"
                )
                    .fallbackToDestructiveMigration() // safe only pre-launch; replace with real migrations once real data exists
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
