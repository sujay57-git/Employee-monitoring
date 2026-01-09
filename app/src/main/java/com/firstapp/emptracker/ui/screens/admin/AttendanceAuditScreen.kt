package com.firstapp.emptracker.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.AttendanceRecord
import com.firstapp.emptracker.data.model.AttendanceStatus
import com.firstapp.emptracker.data.model.AttendanceStore
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceAuditScreen(navController: NavController) {
    val attendanceRecords by AttendanceStore.attendanceRecords.collectAsState()
    val presentToday = attendanceRecords.count { it.status == AttendanceStatus.PRESENT }
    val lateArrivals = attendanceRecords.count { it.status == AttendanceStatus.LATE }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("ATTENDANCE LOGS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
                AttendanceCard("PRESENT TODAY", presentToday.toString(), Color(0xFF4CAF50), Modifier.weight(1f))
                AttendanceCard("LATE ARRIVALS", lateArrivals.toString(), Color(0xFFFFA000), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Daily Log
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, contentDescription = "Daily Log", tint = Color.White)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text("Daily Log", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (attendanceRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No attendance logs for today.", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(attendanceRecords) { record ->
                        AttendanceLogItem(record)
                    }
                }
            }
        }
    }
}

@Composable
fun AttendanceCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.White, fontSize = 14.sp)
        }
    }
}

@Composable
fun AttendanceLogItem(record: AttendanceRecord) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(record.employeeName, color = Color.White, fontWeight = FontWeight.Bold)
            val timeText = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(record.checkIn)
            Text(timeText, color = Color.LightGray)
        }
        Text(
            text = record.status.name,
            color = if (record.status == AttendanceStatus.LATE) Color(0xFFFFA000) else Color(0xFF4CAF50),
            modifier = Modifier
                .background(
                    if (record.status == AttendanceStatus.LATE) Color(0xFFFFF8E1).copy(alpha = 0.5f)
                    else Color(0xFFE8F5E9).copy(alpha = 0.5f),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
