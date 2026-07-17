package com.studycentre.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studycentre.app.viewmodel.StudyCentreViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceScreen(viewModel: StudyCentreViewModel) {
    val members by viewModel.members.collectAsState()
    val todayAttendance by viewModel.todayAttendance.collectAsState()
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Attendance - Today", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "${todayAttendance.count { it.checkOutTime == null }} currently checked in",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(members) { member ->
                val log = todayAttendance.find { it.memberId == member.id && it.checkOutTime == null }
                val isCheckedIn = log != null

                ListItem(
                    headlineContent = { Text(member.name) },
                    supportingContent = {
                        Text(
                            if (isCheckedIn) "Checked in at ${timeFormat.format(Date(log!!.checkInTime))}"
                            else "Not checked in"
                        )
                    },
                    trailingContent = {
                        Button(onClick = { viewModel.toggleAttendance(member.id) }) {
                            Text(if (isCheckedIn) "Check Out" else "Check In")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
