package com.studycentre.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studycentre.app.data.entities.Member
import com.studycentre.app.data.entities.Seat
import com.studycentre.app.viewmodel.MemberFilters
import com.studycentre.app.viewmodel.StudyCentreViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MembersScreen(
    viewModel: StudyCentreViewModel,
    onAddMember: () -> Unit,
    onMemberClick: (Member) -> Unit
) {
    val activeMembers by viewModel.members.collectAsState()
    val allMembers by viewModel.allMembersIncludingInactive.collectAsState()
    val seats by viewModel.seats.collectAsState()
    var query by remember { mutableStateOf("") }
    var activeOnly by remember { mutableStateOf(true) }
    var duesOnly by remember { mutableStateOf(false) }

    val baseList = if (activeOnly) activeMembers else allMembers
    val filtered = viewModel.filterMembers(baseList, seats, query, MemberFilters(activeOnly = false, duesOnly = duesOnly))

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMember) {
                Icon(Icons.Filled.Add, contentDescription = "Add member")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search name, phone, seat, or member ID") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = activeOnly, onClick = { activeOnly = !activeOnly }, label = { Text(if (activeOnly) "Active only" else "All members") })
                FilterChip(selected = duesOnly, onClick = { duesOnly = !duesOnly }, label = { Text("Dues pending") })
            }
            Spacer(Modifier.height(12.dp))

            LazyColumn {
                items(filtered) { member ->
                    MemberRow(member, seats, onClick = { onMemberClick(member) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun MemberRow(member: Member, seats: List<Seat>, onClick: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val isOverdue = member.feeDueDate < System.currentTimeMillis()
    val seatNumber = seats.find { it.id == member.seatId }?.seatNumber

    ListItem(
        headlineContent = { Text(member.name) },
        supportingContent = {
            Text("${member.memberCode} • ${member.phone} • ${member.shift}" + (seatNumber?.let { " • Seat $it" } ?: " • No seat"))
        },
        trailingContent = {
            Text(
                text = "Due: ${dateFormat.format(Date(member.feeDueDate))}",
                color = if (isOverdue || member.pendingAmount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        modifier = Modifier.clickable(onClick = onClick)
    )
}
