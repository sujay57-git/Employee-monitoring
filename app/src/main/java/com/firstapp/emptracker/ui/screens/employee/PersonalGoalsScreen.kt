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
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.util.Calendar

data class Goal(val id: Long, val text: String, val targetDate: String, var isCompleted: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalGoalsScreen(navController: NavController) {
    var goals by remember { mutableStateOf(emptyList<Goal>()) }
    var newGoalText by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("dd-mm-yyyy") }
    val context = LocalContext.current

    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            targetDate = String.format("%02d-%02d-%d", selectedDay, selectedMonth + 1, selectedYear)
        },
        year, month, day
    )

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("SET GOALS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("New Goal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandDark)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = newGoalText,
                        onValueChange = { newGoalText = it },
                        placeholder = { Text("I want to achieve...", color = BrandDark.copy(alpha = 0.7f)) },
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
                    Text("Target Date", color = BrandDark, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAccent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(targetDate, color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = BrandDark)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (newGoalText.isNotBlank()) {
                                val newGoal = Goal(System.currentTimeMillis(), newGoalText, targetDate, false)
                                goals = goals + newGoal
                                newGoalText = ""
                                targetDate = "dd-mm-yyyy"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
                    ) {
                        Text("ADD GOAL", color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("My Goals", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(8.dp))
            if (goals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No goals set yet.", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(goals) { goal ->
                        GoalItem(goal) { updatedGoal ->
                            goals = goals.map { if (it.id == updatedGoal.id) updatedGoal else it }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalItem(goal: Goal, onGoalUpdate: (Goal) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = goal.isCompleted,
            onCheckedChange = {
                val updatedGoal = goal.copy(isCompleted = it)
                onGoalUpdate(updatedGoal)
            }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = goal.text,
                color = if (goal.isCompleted) Color.Gray else Color.White,
                textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )
            Text(
                text = "Target: ${goal.targetDate}",
                color = if (goal.isCompleted) Color.Gray else Color.LightGray,
                fontSize = 12.sp
            )
        }
    }
}
