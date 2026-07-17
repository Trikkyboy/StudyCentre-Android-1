package com.studycentre.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Payment
import com.studycentre.app.util.FileUtils
import com.studycentre.app.viewmodel.StudyCentreViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DueFilter { ALL, OVERDUE, PARTIAL }

@Composable
fun FeesScreen(viewModel: StudyCentreViewModel) {
    val members by viewModel.members.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    var selectedMember by remember { mutableStateOf<Member?>(null) }
    var filter by remember { mutableStateOf(DueFilter.ALL) }
    val context = LocalContext.current

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val filteredMembers = remember(members, filter) {
        members.sortedBy { it.feeDueDate }.filter {
            when (filter) {
                DueFilter.ALL -> true
                DueFilter.OVERDUE -> it.feeDueDate < System.currentTimeMillis()
                DueFilter.PARTIAL -> it.pendingAmount > 0
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Members & Dues", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter == DueFilter.ALL, onClick = { filter = DueFilter.ALL }, label = { Text("All") })
            FilterChip(selected = filter == DueFilter.OVERDUE, onClick = { filter = DueFilter.OVERDUE }, label = { Text("Overdue") })
            FilterChip(selected = filter == DueFilter.PARTIAL, onClick = { filter = DueFilter.PARTIAL }, label = { Text("Partial") })
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(filteredMembers) { member ->
                val overdue = member.feeDueDate < System.currentTimeMillis()
                val status = when {
                    member.pendingAmount > 0 -> "Partial"
                    overdue -> "Overdue"
                    else -> "Paid"
                }
                ListItem(
                    headlineContent = { Text(member.name) },
                    supportingContent = {
                        Text("Due: ${dateFormat.format(Date(member.feeDueDate))} • $status" + if (member.pendingAmount > 0) " (₹${"%.0f".format(member.pendingAmount)} left)" else "")
                    },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                val message = "Hi ${member.name}, a gentle reminder that your library fee of ₹${"%.0f".format(member.monthlyFee + member.pendingAmount)} is due. Please pay at your earliest convenience. - Nandini Digital Library"
                                val phone = member.phone.filter { it.isDigit() }
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}"))
                                context.startActivity(intent)
                            }) {
                                Icon(Icons.Filled.Chat, contentDescription = "Send WhatsApp reminder")
                            }
                            TextButton(onClick = { selectedMember = member }) {
                                Text(if (overdue || member.pendingAmount > 0) "Collect" else "Collect Early")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Recent Payments", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.height(180.dp)) {
            items(payments.take(20)) { payment ->
                val memberName = members.find { it.id == payment.memberId }?.name ?: "Member #${payment.memberId}"
                ListItem(
                    headlineContent = { Text("$memberName - ₹${"%.0f".format(payment.amount)} (${payment.status})") },
                    supportingContent = { Text("${payment.mode} • ${dateFormat.format(Date(payment.paymentDate))}") },
                    trailingContent = {
                        if (payment.attachmentPath != null) {
                            Icon(Icons.Filled.AttachFile, contentDescription = "Has proof attached")
                        }
                    }
                )
            }
        }
    }

    selectedMember?.let { member ->
        RecordPaymentDialog(
            member = member,
            onDismiss = { selectedMember = null },
            onConfirm = { amount, mode, attachmentPath ->
                viewModel.recordPayment(member.id, amount, mode, attachmentPath, member.name)
                selectedMember = null
            }
        )
    }
}

@Composable
fun RecordPaymentDialog(member: Member, onDismiss: () -> Unit, onConfirm: (Double, String, String?) -> Unit) {
    val totalOwed = member.monthlyFee + member.pendingAmount
    var amount by remember { mutableStateOf(totalOwed.toString()) }
    var mode by remember { mutableStateOf("Cash") }
    var attachmentUri by remember { mutableStateOf<Uri?>(null) }
    val modes = listOf("Cash", "UPI", "Card", "Bank Transfer")
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        attachmentUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collect Fee - ${member.name}") },
        text = {
            Column {
                if (member.pendingAmount > 0) {
                    Text("Includes ₹${"%.0f".format(member.pendingAmount)} carried over from last time.", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹)") })
                Spacer(Modifier.height(12.dp))
                Text("Payment Mode")
                Row {
                    modes.forEach { m ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                            RadioButton(selected = mode == m, onClick = { mode = m })
                            Text(m, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { filePicker.launch("*/*") }) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (attachmentUri == null) "Attach payment proof (JPG/PNG/PDF)" else "Proof attached ✓")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amt = amount.toDoubleOrNull() ?: return@TextButton
                val path = attachmentUri?.let { FileUtils.copyToAppStorage(context, it, "payment_proofs") }
                onConfirm(amt, mode, path)
            }) { Text("Confirm Payment") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
