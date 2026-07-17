package com.studycentre.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Seat
import com.studycentre.app.viewmodel.StudyCentreViewModel
import java.util.Calendar

private val SHIFT_OPTIONS = listOf("Morning", "Afternoon", "Evening", "Night", "Full Day")
private val FEE_PLAN_OPTIONS = listOf("Monthly", "Quarterly", "Yearly")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMemberScreen(
    viewModel: StudyCentreViewModel,
    existing: Member? = null,
    seats: List<Seat>,
    onSaved: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var idProof by remember { mutableStateOf(existing?.idProofNumber ?: "") }
    var monthlyFee by remember { mutableStateOf(existing?.monthlyFee?.toString() ?: "") }
    var shift by remember { mutableStateOf(existing?.shift ?: SHIFT_OPTIONS.last()) }
    var feePlan by remember { mutableStateOf(existing?.feePlan ?: FEE_PLAN_OPTIONS.first()) }
    var shiftMenuExpanded by remember { mutableStateOf(false) }
    var feePlanMenuExpanded by remember { mutableStateOf(false) }
    var seatMenuExpanded by remember { mutableStateOf(false) }
    var selectedSeatId by remember { mutableStateOf(existing?.seatId) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    // Seats this member can pick from: free seats, plus their own current seat if editing.
    val availableSeats = remember(seats, existing) {
        seats.filter { !it.isOccupied || it.id == existing?.seatId }
    }
    val selectedSeat = availableSeats.find { it.id == selectedSeatId }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(if (existing == null) "Add New Member" else "Edit Member", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        existing?.let {
            Spacer(Modifier.height(4.dp))
            Text("Member ID: ${it.memberCode}", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address (optional)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = idProof, onValueChange = { idProof = it }, label = { Text("ID Proof Number (optional)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = shiftMenuExpanded, onExpandedChange = { shiftMenuExpanded = it }) {
            OutlinedTextField(
                value = shift, onValueChange = {}, readOnly = true, label = { Text("Shift") },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = shiftMenuExpanded, onDismissRequest = { shiftMenuExpanded = false }) {
                SHIFT_OPTIONS.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { shift = option; shiftMenuExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = seatMenuExpanded, onExpandedChange = { seatMenuExpanded = it }) {
            OutlinedTextField(
                value = selectedSeat?.let { "Seat ${it.seatNumber}" } ?: "No seat assigned",
                onValueChange = {}, readOnly = true, label = { Text("Seat") },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = seatMenuExpanded, onDismissRequest = { seatMenuExpanded = false }) {
                DropdownMenuItem(text = { Text("No seat assigned") }, onClick = { selectedSeatId = null; seatMenuExpanded = false })
                availableSeats.forEach { seat ->
                    DropdownMenuItem(
                        text = { Text("Seat ${seat.seatNumber}${if (seat.hasLocker) " (locker)" else ""}") },
                        onClick = { selectedSeatId = seat.id; seatMenuExpanded = false }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded = feePlanMenuExpanded, onExpandedChange = { feePlanMenuExpanded = it }) {
            OutlinedTextField(
                value = feePlan, onValueChange = {}, readOnly = true, label = { Text("Fee Plan") },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(expanded = feePlanMenuExpanded, onDismissRequest = { feePlanMenuExpanded = false }) {
                FEE_PLAN_OPTIONS.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { feePlan = option; feePlanMenuExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = monthlyFee, onValueChange = { monthlyFee = it },
            label = { Text("Fee Amount (₹) per plan period") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val fee = monthlyFee.toDoubleOrNull() ?: 0.0
                val dueDate = existing?.feeDueDate ?: run {
                    val cal = Calendar.getInstance()
                    cal.add(Calendar.MONTH, 1)
                    cal.timeInMillis
                }
                if (existing == null) {
                    viewModel.addMember(
                        Member(
                            name = name.trim(), phone = phone.trim(), address = address.trim(),
                            idProofNumber = idProof.trim(), monthlyFee = fee, feeDueDate = dueDate,
                            shift = shift, feePlan = feePlan, notes = notes.trim()
                        )
                    ) { newId ->
                        selectedSeatId?.let { seatId ->
                            val seatNumber = availableSeats.find { it.id == seatId }?.seatNumber ?: ""
                            viewModel.allocateSeat(newId, seatId, name.trim(), seatNumber)
                        }
                        onSaved()
                    }
                } else {
                    viewModel.updateMember(
                        existing.copy(
                            name = name.trim(), phone = phone.trim(), address = address.trim(),
                            idProofNumber = idProof.trim(), monthlyFee = fee, shift = shift,
                            feePlan = feePlan, notes = notes.trim()
                        )
                    )
                    if (selectedSeatId != existing.seatId) {
                        if (selectedSeatId == null) {
                            viewModel.vacateSeat(existing.id)
                        } else {
                            val seatNumber = availableSeats.find { it.id == selectedSeatId }?.seatNumber ?: ""
                            viewModel.allocateSeat(existing.id, selectedSeatId!!, name.trim(), seatNumber)
                        }
                    }
                    onSaved()
                }
            },
            enabled = name.isNotBlank() && phone.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (existing == null) "Add Member" else "Save Changes")
        }
    }
}
