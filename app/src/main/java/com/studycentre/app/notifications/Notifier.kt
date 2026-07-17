package com.studycentre.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat

object Notifier {
    private const val CHANNEL_ID = "study_centre_channel"
    private const val CHANNEL_NAME = "Library Updates"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Due reminders, seat changes, and payment confirmations" }
            manager.createNotificationChannel(channel)
        }
    }

    fun notify(context: Context, id: Int, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return // permission not granted; caller should have requested it at runtime
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .build()
        androidx.core.app.NotificationManagerCompat.from(context).notify(id, notification)
    }

    fun notifyDueReminder(context: Context, memberName: String, amount: Double) {
        notify(context, memberName.hashCode(), "Fee due reminder", "$memberName has ₹${"%.0f".format(amount)} pending.")
    }

    fun notifySeatAssigned(context: Context, memberName: String, seatNumber: String) {
        notify(context, ("seat-$memberName").hashCode(), "Seat assigned", "$memberName was assigned seat $seatNumber.")
    }

    fun notifyPaymentReceived(context: Context, memberName: String, amount: Double) {
        notify(context, ("pay-$memberName-${System.currentTimeMillis()}").hashCode(), "Payment received", "Collected ₹${"%.0f".format(amount)} from $memberName.")
    }
}
