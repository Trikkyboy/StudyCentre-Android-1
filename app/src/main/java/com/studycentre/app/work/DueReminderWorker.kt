package com.studycentre.app.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studycentre.app.data.AppDatabase
import com.studycentre.app.notifications.Notifier
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Runs once a day. Notifies for members who are already overdue or due within the next
 * 2 days, and for anyone carrying a partial/pending balance.
 */
class DueReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 2)
        val lookaheadCutoff = cal.timeInMillis

        val dueSoonOrOverdue = db.memberDao().getMembersWithDuesBefore(lookaheadCutoff).first()

        Notifier.ensureChannel(applicationContext)
        dueSoonOrOverdue.forEach { member ->
            val amount = member.monthlyFee + member.pendingAmount
            Notifier.notifyDueReminder(applicationContext, member.name, amount)
        }
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "due_reminder_daily"
    }
}
