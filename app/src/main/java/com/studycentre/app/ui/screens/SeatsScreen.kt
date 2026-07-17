package com.studycentre.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Seat
import com.studycentre.app.viewmodel.StudyCentreViewModel

@Composable
fun SeatsScreen(viewModel: StudyCentreViewModel) {
    val seats by viewModel.seats.collectAsState()
    val members by viewModel.allMembersIncludingInactive.collectAsState()
    val actionMessage by viewModel.seatActionMessage.collectAsState()

    var showAddSeatDialog by remember { mutableStateOf(false) }
    var selectedSeat by remember { mutableStateOf<Seat?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSeatActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSeatDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add seat")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row {
                Text(
                    "Seat Management",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${seats.count { it.isOccupied }} occupied · ${seats.count { !it.isOccupied }} vacant · ${seats.size} total",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Row {
                LegendDot(color = MaterialTheme.colorScheme.errorContainer, label = "Occupied")
                Spacer(Modifier.width(16.dp))
                LegendDot(color = MaterialTheme.colorScheme.primaryContainer, label = "Free")
            }
            Spacer(Modifier.height(16.dp))

            LazyVerticalGrid(columns = GridCells.Fixed(3), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(seats) { seat ->
                    val occupant = members.find { it.id == seat.occupiedByMemberId }
                    SeatTile(seat, occupant?.name) { selectedSeat = seat }
                }
            }
        }
    }

    selectedSeat?.let { seat ->
        SeatDetailDialog(
            seat = seat,
            members = members,
            onDismiss = { selectedSeat = null },
            onAllocate = { memberId, memberName -> viewModel.allocateSeat(memberId, seat.id, memberName, seat.seatNumber); selectedSeat = null },
            onVacate = { memberId -> viewModel.vacateSeat(memberId); selectedSeat = null },
            onDelete = { viewModel.deleteSeat(seat); selectedSeat = null }
        )
    }

    if (showAddSeatDialog) {
        AddSeatDialog(
            onDismiss = { showAddSeatDialog = false },
            onConfirm = { number, hasLocker ->
                viewModel.addSeat(Seat(seatNumber = number, hasLocker = hasLocker))
                showAddSeatDialog = false
            }
        )
    }
}

@Composable
fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun SeatTile(seat: Seat, occupantName: String?, onClick: () -> Unit) {
    val bg = if (seat.isOccupied) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(seat.seatNumber, fontWeight = FontWeight.Bold)
            if (occupantName != null) {
                Text(
                    occupantName,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SeatDetailDialog(
    seat: Seat,
    members: List<Member>,
    onDismiss: () -> Unit,
    onAllocate: (Long, String) -> Unit,
    onVacate: (Long) -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seat ${seat.seatNumber}") },
        text = {
            Column {
                if (seat.isOccupied) {
                    val occupant = members.find { it.id == seat.occupiedByMemberId }
                    Text("Occupied by: ${occupant?.name ?: "Unknown"}")
                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = { seat.occupiedByMemberId?.let(onVacate) }) {
                        Text("Vacate Seat")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Transfer to another member:", style = MaterialTheme.typography.bodySmall)
                    val others = members.filter { it.seatId == null }
                    if (others.isEmpty()) {
                        Text("No unassigned members available.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        others.forEach { member ->
                            TextButton(onClick = { onAllocate(member.id, member.name) }) { Text(member.name) }
                        }
                    }
                } else {
                    Text("This seat is free. Assign a member:")
                    Spacer(Modifier.height(8.dp))
                    val unassigned = members.filter { it.seatId == null }
                    if (unassigned.isEmpty()) {
                        Text("No unassigned members available.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        unassigned.forEach { member ->
                            TextButton(onClick = { onAllocate(member.id, member.name) }) {
                                Text(member.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDelete) { Text("Delete Seat") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun AddSeatDialog(onDismiss: () -> Unit, onConfirm: (String, Boolean) -> Unit) {
    var number by remember { mutableStateOf("") }
    var hasLocker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Seat") },
        text = {
            Column {
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Seat Number") })
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hasLocker, onCheckedChange = { hasLocker = it })
                    Text("Has locker")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (number.isNotBlank()) onConfirm(number.trim(), hasLocker) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
