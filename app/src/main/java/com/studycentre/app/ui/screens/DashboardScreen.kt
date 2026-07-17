package com.studycentre.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studycentre.app.viewmodel.StudyCentreViewModel

@Composable
fun DashboardScreen(
    viewModel: StudyCentreViewModel,
    onAddMember: () -> Unit,
    onCollectFee: () -> Unit,
    onMarkAttendance: () -> Unit,
    onReports: () -> Unit
) {
    val members by viewModel.members.collectAsState()
    val seats by viewModel.seats.collectAsState()
    val dues by viewModel.duesPending.collectAsState()
    val todayAttendance by viewModel.todayAttendance.collectAsState()
    val monthlyCollection by viewModel.monthlyCollection.collectAsState()

    val occupiedSeats = seats.count { it.isOccupied }
    val vacantSeats = seats.size - occupiedSeats

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Nandini Digital Library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Dashboard", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(
                listOf(
                    "Total Members" to members.size.toString(),
                    "Seats Occupied" to "$occupiedSeats / ${seats.size}",
                    "Vacant Seats" to vacantSeats.toString(),
                    "Checked In Today" to todayAttendance.count { it.checkOutTime == null }.toString(),
                    "Dues Pending" to dues.size.toString(),
                    "Collected This Month" to "₹${"%.0f".format(monthlyCollection)}"
                )
            ) { (label, value) ->
                StatCard(label = label, value = value)
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction(Icons.Filled.PersonAdd, "Add Member", Modifier.weight(1f), onAddMember)
            QuickAction(Icons.Filled.Receipt, "Collect Fee", Modifier.weight(1f), onCollectFee)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAction(Icons.Filled.HowToReg, "Attendance", Modifier.weight(1f), onMarkAttendance)
            QuickAction(Icons.Filled.EventSeat, "Reports", Modifier.weight(1f), onReports)
        }

        if (dues.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("Pending Dues", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            dues.take(5).forEach { member ->
                ListItem(
                    headlineContent = { Text(member.name) },
                    supportingContent = { Text("Phone: ${member.phone}") },
                    trailingContent = { Text("Overdue", color = MaterialTheme.colorScheme.error) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().height(100.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun QuickAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
