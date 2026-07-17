package com.studycentre.app.util

import com.studycentre.app.data.AppDatabase
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Payment
import com.studycentre.app.data.entities.Seat
import com.studycentre.app.repository.StudyCentreRepository
import org.json.JSONArray
import org.json.JSONObject

/**
 * Manual backup & restore using plain JSON (no cloud account needed).
 * The exported file can be saved anywhere the user chooses (Downloads, SD card, USB,
 * or manually uploaded to their own cloud storage) via the system file picker.
 */
object BackupManager {

    fun exportToJson(members: List<Member>, seats: List<Seat>, payments: List<Payment>): String {
        val root = JSONObject()
        root.put("exportedAt", System.currentTimeMillis())
        root.put("version", 2)

        val membersArray = JSONArray()
        members.forEach { m ->
            membersArray.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("phone", m.phone)
                    put("address", m.address)
                    put("idProofNumber", m.idProofNumber)
                    put("photoPath", m.photoPath ?: JSONObject.NULL)
                    put("joinDate", m.joinDate)
                    put("shift", m.shift)
                    put("seatId", m.seatId ?: JSONObject.NULL)
                    put("feePlan", m.feePlan)
                    put("monthlyFee", m.monthlyFee)
                    put("feeDueDate", m.feeDueDate)
                    put("pendingAmount", m.pendingAmount)
                    put("isActive", m.isActive)
                    put("notes", m.notes)
                }
            )
        }
        root.put("members", membersArray)

        val seatsArray = JSONArray()
        seats.forEach { s ->
            seatsArray.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("seatNumber", s.seatNumber)
                    put("hasLocker", s.hasLocker)
                    put("isOccupied", s.isOccupied)
                    put("occupiedByMemberId", s.occupiedByMemberId ?: JSONObject.NULL)
                    put("shift", s.shift)
                }
            )
        }
        root.put("seats", seatsArray)

        val paymentsArray = JSONArray()
        payments.forEach { p ->
            paymentsArray.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("memberId", p.memberId)
                    put("amount", p.amount)
                    put("paymentDate", p.paymentDate)
                    put("mode", p.mode)
                    put("status", p.status)
                    put("attachmentPath", p.attachmentPath ?: JSONObject.NULL)
                    put("periodStart", p.periodStart)
                    put("periodEnd", p.periodEnd)
                    put("note", p.note)
                }
            )
        }
        root.put("payments", paymentsArray)

        return root.toString(2)
    }

    /** Wipes existing data and restores from a previously exported JSON string. */
    suspend fun restoreFromJson(json: String, db: AppDatabase) {
        val root = JSONObject(json)

        val members = mutableListOf<Member>()
        val membersArray = root.optJSONArray("members") ?: JSONArray()
        for (i in 0 until membersArray.length()) {
            val o = membersArray.getJSONObject(i)
            members.add(
                Member(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    phone = o.getString("phone"),
                    address = o.optString("address", ""),
                    idProofNumber = o.optString("idProofNumber", ""),
                    photoPath = if (o.isNull("photoPath")) null else o.getString("photoPath"),
                    joinDate = o.getLong("joinDate"),
                    shift = o.getString("shift"),
                    seatId = if (o.isNull("seatId")) null else o.getLong("seatId"),
                    feePlan = o.optString("feePlan", "Monthly"),
                    monthlyFee = o.getDouble("monthlyFee"),
                    feeDueDate = o.getLong("feeDueDate"),
                    pendingAmount = o.optDouble("pendingAmount", 0.0),
                    isActive = o.getBoolean("isActive"),
                    notes = o.optString("notes", "")
                )
            )
        }

        val seats = mutableListOf<Seat>()
        val seatsArray = root.optJSONArray("seats") ?: JSONArray()
        for (i in 0 until seatsArray.length()) {
            val o = seatsArray.getJSONObject(i)
            seats.add(
                Seat(
                    id = o.getLong("id"),
                    seatNumber = o.getString("seatNumber"),
                    hasLocker = o.getBoolean("hasLocker"),
                    isOccupied = o.getBoolean("isOccupied"),
                    occupiedByMemberId = if (o.isNull("occupiedByMemberId")) null else o.getLong("occupiedByMemberId"),
                    shift = o.getString("shift")
                )
            )
        }

        val payments = mutableListOf<Payment>()
        val paymentsArray = root.optJSONArray("payments") ?: JSONArray()
        for (i in 0 until paymentsArray.length()) {
            val o = paymentsArray.getJSONObject(i)
            payments.add(
                Payment(
                    id = o.getLong("id"),
                    memberId = o.getLong("memberId"),
                    amount = o.getDouble("amount"),
                    paymentDate = o.getLong("paymentDate"),
                    mode = o.getString("mode"),
                    status = o.optString("status", "Paid"),
                    attachmentPath = if (o.isNull("attachmentPath")) null else o.getString("attachmentPath"),
                    periodStart = o.getLong("periodStart"),
                    periodEnd = o.getLong("periodEnd"),
                    note = o.optString("note", "")
                )
            )
        }

        // Wipe then restore, in FK-safe order
        db.paymentDao().clearAll()
        db.seatDao().clearAll()
        db.memberDao().clearAll()

        db.memberDao().insertAll(members)
        db.seatDao().insertAll(seats)
        db.paymentDao().insertAll(payments)
    }
}
