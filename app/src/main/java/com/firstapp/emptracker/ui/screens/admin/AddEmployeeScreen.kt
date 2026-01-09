package com.firstapp.emptracker.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.Employee
import com.firstapp.emptracker.data.model.KPI
import com.firstapp.emptracker.data.model.KpiStore
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEmployeeScreen(navController: NavController) {
    var employeeName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var kpiScore by remember { mutableStateOf("") }
    var taskCompletion by remember { mutableStateOf("") }
    var attendanceRate by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("ADD NEW EMPLOYEE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
                .padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Employee Name
            TextField(
                value = employeeName,
                onValueChange = { employeeName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Employee Name", color = BrandDark.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = BrandDark.copy(alpha = 0.7f)) },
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

            // Department
            TextField(
                value = department,
                onValueChange = { department = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Department", color = BrandDark.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = BrandDark.copy(alpha = 0.7f)) },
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

            // KPI Score
            TextField(
                value = kpiScore,
                onValueChange = { kpiScore = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("KPI Score (0-100)", color = BrandDark.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null, tint = BrandDark.copy(alpha = 0.7f)) },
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

            // Task Completion
            TextField(
                value = taskCompletion,
                onValueChange = { taskCompletion = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Task Completion (0-100)", color = BrandDark.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Assignment, contentDescription = null, tint = BrandDark.copy(alpha = 0.7f)) },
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

            // Attendance Rate
            TextField(
                value = attendanceRate,
                onValueChange = { attendanceRate = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Attendance Rate (0-100)", color = BrandDark.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.CoPresent, contentDescription = null, tint = BrandDark.copy(alpha = 0.7f)) },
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

            Spacer(modifier = Modifier.height(8.dp))

            // Add Employee Button
            Button(
                onClick = {
                    val score = kpiScore.toIntOrNull() ?: 0
                    val taskVal = taskCompletion.toIntOrNull() ?: 0
                    val attendVal = attendanceRate.toIntOrNull() ?: 0
                    
                    val trimmedName = employeeName.trim()
                    
                    val newEmployee = Employee(
                        id = trimmedName,
                        name = trimmedName,
                        department = department,
                        kpiScore = score,
                        taskCompletion = taskVal,
                        attendanceRate = attendVal
                    )
                    EmployeeStore.addEmployee(newEmployee)
                    KpiStore.addKpi(KPI(trimmedName, score, taskVal, attendVal))
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
            ) {
                Text("ADD EMPLOYEE", color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
