package com.studycentre.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Members : Screen("members", "Members", Icons.Filled.People)
    object Seats : Screen("seats", "Seats", Icons.Filled.EventSeat)
    object Fees : Screen("fees", "Fees", Icons.Filled.Payments)
    object Attendance : Screen("attendance", "Attendance", Icons.Filled.HowToReg)

    companion object {
        val bottomNavItems = listOf(Dashboard, Members, Seats, Fees, Attendance)
    }
}

// Additional non-bottom-nav routes
const val ROUTE_ADD_MEMBER = "add_member"
const val ROUTE_EDIT_MEMBER = "edit_member/{memberId}"
const val ROUTE_REPORTS = "reports"
const val ROUTE_SETTINGS = "settings"
fun editMemberRoute(memberId: Long) = "edit_member/$memberId"
