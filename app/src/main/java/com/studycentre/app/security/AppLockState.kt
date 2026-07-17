package com.studycentre.app.security

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Tracks whether the app is currently locked. Registered as a process-wide (app-level,
 * not per-activity) lifecycle observer so the PIN screen reappears any time the app
 * returns from the background - covers "auto-lock after inactivity" for a single-activity app.
 */
object AppLockState : DefaultLifecycleObserver {
    var isLocked = mutableStateOf(true)
        private set

    override fun onStart(owner: LifecycleOwner) {
        // App came to foreground (including first launch) - require the PIN again.
        isLocked.value = true
    }

    fun unlock() {
        isLocked.value = false
    }
}
