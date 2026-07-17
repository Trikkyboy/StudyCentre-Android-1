package com.studycentre.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studycentre.app.security.PinManager
import com.studycentre.app.viewmodel.StudyCentreViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: StudyCentreViewModel,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showResetPinConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                statusMessage = "Backup saved."
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (json != null) {
                viewModel.restoreBackupJson(json) { success ->
                    statusMessage = if (success) "Restore complete. All data replaced from backup." else "Restore failed - file may be invalid."
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Dark Mode")
            Switch(checked = isDarkMode, onCheckedChange = onDarkModeChange)
        }

        Spacer(Modifier.height(24.dp))
        Text("Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            "This app stores everything on your device only. Use these to keep a manual copy " +
                "(e.g. save to Google Drive or a USB drive yourself) - there is no automatic cloud sync.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = { exportLauncher.launch("NandiniLibrary_Backup_${System.currentTimeMillis()}.json") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.CloudUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Export Backup")
        }
        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = { importLauncher.launch("application/json") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.CloudDownload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Restore from Backup")
        }

        Spacer(Modifier.height(24.dp))
        Text("Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { showResetPinConfirm = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reset Admin PIN")
        }

        statusMessage?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.primary)
        }
    }

    if (showResetPinConfirm) {
        AlertDialog(
            onDismissRequest = { showResetPinConfirm = false },
            title = { Text("Reset PIN?") },
            text = { Text("You'll be asked to set a new PIN the next time the app opens.") },
            confirmButton = {
                TextButton(onClick = {
                    PinManager.clearPin(context)
                    showResetPinConfirm = false
                    statusMessage = "PIN reset. You'll set a new one next launch."
                }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetPinConfirm = false }) { Text("Cancel") } }
        )
    }
}
