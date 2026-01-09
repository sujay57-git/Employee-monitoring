package com.firstapp.emptracker.ui.screens.employee

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.KpiStore
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceVisualizationScreen(navController: NavController) {
    val user by UserSession.currentUser.collectAsState()
    val kpis by KpiStore.kpis.collectAsState()

    // Find KPIs for the logged-in user using their name (as specified in the logic)
    val userKpi = kpis.find { it.employeeId == user?.name }
    
    val score = userKpi?.score ?: 0
    val taskVal = userKpi?.taskCompletion ?: 0
    val attendVal = userKpi?.attendanceRate ?: 0

    // Overall score is an average of the three inputs for visualization
    val overallScore = ((score + taskVal + attendVal) / 3)

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("MY PERFORMANCE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CircularScoreCard(overallScore)
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard(
                        title = "Tasks",
                        value = "$taskVal%",
                        icon = Icons.Default.Assignment,
                        color = Color(0xFF4A5BE5),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Attendance",
                        value = "$attendVal%",
                        icon = Icons.Default.CoPresent,
                        color = Color(0xFF39A275),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                DetailedPerformanceCard(
                    taskRate = taskVal / 100f,
                    attendanceRate = attendVal / 100f,
                    kpiRate = score / 100f
                )
            }
        }
    }
}

@Composable
fun CircularScoreCard(score: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Overall Rating", color = Color.White.copy(alpha = 0.7f), fontSize = 16.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.1f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF6366F1),
                        startAngle = -90f,
                        sweepAngle = (score / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$score%", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = getPerformanceLabel(score), fontSize = 16.sp, color = Color(0xFF818CF8), fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keep up the great work!", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(title, fontSize = 14.sp, color = Color.White.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun DetailedPerformanceCard(taskRate: Float, attendanceRate: Float, kpiRate: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Breakdown Analysis", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(20.dp))
            PerformanceBar("Task Completion", taskRate, Color(0xFF6366F1))
            Spacer(modifier = Modifier.height(16.dp))
            PerformanceBar("Attendance Rate", attendanceRate, Color(0xFF10B981))
            Spacer(modifier = Modifier.height(16.dp))
            PerformanceBar("KPI Compliance", kpiRate, Color(0xFFF59E0B))
        }
    }
}

@Composable
fun PerformanceBar(label: String, progress: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(color)
            )
        }
    }
}

private fun getPerformanceLabel(score: Int): String {
    return when {
        score >= 90 -> "OUTSTANDING"
        score >= 80 -> "EXCELLENT"
        score >= 70 -> "GOOD"
        score >= 50 -> "AVERAGE"
        else -> "NEEDS IMPROVEMENT"
    }
}
