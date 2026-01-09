package com.firstapp.emptracker.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.Report
import com.firstapp.emptracker.data.model.ReportStatus
import com.firstapp.emptracker.data.model.ReportStore
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(navController: NavController) {
    var showStaffFilterDialog by remember { mutableStateOf(false) }
    var showDateRangeDialog by remember { mutableStateOf(false) }
    val reports by ReportStore.reports.collectAsState()
    val employeesWithReports = reports.map { it.employeeName }.distinct()

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("VIEW REPORTS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = HeaderColor)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { showStaffFilterDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Select Employee", tint = BrandDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Employee", color = BrandDark)
                }
                Button(
                    onClick = { showDateRangeDialog = true },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Select Date Range", tint = BrandDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Date Range", color = BrandDark)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrandAccent.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                if (reports.isEmpty()) {
                    Text("No reports submitted yet.", color = Color.White, modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(reports) { report ->
                            ReportItem(navController, report)
                        }
                    }
                }
            }
        }
    }

    if (showStaffFilterDialog) {
        FilterByStaffDialog(employeesWithReports) { showStaffFilterDialog = false }
    }

    if (showDateRangeDialog) {
        SelectDateRangeDialog { showDateRangeDialog = false }
    }
}

@Composable
fun ReportItem(navController: NavController, report: Report) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(report.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = BrandDark)
                Spacer(modifier = Modifier.weight(1f))
                Text(report.employeeName, color = Color.Gray)
            }
            Text(report.content, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = report.status.name,
                    color = if (report.status == ReportStatus.REVIEWED) Color(0xFF4CAF50) else Color(0xFFFFA000),
                    modifier = Modifier.background(if (report.status == ReportStatus.REVIEWED) Color(0xFFE8F5E9) else Color(0xFFFFF8E1), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { navController.navigate("report_details/${report.id}") },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandDark)
                ) {
                    Text("Review Report →", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterByStaffDialog(employees: List<String>, onDismiss: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedEmployee by remember { mutableStateOf("All Employees") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Filter by Staff", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandDark)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = BrandDark)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search staff...", color = BrandDark.copy(alpha = 0.7f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = BrandDark) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BrandAccent.copy(alpha = 0.5f),
                        unfocusedContainerColor = BrandAccent.copy(alpha = 0.5f),
                        cursorColor = BrandDark,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = BrandDark,
                        unfocusedTextColor = BrandDark
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filteredEmployees = listOf("All Employees") + employees.filter { it.contains(searchQuery, ignoreCase = true) }
                    items(filteredEmployees) { employee ->
                        StaffItem(employee, employee == selectedEmployee) { selectedEmployee = it }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffItem(name: String, selected: Boolean, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) BrandAccent.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable { onSelect(name) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, fontSize = 16.sp, color = BrandDark)
        if (selected) {
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.Check, contentDescription = "Selected", tint = BrandDark)
        }
    }
}

@Composable
fun SelectDateRangeDialog(onDismiss: () -> Unit) {
    var selectedDateRange by remember { mutableStateOf("All Time") }
    val dateRanges = listOf("All Time", "Today", "Last 7 Days", "Last 30 Days")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Date Range", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandDark)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = BrandDark)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateRanges) { range ->
                        DateRangeItem(range, range == selectedDateRange) { selectedDateRange = it }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandAccent.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Custom date range selection is currently under maintenance. Please use the presets above.", color = BrandDark, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun DateRangeItem(text: String, selected: Boolean, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) BrandAccent.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable { onSelect(text) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, fontSize = 16.sp, color = BrandDark)
        if (selected) {
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.Check, contentDescription = "Selected", tint = BrandDark)
        }
    }
}
