package com.firstapp.emptracker.ui.screens.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.AttendanceRecord
import com.firstapp.emptracker.data.model.AttendanceStatus
import com.firstapp.emptracker.data.model.AttendanceStore
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartAttendanceScreen(navController: NavController) {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    val attendanceRecords by AttendanceStore.attendanceRecords.collectAsState()
    val user by UserSession.currentUser.collectAsState()
    val todaysRecord = attendanceRecords.find { it.employeeName == user?.name && isToday(it.date) }
    val isClockedIn = todaysRecord != null && todaysRecord.checkOut == null

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = System.currentTimeMillis()
        }
    }

    val timeFormatter = SimpleDateFormat("hh : mm a", Locale.getDefault())
    val dateFormatter = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("TIME & ATTENDANCE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeFormatter.format(Date(currentTime)),
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = dateFormatter.format(Date(currentTime)),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .border(4.dp, if (isClockedIn) Color(0xFFFF1744) else Color(0xFF00C853), CircleShape)
                    .clickable {                        val now = Date()
                        if (!isClockedIn) {
                            val calendar = Calendar.getInstance()
                            calendar.time = now
                            val hour = calendar.get(Calendar.HOUR_OF_DAY)
                            val minute = calendar.get(Calendar.MINUTE)
                            val status = if (hour < 9 || (hour == 9 && minute <= 15)) AttendanceStatus.PRESENT else AttendanceStatus.LATE

                            val newRecord = AttendanceRecord(
                                id = UUID.randomUUID().toString(),
                                employeeName = user?.name ?: "Unknown",
                                date = now,
                                checkIn = now,
                                status = status
                            )
                            AttendanceStore.addAttendanceRecord(newRecord)
                        } else {
                            todaysRecord?.let {
                                val updatedRecord = it.copy(checkOut = now)
                                AttendanceStore.updateAttendanceRecord(updatedRecord)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val (icon, text, color) = if (isClockedIn) {
                        Triple(Icons.AutoMirrored.Filled.ExitToApp, "CLOCK OUT", Color(0xFFFF1744))
                    } else {
                        Triple(Icons.AutoMirrored.Filled.ExitToApp, "CLOCK IN", Color(0xFF00C853))
                    }
                    Icon(icon, contentDescription = text, tint = color, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            RecentActivity(todaysRecord = todaysRecord, log = attendanceRecords.filter { it.employeeName == user?.name && !isToday(it.date) })
        }
    }
}

@Composable
fun RecentActivity(todaysRecord: AttendanceRecord?, log: List<AttendanceRecord>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF283593), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Recent Activity", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Recent Activity", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))

        todaysRecord?.let { record ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(record.date), color = Color.White, fontWeight = FontWeight.Bold)
                    val timeText = if (record.checkOut != null) {
                        "In: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(record.checkIn)} - Out: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(record.checkOut)}"
                    } else {
                        "In: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(record.checkIn)}"
                    }
                    Text(timeText, color = Color.LightGray)
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (record.checkOut == null) {
                        Text("Ongoing", color = Color.LightGray, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = record.status.name,
                        color = Color.White,
                        modifier = Modifier
                            .background(
                                if (record.status == AttendanceStatus.LATE) Color(0xFFFFA000) else Color(0xFF4CAF50),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (log.isEmpty() && todaysRecord == null) {
            Text("No recent activity.", color = Color.White.copy(alpha = 0.7f))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(log.sortedByDescending { it.date }) { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(entry.date), color = Color.White, fontWeight = FontWeight.Bold)
                            val timeText = "In: ${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(entry.checkIn)} - Out: ${entry.checkOut?.let { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(it) } ?: "N/A"}"
                            Text(timeText, color = Color.LightGray)
                        }
                        Text(
                            text = entry.status.name,
                            color = Color.White,
                            modifier = Modifier
                                .background(
                                    if (entry.status == AttendanceStatus.LATE) Color(0xFFFFA000) else Color(0xFF4CAF50),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun isToday(date: Date): Boolean {
    val calendar = Calendar.getInstance()
    val today = calendar.get(Calendar.DAY_OF_YEAR)
    val year = calendar.get(Calendar.YEAR)
    calendar.time = date
    val aDate = calendar.get(Calendar.DAY_OF_YEAR)
    val aYear = calendar.get(Calendar.YEAR)
    return today == aDate && year == aYear
}
