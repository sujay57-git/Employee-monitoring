package com.firstapp.emptracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.firstapp.emptracker.data.model.ReportStore
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.screens.AuthScreen
import com.firstapp.emptracker.ui.screens.ResetPasswordScreen
import com.firstapp.emptracker.ui.screens.RoleSelectionScreen
import com.firstapp.emptracker.ui.screens.admin.AddEmployeeScreen
import com.firstapp.emptracker.ui.screens.admin.AdminDashboardScreen
import com.firstapp.emptracker.ui.screens.admin.AnnouncementBroadcasterScreen
import com.firstapp.emptracker.ui.screens.admin.AttendanceAuditScreen
import com.firstapp.emptracker.ui.screens.admin.EmployeeDetailScreen
import com.firstapp.emptracker.ui.screens.admin.EmployeeListScreen
import com.firstapp.emptracker.ui.screens.admin.LeaveManagementScreen
import com.firstapp.emptracker.ui.screens.admin.PayrollOverviewScreen
import com.firstapp.emptracker.ui.screens.admin.PerformanceAnalyticsScreen
import com.firstapp.emptracker.ui.screens.admin.ReportDetailsScreen
import com.firstapp.emptracker.ui.screens.admin.ReportsScreen
import com.firstapp.emptracker.ui.screens.admin.TaskAssignmentScreen
import com.firstapp.emptracker.ui.screens.employee.AnnouncementsScreen
import com.firstapp.emptracker.ui.screens.employee.CreateNewReportScreen
import com.firstapp.emptracker.ui.screens.employee.EmployeeDashboardScreen
import com.firstapp.emptracker.ui.screens.employee.LeaveRequestsScreen
import com.firstapp.emptracker.ui.screens.employee.PersonalGoalsScreen
import com.firstapp.emptracker.ui.screens.employee.PerformanceVisualizationScreen
import com.firstapp.emptracker.ui.screens.employee.ReportPortalScreen
import com.firstapp.emptracker.ui.screens.employee.SmartAttendanceScreen
import com.firstapp.emptracker.ui.screens.employee.TaskBoardScreen
import com.firstapp.emptracker.ui.screens.internal.DatabaseInspectorScreen
import com.firstapp.emptracker.ui.screens.internal.ServerHealthMonitorScreen
import com.firstapp.emptracker.ui.screens.internal.SystemLogsScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val currentUser by UserSession.currentUser.collectAsState()

    val startDestination = when {
        currentUser?.role?.equals("Admin", ignoreCase = true) == true -> "admin_dashboard"
        currentUser?.role?.equals("Employee", ignoreCase = true) == true -> "employee_dashboard"
        else -> "role_selection"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("role_selection") {
            RoleSelectionScreen(navController = navController)
        }
        composable(
            "auth/{role}?isLogin={isLogin}",
            arguments = listOf(
                navArgument("role") { type = NavType.StringType },
                navArgument("isLogin") { type = NavType.BoolType; defaultValue = true }
            )
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: ""
            val isLogin = backStackEntry.arguments?.getBoolean("isLogin") ?: true
            AuthScreen(navController = navController, role = role, isLogin = isLogin)
        }
        composable("reset_password") {
            ResetPasswordScreen(navController = navController)
        }
        composable("admin_dashboard") {
            AdminDashboardScreen(navController = navController)
        }
        composable("add_employee") {
            AddEmployeeScreen(navController = navController)
        }
        composable("employee_list") {
            EmployeeListScreen(navController = navController)
        }
        composable("employee_detail/{employeeId}") { backStackEntry ->
            val employeeId = backStackEntry.arguments?.getString("employeeId") ?: ""
            EmployeeDetailScreen(navController = navController, employeeId = employeeId)
        }
        composable("task_assignment") {
            TaskAssignmentScreen(navController = navController)
        }
        composable("announcement_broadcaster") {
            AnnouncementBroadcasterScreen(navController = navController)
        }
        composable("leave_management") {
            LeaveManagementScreen(navController = navController)
        }
        composable("attendance_audit") {
            AttendanceAuditScreen(navController = navController)
        }
        composable("performance_analytics") {
            PerformanceAnalyticsScreen(navController = navController)
        }
        composable("reports") {
            ReportsScreen(navController = navController)
        }
        composable("report_details/{reportId}") { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId")
            val reports by ReportStore.reports.collectAsState()
            val report = reports.find { it.id == reportId }
            if (report != null) {
                ReportDetailsScreen(navController = navController, report = report)
            }
        }
        composable("payroll_overview") {
            PayrollOverviewScreen(navController = navController)
        }
        composable("server_health_monitor") {
            ServerHealthMonitorScreen(navController = navController)
        }
        composable("database_inspector") {
            DatabaseInspectorScreen(navController = navController)
        }
        composable("system_logs") {
            SystemLogsScreen(navController = navController)
        }
        composable("employee_dashboard") {
            EmployeeDashboardScreen(navController = navController)
        }
        composable("smart_attendance") {
            SmartAttendanceScreen(navController = navController)
        }
        composable("task_board") {
            TaskBoardScreen(navController = navController)
        }
        composable("personal_goals") {
            PersonalGoalsScreen(navController = navController)
        }
        composable("report_portal") {
            ReportPortalScreen(navController = navController)
        }
        composable("create_new_report") {
            CreateNewReportScreen(navController = navController)
        }
        composable("leave_requests") {
            LeaveRequestsScreen(navController = navController)
        }
        composable("performance_visualization") {
            PerformanceVisualizationScreen(navController = navController)
        }
        composable("announcements") {
            AnnouncementsScreen(navController = navController)
        }
    }
}
