package com.studycentre.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studycentre.app.data.AppDatabase
import com.studycentre.app.data.entities.AttendanceLog
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Payment
import com.studycentre.app.data.entities.Seat
import com.studycentre.app.notifications.Notifier
import com.studycentre.app.repository.SeatAllocationResult
import com.studycentre.app.repository.StudyCentreRepository
import com.studycentre.app.util.BackupManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MemberFilters(
    val activeOnly: Boolean = false,
    val duesOnly: Boolean = false
)

class StudyCentreViewModel(
    private val repo: StudyCentreRepository,
    private val db: AppDatabase,
    private val appContext: Context
) : ViewModel() {

    val members: StateFlow<List<Member>> = repo.getActiveMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMembersIncludingInactive: StateFlow<List<Member>> = repo.getAllMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val seats: StateFlow<List<Seat>> = repo.getAllSeats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duesPending: StateFlow<List<Member>> = repo.getMembersWithDuesBefore()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayAttendance: StateFlow<List<AttendanceLog>> = repo.getTodayAttendance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<Payment>> = repo.getAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _monthlyCollection = MutableStateFlow(0.0)
    val monthlyCollection: StateFlow<Double> = _monthlyCollection

    private val _seatActionMessage = MutableStateFlow<String?>(null)
    val seatActionMessage: StateFlow<String?> = _seatActionMessage

    init {
        refreshMonthlyCollection()
    }

    fun refreshMonthlyCollection() {
        viewModelScope.launch { _monthlyCollection.value = repo.getTotalCollectedThisMonth() }
    }

    // ---- Members ----
    fun addMember(member: Member, onDone: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = repo.addMember(member)
        onDone(id)
    }

    fun updateMember(member: Member) = viewModelScope.launch { repo.updateMember(member) }
    fun deleteMember(member: Member) = viewModelScope.launch { repo.deleteMember(member) }

    /** Simple client-side filter+search over the currently loaded members list. */
    fun filterMembers(all: List<Member>, seatsList: List<Seat>, query: String, filters: MemberFilters): List<Member> {
        var result = all
        if (filters.activeOnly) result = result.filter { it.isActive }
        if (filters.duesOnly) result = result.filter { it.feeDueDate < System.currentTimeMillis() || it.pendingAmount > 0 }
        if (query.isNotBlank()) {
            val q = query.trim()
            result = result.filter { m ->
                val seatNumber = seatsList.find { it.id == m.seatId }?.seatNumber
                m.name.contains(q, ignoreCase = true) ||
                    m.phone.contains(q) ||
                    m.memberCode.contains(q, ignoreCase = true) ||
                    (seatNumber != null && seatNumber.contains(q, ignoreCase = true))
            }
        }
        return result
    }

    // ---- Seats ----
    fun addSeat(seat: Seat) = viewModelScope.launch {
        val added = repo.addSeat(seat)
        _seatActionMessage.value = if (added) null else "Seat number '${seat.seatNumber}' already exists."
    }

    fun deleteSeat(seat: Seat) = viewModelScope.launch { repo.deleteSeat(seat) }

    fun allocateSeat(memberId: Long, seatId: Long, memberName: String, seatNumber: String) = viewModelScope.launch {
        when (repo.allocateSeat(memberId, seatId)) {
            SeatAllocationResult.Success -> {
                _seatActionMessage.value = null
                Notifier.ensureChannel(appContext)
                Notifier.notifySeatAssigned(appContext, memberName, seatNumber)
            }
            SeatAllocationResult.SeatAlreadyOccupied -> _seatActionMessage.value = "That seat is already occupied."
            SeatAllocationResult.NotFound -> _seatActionMessage.value = "Member or seat not found."
        }
    }

    fun clearSeatActionMessage() { _seatActionMessage.value = null }

    fun vacateSeat(memberId: Long) = viewModelScope.launch { repo.vacateSeat(memberId) }

    // ---- Payments ----
    fun recordPayment(memberId: Long, amount: Double, mode: String, attachmentPath: String?, memberName: String) =
        viewModelScope.launch {
            repo.recordPayment(memberId, amount, mode, attachmentPath)
            refreshMonthlyCollection()
            Notifier.ensureChannel(appContext)
            Notifier.notifyPaymentReceived(appContext, memberName, amount)
        }

    fun paymentsForMember(memberId: Long) = repo.getPaymentsForMember(memberId)
    fun attendanceHistoryForMember(memberId: Long) = repo.getAttendanceHistoryForMember(memberId)

    // ---- Attendance ----
    fun toggleAttendance(memberId: Long) = viewModelScope.launch { repo.toggleAttendance(memberId) }

    // ---- Backup / restore ----
    suspend fun exportBackupJson(): String {
        val m = repo.getAllMembersSnapshot()
        val s = repo.getAllSeatsSnapshot()
        val p = repo.getAllPaymentsSnapshot()
        return BackupManager.exportToJson(m, s, p)
    }

    fun restoreBackupJson(json: String, onDone: (Boolean) -> Unit) = viewModelScope.launch {
        try {
            BackupManager.restoreFromJson(json, db)
            refreshMonthlyCollection()
            onDone(true)
        } catch (e: Exception) {
            onDone(false)
        }
    }

    class Factory(
        private val repo: StudyCentreRepository,
        private val db: AppDatabase,
        private val appContext: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudyCentreViewModel(repo, db, appContext) as T
        }
    }
}
