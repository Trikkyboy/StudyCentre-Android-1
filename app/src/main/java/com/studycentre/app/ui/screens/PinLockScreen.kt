package com.studycentre.app.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.studycentre.app.security.PinManager

@Composable
fun PinLockScreen(onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val isFirstTime = remember { !PinManager.isPinSet(context) }

    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf(if (isFirstTime) Stage.SET_PIN else Stage.ENTER_PIN) }
    var error by remember { mutableStateOf<String?>(null) }

    val biometricAvailable = remember {
        val activity = context as? FragmentActivity
        activity != null && BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun tryBiometric() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Nandini Digital Library")
            .setSubtitle("Use your fingerprint or face to continue")
            .setNegativeButtonText("Use PIN instead")
            .build()
        prompt.authenticate(info)
    }

    LaunchedEffect(Unit) {
        if (!isFirstTime && biometricAvailable) tryBiometric()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nandini Digital Library", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            when (stage) {
                Stage.SET_PIN -> "Set a 4-digit admin PIN"
                Stage.CONFIRM_PIN -> "Re-enter the PIN to confirm"
                Stage.ENTER_PIN -> "Enter your admin PIN"
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))

        val currentValue = if (stage == Stage.CONFIRM_PIN) confirmPin else pin
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            if (i < currentValue.length) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(32.dp))

        NumericKeypad(
            onDigit = { digit ->
                error = null
                when (stage) {
                    Stage.SET_PIN -> if (pin.length < 4) pin += digit
                    Stage.CONFIRM_PIN -> if (confirmPin.length < 4) confirmPin += digit
                    Stage.ENTER_PIN -> if (pin.length < 4) pin += digit
                }
            },
            onBackspace = {
                when (stage) {
                    Stage.SET_PIN -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                    Stage.CONFIRM_PIN -> if (confirmPin.isNotEmpty()) confirmPin = confirmPin.dropLast(1)
                    Stage.ENTER_PIN -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                }
            }
        )

        // Auto-advance / verify once 4 digits are entered
        LaunchedEffect(pin, confirmPin, stage) {
            when (stage) {
                Stage.SET_PIN -> if (pin.length == 4) stage = Stage.CONFIRM_PIN
                Stage.CONFIRM_PIN -> if (confirmPin.length == 4) {
                    if (confirmPin == pin) {
                        PinManager.setPin(context, pin)
                        onUnlocked()
                    } else {
                        error = "PINs didn't match. Try again."
                        pin = ""
                        confirmPin = ""
                        stage = Stage.SET_PIN
                    }
                }
                Stage.ENTER_PIN -> if (pin.length == 4) {
                    if (PinManager.verifyPin(context, pin)) {
                        onUnlocked()
                    } else {
                        error = "Incorrect PIN"
                        pin = ""
                    }
                }
            }
        }

        if (!isFirstTime && biometricAvailable) {
            Spacer(Modifier.height(24.dp))
            TextButton(onClick = { tryBiometric() }) {
                Icon(Icons.Filled.Fingerprint, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Use fingerprint / face instead")
            }
        }
    }
}

private enum class Stage { SET_PIN, CONFIRM_PIN, ENTER_PIN }

@Composable
private fun NumericKeypad(onDigit: (String) -> Unit, onBackspace: () -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "⌫")
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .then(
                                if (key.isNotEmpty()) Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                                else Modifier
                            )
                            .clickable(enabled = key.isNotEmpty()) {
                                if (key == "⌫") onBackspace() else if (key.isNotEmpty()) onDigit(key)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
