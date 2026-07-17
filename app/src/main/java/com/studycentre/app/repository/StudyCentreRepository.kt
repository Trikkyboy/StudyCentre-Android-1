package com.studycentre.app.repository

import com.studycentre.app.data.AppDatabase
import com.studycentre.app.data.entities.AttendanceLog
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Payment
import com.studycentre.app.data.entities.PaymentStatus
import com.studycentre.app.data.entities.Seat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Result of trying to allocate a seat, so the UI can show a clear message. */
sealed class SeatAllocationResult {
    object Success : SeatAllocationResult()
    object SeatAlreadyOccupied : SeatAllocationResult()
    object NotFound : SeatAllocationResult()
}

class StudyCentreRepository(private val db: AppDatabase) {

    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // ---- Members ----
    fun getAllMembers(): Flow<List<Member>> = db.memberDao().getAllMembers()
    fun getActiveMembers(): Flow<List<Member>> = db.memberDao().getActiveMembers()
    fun searchMembers(query: String): Flow<List<Member>> = db.memberDao().searchMembers(query)
    fun getMembersWithDuesBefore(now: Long = System.currentTimeMillis()): Flow<List<Member>> =
        db.memberDao().getMembersWithDuesBefore(now)

    suspend fun getMemberById(id: Long) = db.memberDao().getMemberById(id)

    suspend fun addMember(member: Member): Long = db.memberDao().insertMember(member)
    suspend fun updateMember(member: Member) = db.memberDao().updateMember(member)
    suspend fun deleteMember(member: Member) = db.memberDao().deleteMember(member)

    // ---- Seats ----
    fun getAllSeats(): Flow<List<Seat>> = db.seatDao().getAllSeats()
    fun getFreeSeats(): Flow<List<Seat>> = db.seatDao().getFreeSeats()

    /** Returns false (without inserting) if the seat number is already taken. */
    suspend fun addSeat(seat: Seat): Boolean {
        val duplicate = db.seatDao().getAllSeats().first().any { it.seatNumber.equals(seat.seatNumber, ignoreCase = true) }
        if (duplicate) return false
        db.seatDao().insertSeat(seat)
        return true
    }

    suspend fun updateSeat(seat: Seat) = db.seatDao().updateSeat(seat)
    suspend fun deleteSeat(seat: Seat) = db.seatDao().deleteSeat(seat)

    /** Allocates/transfers a seat to a member, vacating any previous seat the member held.
     *  Refuses if the target seat is already occupied by someone else. */
    suspend fun allocateSeat(memberId: Long, newSeatId: Long): SeatAllocationResult {
        val member = db.memberDao().getMemberById(memberId) ?: return SeatAllocationResult.NotFound
        val newSeat = db.seatDao().getSeatById(newSeatId) ?: return SeatAllocationResult.NotFound

        if (newSeat.isOccupied && newSeat.occupiedByMemberId != memberId) {
            return SeatAllocationResult.SeatAlreadyOccupied
        }

        member.seatId?.let { oldSeatId ->
            if (oldSeatId != newSeatId) {
                db.seatDao().getSeatById(oldSeatId)?.let { oldSeat ->
                    db.seatDao().updateSeat(oldSeat.copy(isOccupied = false, occupiedByMemberId = null))
                }
            }
        }
        db.seatDao().updateSeat(newSeat.copy(isOccupied = true, occupiedByMemberId = memberId))
        db.memberDao().updateMember(member.copy(seatId = newSeatId))
        return SeatAllocationResult.Success
    }

    suspend fun vacateSeat(memberId: Long) {
        val member = db.memberDao().getMemberById(memberId) ?: return
        member.seatId?.let { seatId ->
            db.seatDao().getSeatById(seatId)?.let { seat ->
                db.seatDao().updateSeat(seat.copy(isOccupied = false, occupiedByMemberId = null))
            }
        }
        db.memberDao().updateMember(member.copy(seatId = null))
    }

    // ---- Payments ----
    fun getAllPayments(): Flow<List<Payment>> = db.paymentDao().getAllPayments()
    fun getPaymentsForMember(memberId: Long): Flow<List<Payment>> = db.paymentDao().getPaymentsForMember(memberId)

    /**
     * Records a payment against a member's current dues (which may include a carried-over
     * partial balance). Automatically marks the payment Paid or Partial, updates the member's
     * pending balance, and only pushes the next due date forward once fully paid.
     */
    suspend fun recordPayment(memberId: Long, amount: Double, mode: String, attachmentPath: String?, note: String = ""): Payment {
        val member = db.memberDao().getMemberById(memberId)!!
        val totalOwed = member.monthlyFee + member.pendingAmount
        val isFullyPaid = amount >= totalOwed
        val status = if (isFullyPaid) PaymentStatus.PAID else PaymentStatus.PARTIAL

        val periodStart = System.currentTimeMillis()
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = maxOf(member.feeDueDate, periodStart)
        cal.add(java.util.Calendar.MONTH, 1)
        val periodEnd = cal.timeInMillis

        val payment = Payment(
            memberId = memberId,
            amount = amount,
            mode = mode,
            status = status,
            attachmentPath = attachmentPath,
            periodStart = periodStart,
            periodEnd = if (isFullyPaid) periodEnd else member.feeDueDate,
            note = note
        )
        db.paymentDao().insertPayment(payment)

        db.memberDao().updateMember(
            member.copy(
                feeDueDate = if (isFullyPaid) periodEnd else member.feeDueDate,
                pendingAmount = if (isFullyPaid) 0.0 else totalOwed - amount
            )
        )
        return payment
    }

    suspend fun getTotalCollectedThisMonth(): Double {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        val start = cal.timeInMillis
        val end = System.currentTimeMillis()
        return db.paymentDao().getTotalCollectedBetween(start, end)
    }

    // ---- Attendance ----
    fun getTodayAttendance(): Flow<List<AttendanceLog>> =
        db.attendanceDao().getAttendanceForDate(dayFormat.format(Date()))

    fun getAttendanceHistoryForMember(memberId: Long): Flow<List<AttendanceLog>> =
        db.attendanceDao().getAttendanceHistoryForMember(memberId)

    suspend fun getTodayAttendanceCount(): Int =
        db.attendanceDao().getAttendanceCountForDate(dayFormat.format(Date()))

    /** Toggles check-in/check-out for a member for today. */
    suspend fun toggleAttendance(memberId: Long) {
        val today = dayFormat.format(Date())
        val existing = db.attendanceDao().getOpenLogForMemberToday(memberId, today)
        if (existing == null) {
            db.attendanceDao().insertLog(AttendanceLog(memberId = memberId, date = today))
        } else if (existing.checkOutTime == null) {
            db.attendanceDao().updateLog(existing.copy(checkOutTime = System.currentTimeMillis()))
        } else {
            // already checked out today; start a fresh session
            db.attendanceDao().insertLog(AttendanceLog(memberId = memberId, date = today))
        }
    }

    // ---- Snapshots for backup/reports (one-shot reads, not live Flows) ----
    suspend fun getAllMembersSnapshot(): List<Member> = db.memberDao().getAllMembers().first()
    suspend fun getAllSeatsSnapshot(): List<Seat> = db.seatDao().getAllSeats().first()
    suspend fun getAllPaymentsSnapshot(): List<Payment> = db.paymentDao().getAllPayments().first()
}
