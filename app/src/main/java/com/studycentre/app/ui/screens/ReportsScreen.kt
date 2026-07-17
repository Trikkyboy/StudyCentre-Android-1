package com.studycentre.app.ui.screens

import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.studycentre.app.viewmodel.StudyCentreViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(viewModel: StudyCentreViewModel) {
    val members by viewModel.members.collectAsState()
    val seats by viewModel.seats.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val monthlyCollection by viewModel.monthlyCollection.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val occupied = seats.count { it.isOccupied }
    val occupancyPct = if (seats.isNotEmpty()) (occupied * 100 / seats.size) else 0
    val duesTotal = members.sumOf { it.pendingAmount }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Reports & Analytics", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        ReportRow("Monthly Income", "₹${"%.0f".format(monthlyCollection)}")
        ReportRow("Total Pending Dues", "₹${"%.0f".format(duesTotal)}")
        ReportRow("Seat Occupancy", "$occupancyPct% ($occupied / ${seats.size})")
        ReportRow("Total Members", "${members.size}")
        ReportRow("Total Payments Recorded", "${payments.size}")

        Spacer(Modifier.height(24.dp))
        Text("Export", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    val file = writeCsvReport(context, members, payments)
                    shareFile(context, file, "text/csv")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.TableChart, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Export Members & Payments (CSV, opens in Excel)")
        }
        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                val file = writePdfSummary(context, members.size, occupied, seats.size, monthlyCollection, duesTotal)
                shareFile(context, file, "application/pdf")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Export Summary Report (PDF)")
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold)
    }
}

private fun writeCsvReport(context: android.content.Context, members: List<com.studycentre.app.data.entities.Member>, payments: List<com.studycentre.app.data.entities.Payment>): File {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())
    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(dir, "NandiniLibrary_Report_${dateFormat.format(Date())}.csv")

    file.bufferedWriter().use { writer ->
        writer.write("MEMBERS\n")
        writer.write("Member ID,Name,Phone,Shift,Fee Plan,Monthly Fee,Due Date,Pending Amount,Active\n")
        members.forEach { m ->
            writer.write("${m.memberCode},${m.name},${m.phone},${m.shift},${m.feePlan},${m.monthlyFee},${Date(m.feeDueDate)},${m.pendingAmount},${m.isActive}\n")
        }
        writer.write("\nPAYMENTS\n")
        writer.write("Member ID,Amount,Mode,Status,Date\n")
        payments.forEach { p ->
            val memberCode = members.find { it.id == p.memberId }?.memberCode ?: "NDL-${p.memberId}"
            writer.write("$memberCode,${p.amount},${p.mode},${p.status},${Date(p.paymentDate)}\n")
        }
    }
    return file
}

private fun writePdfSummary(
    context: android.content.Context,
    totalMembers: Int,
    occupiedSeats: Int,
    totalSeats: Int,
    monthlyCollection: Double,
    duesTotal: Double
): File {
    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 at 72dpi
    val page = document.startPage(pageInfo)
    val canvas = page.canvas
    val titlePaint = Paint().apply { textSize = 20f; isFakeBoldText = true }
    val bodyPaint = Paint().apply { textSize = 14f }

    var y = 60f
    canvas.drawText("Nandini Digital Library - Summary Report", 40f, y, titlePaint)
    y += 20f
    canvas.drawText(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()), 40f, y, bodyPaint)
    y += 40f

    val lines = listOf(
        "Total Members: $totalMembers",
        "Seats Occupied: $occupiedSeats / $totalSeats",
        "Monthly Collection: Rs. ${"%.0f".format(monthlyCollection)}",
        "Total Pending Dues: Rs. ${"%.0f".format(duesTotal)}"
    )
    lines.forEach { line ->
        canvas.drawText(line, 40f, y, bodyPaint)
        y += 26f
    }

    document.finishPage(page)

    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(dir, "NandiniLibrary_Summary_${System.currentTimeMillis()}.pdf")
    document.writeTo(file.outputStream())
    document.close()
    return file
}

private fun shareFile(context: android.content.Context, file: File, mimeType: String) {
    val uri = FileProvider.getUriForFile(context, "com.studycentre.app.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share report"))
}
