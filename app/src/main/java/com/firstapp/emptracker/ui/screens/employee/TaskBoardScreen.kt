package com.firstapp.emptracker.ui.screens.employee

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
import androidx.compose.material.icons.filled.DateRange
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.Task
import com.firstapp.emptracker.data.model.TaskStatus
import com.firstapp.emptracker.data.model.TaskStore
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskBoardScreen(navController: NavController) {
    val tasks by TaskStore.tasks.collectAsState()
    val user by UserSession.currentUser.collectAsState()
    val myTasks = tasks.filter { it.employeeId == user?.email }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("MY TASKS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
            if (myTasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tasks assigned yet.", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(myTasks) { task ->
                        TaskItem(task) { updatedTask ->
                            TaskStore.updateTask(updatedTask)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onTaskUpdate: (Task) -> Unit) {
    var currentTask by remember { mutableStateOf(task) }
    val formattedDate = remember(currentTask.dueDate) {
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(currentTask.dueDate)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = "Due Date", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Due: $formattedDate", color = Color.White)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = currentTask.status.name,
                    color = when (currentTask.status) {
                        TaskStatus.PENDING -> Color(0xFFFFA000)
                        TaskStatus.IN_PROGRESS -> Color(0xFF1976D2)
                        TaskStatus.COMPLETED -> Color(0xFF4CAF50)
                    },
                    modifier = Modifier
                        .background(
                            when (currentTask.status) {
                                TaskStatus.PENDING -> Color(0xFFFFF8E1).copy(alpha = 0.5f)
                                TaskStatus.IN_PROGRESS -> Color(0xFFE3F2FD).copy(alpha = 0.5f)
                                TaskStatus.COMPLETED -> Color(0xFFE8F5E9).copy(alpha = 0.5f)
                            },
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(currentTask.description, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val updatedTask = currentTask.copy(status = TaskStatus.COMPLETED)
                    currentTask = updatedTask
                    onTaskUpdate(updatedTask)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = if (currentTask.status == TaskStatus.COMPLETED) Color(0xFF4CAF50) else Color(0xFF90CAF9))
            ) {
                if (currentTask.status == TaskStatus.COMPLETED) {
                    Icon(Icons.Default.Check, contentDescription = "Completed", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Completed", color = Color.White)
                } else {
                    Icon(Icons.Default.Check, contentDescription = "Mark as Completed", tint = BrandDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mark as Completed", color = BrandDark)
                }
            }
        }
    }
}
