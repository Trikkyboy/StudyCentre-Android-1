package com.studycentre.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.studycentre.app.data.AppDatabase
import com.studycentre.app.notifications.Notifier
import com.studycentre.app.repository.StudyCentreRepository
import com.studycentre.app.security.AppLockState
import com.studycentre.app.ui.navigation.ROUTE_ADD_MEMBER
import com.studycentre.app.ui.navigation.ROUTE_EDIT_MEMBER
import com.studycentre.app.ui.navigation.ROUTE_REPORTS
import com.studycentre.app.ui.navigation.ROUTE_SETTINGS
import com.studycentre.app.ui.navigation.Screen
import com.studycentre.app.ui.navigation.editMemberRoute
import com.studycentre.app.ui.screens.*
import com.studycentre.app.ui.theme.StudyCentreTheme
import com.studycentre.app.viewmodel.StudyCentreViewModel
import com.studycentre.app.work.DueReminderWorker
import java.util.concurrent.TimeUnit
import androidx.compose.material3.ExperimentalMaterial3Api

class MainActivity : FragmentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Auto-lock: relock whenever the app returns to the foreground.
        ProcessLifecycleOwner.get().lifecycle.addObserver(AppLockState)

        val db = AppDatabase.getInstance(applicationContext)
        val repo = StudyCentreRepository(db)

        Notifier.ensureChannel(applicationContext)
        requestNotificationPermissionIfNeeded()
        scheduleDueReminders()

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            StudyCentreTheme(darkTheme = isDarkMode) {
                val viewModel: StudyCentreViewModel = viewModel(
                    factory = StudyCentreViewModel.Factory(repo, db, applicationContext)
                )

                var showSplash by remember { mutableStateOf(true) }
                val isLocked by AppLockState.isLocked

                when {
                    showSplash -> SplashScreen(onFinished = { showSplash = false })
                    isLocked -> PinLockScreen(onUnlocked = { AppLockState.unlock() })
                    else -> StudyCentreApp(viewModel, isDarkMode) { isDarkMode = it }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun scheduleDueReminders() {
        val request = PeriodicWorkRequestBuilder<DueReminderWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            DueReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyCentreApp(viewModel: StudyCentreViewModel, isDarkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    val navController = rememberNavController()
    val seats by viewModel.seats.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nandini Digital Library") },
                actions = {
                    IconButton(onClick = { navController.navigate(ROUTE_SETTINGS) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Screen.bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel,
                    onAddMember = { navController.navigate(ROUTE_ADD_MEMBER) },
                    onCollectFee = {
                        navController.navigate(Screen.Fees.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        }
                    },
                    onMarkAttendance = {
                        navController.navigate(Screen.Attendance.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        }
                    },
                    onReports = { navController.navigate(ROUTE_REPORTS) }
                )
            }

            composable(Screen.Members.route) {
                MembersScreen(
                    viewModel = viewModel,
                    onAddMember = { navController.navigate(ROUTE_ADD_MEMBER) },
                    onMemberClick = { member -> navController.navigate(editMemberRoute(member.id)) }
                )
            }

            composable(ROUTE_ADD_MEMBER) {
                AddEditMemberScreen(viewModel = viewModel, existing = null, seats = seats, onSaved = { navController.popBackStack() })
            }

            composable(
                route = ROUTE_EDIT_MEMBER,
                arguments = listOf(navArgument("memberId") { type = NavType.LongType })
            ) { backStackEntry ->
                val memberId = backStackEntry.arguments?.getLong("memberId")
                val members by viewModel.allMembersIncludingInactive.collectAsState()
                val existing = members.find { it.id == memberId }
                AddEditMemberScreen(viewModel = viewModel, existing = existing, seats = seats, onSaved = { navController.popBackStack() })
            }

            composable(Screen.Seats.route) { SeatsScreen(viewModel) }
            composable(Screen.Fees.route) { FeesScreen(viewModel) }
            composable(Screen.Attendance.route) { AttendanceScreen(viewModel) }
            composable(ROUTE_REPORTS) { ReportsScreen(viewModel) }
            composable(ROUTE_SETTINGS) { SettingsScreen(viewModel, isDarkMode, onDarkModeChange) }
        }
    }
}
