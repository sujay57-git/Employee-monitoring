package com.firstapp.emptracker.ui.screens.employee

import android.app.DatePickerDialog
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.LeaveRequest
import com.firstapp.emptracker.data.model.LeaveStatus
import com.firstapp.emptracker.data.model.LeaveStore
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.util.Calendar
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveRequestsScreen(navController: NavController) {
    var leaveType by remember { mutableStateOf("Sick Leave") }
    var fromDate by remember { mutableStateOf("dd-mm-yyyy") }
    var toDate by remember { mutableStateOf("dd-mm-yyyy") }
    var reason by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val leaveTypes = listOf("Sick Leave", "Vacation", "Personal Reason")
    val context = LocalContext.current
    val user by UserSession.currentUser.collectAsState()

    val fromDatePickerDialog = createDatePickerDialog(context) { date -> fromDate = date }
    val toDatePickerDialog = createDatePickerDialog(context) { date -> toDate = date }

    val requests by LeaveStore.leaveRequests.collectAsState()
    val isSubmitEnabled = fromDate != "dd-mm-yyyy" && toDate != "dd-mm-yyyy" && reason.isNotBlank()

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("REQUEST LEAVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
            NewRequestCard(
                leaveType = leaveType,
                onLeaveTypeChange = { leaveType = it },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                leaveTypes = leaveTypes,
                fromDate = fromDate,
                onFromDateClick = { fromDatePickerDialog.show() },
                toDate = toDate,
                onToDateClick = { toDatePickerDialog.show() },
                reason = reason,
                onReasonChange = { reason = it },
                isSubmitEnabled = isSubmitEnabled,
                onSubmit = {
                    val newRequest = LeaveRequest(
                        id = UUID.randomUUID().toString(),
                        employeeName = user?.name ?: "Unknown",
                        type = leaveType,
                        dates = "$fromDate - $toDate",
                        reason = reason,
                        status = LeaveStatus.PENDING
                    )
                    LeaveStore.addLeaveRequest(newRequest)
                    // Reset fields
                    leaveType = "Sick Leave"
                    fromDate = "dd-mm-yyyy"
                    toDate = "dd-mm-yyyy"
                    reason = ""
                }
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text("My Requests", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            if (requests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No leave requests submitted yet.", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(requests) { request ->
                        LeaveRequestItem(request)
                    }
                }
            }
        }
    }
}

@Composable
private fun createDatePickerDialog(context: android.content.Context, onDateSet: (String) -> Unit): DatePickerDialog {
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    return DatePickerDialog(context, { _, selectedYear, selectedMonth, selectedDay ->
        onDateSet(String.format("%02d-%02d-%d", selectedDay, selectedMonth + 1, selectedYear))
    }, year, month, day)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRequestCard(
    leaveType: String,
    onLeaveTypeChange: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    leaveTypes: List<String>,
    fromDate: String,
    onFromDateClick: () -> Unit,
    toDate: String,
    onToDateClick: () -> Unit,
    reason: String,
    onReasonChange: (String) -> Unit,
    isSubmitEnabled: Boolean,
    onSubmit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = "New Request", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Request", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box {
                OutlinedTextField(
                    value = leaveType,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown") },
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = BrandAccent,
                        unfocusedContainerColor = BrandAccent,
                        cursorColor = BrandDark,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = BrandDark,
                        unfocusedTextColor = BrandDark
                    )
                )
                Box(modifier = Modifier.matchParentSize().clickable { onExpandedChange(true) })
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { onExpandedChange(false) },
                    modifier = Modifier.fillMaxWidth().background(BrandAccent)
                ) {
                    leaveTypes.forEach { type ->
                        DropdownMenuItem(text = { Text(type, color = BrandDark) }, onClick = {
                            onLeaveTypeChange(type)
                            onExpandedChange(false)
                        })
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("From", color = Color.White)
                    Button(
                        onClick = onFromDateClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(fromDate, color = BrandDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = BrandDark, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("To", color = Color.White)
                    Button(
                        onClick = onToDateClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(toDate, color = BrandDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = BrandDark, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = reason,
                onValueChange = onReasonChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                placeholder = { Text("Reason for leave...", color = BrandDark.copy(alpha = 0.7f)) },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = BrandAccent,
                    unfocusedContainerColor = BrandAccent,
                    cursorColor = BrandDark,
                    focusedTextColor = BrandDark,
                    unfocusedTextColor = BrandDark
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSubmit,
                enabled = isSubmitEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
            ) {
                Text("SUBMIT REQUEST", color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun LeaveRequestItem(request: LeaveRequest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(request.type, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(request.dates, color = Color.LightGray, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = request.status.name,
                color = when (request.status) {
                    LeaveStatus.APPROVED -> Color.White
                    LeaveStatus.REJECTED -> Color.White
                    else -> Color.DarkGray
                },
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(
                        when (request.status) {
                            LeaveStatus.APPROVED -> Color(0xFF4CAF50)
                            LeaveStatus.REJECTED -> Color(0xFFE53935)
                            else -> Color(0xFFFFA000)
                        },
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
