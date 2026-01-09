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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.firstapp.emptracker.data.model.LeaveRequest
import com.firstapp.emptracker.data.model.LeaveStatus
import com.firstapp.emptracker.data.model.LeaveStore
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveManagementScreen(navController: NavController) {
    val leaveRequests by LeaveStore.leaveRequests.collectAsState()
    val pendingRequests = leaveRequests.filter { it.status == LeaveStatus.PENDING }
    val leaveHistory = leaveRequests.filter { it.status != LeaveStatus.PENDING }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("LEAVE REQUESTS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = HeaderColor)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Pending Requests
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = "Pending Requests", tint = Color.White)
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text("Pending Requests", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (pendingRequests.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No pending requests.", color = Color.White.copy(alpha = 0.7f))
                    }
                }
            } else {
                items(pendingRequests) { request ->
                    PendingLeaveRequestItem(request) { updatedRequest ->
                        LeaveStore.updateLeaveRequest(updatedRequest)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
                // History
                Text("HISTORY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (leaveHistory.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No leave history.", color = Color.White.copy(alpha = 0.7f))
                    }
                }
            } else {
                items(leaveHistory) { request ->
                    LeaveHistoryItem(request)
                }
            }
        }
    }
}

@Composable
fun PendingLeaveRequestItem(request: LeaveRequest, onUpdate: (LeaveRequest) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(request.employeeName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("${request.type} • ${request.dates}", color = Color.LightGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(request.reason, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onUpdate(request.copy(status = LeaveStatus.REJECTED)) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Reject", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REJECT", color = Color.White)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = { onUpdate(request.copy(status = LeaveStatus.APPROVED)) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Approve", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("APPROVE", color = Color.White)
                }
            }
        }
    }
}


@Composable
fun LeaveHistoryItem(request: LeaveRequest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(request.employeeName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                 Text("${request.type} • ${request.dates}", color = Color.LightGray, fontSize = 14.sp)
            }
            Text(
                text = request.status.name,
                color = if (request.status == LeaveStatus.APPROVED) Color(0xFF4CAF50) else Color(0xFFE53935),
                modifier = Modifier.background(if (request.status == LeaveStatus.APPROVED) Color(0xFF4CAF50) else Color(0xFFFFEBEE).copy(alpha=0.5f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
