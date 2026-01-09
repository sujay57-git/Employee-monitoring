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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.CredentialStore
import com.firstapp.emptracker.data.model.User
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayrollOverviewScreen(navController: NavController) {
    val userCredentials by CredentialStore.users.collectAsState()
    val employees: List<User> = userCredentials.map { it.user }.filter { it.role == "Employee" }
    var selectedEmployee by remember { mutableStateOf<User?>(null) }
    var salary by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("$") }
    var isPaid by remember { mutableStateOf(false) }
    var totalPayout by remember { mutableDoubleStateOf(0.0) }
    var payoutCurrency by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var currencyExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("PAYROLL OVERVIEW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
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
            TotalMonthlyPayout(totalPayout, payoutCurrency)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF283593))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Employee Dropdown
                    Box {
                        OutlinedTextField(
                            value = selectedEmployee?.name ?: "Select an option",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            shape = RoundedCornerShape(50),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BrandDark) },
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
                        Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(BrandAccent)
                                .heightIn(max = 200.dp)
                        ) {
                            employees.forEach { employee ->
                                DropdownMenuItem(text = { Text(employee.name, color = BrandDark) }, onClick = {
                                    selectedEmployee = employee
                                    expanded = false
                                })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = salary,
                            onValueChange = { salary = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Salary", color = BrandDark.copy(alpha = 0.7f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        // Currency Dropdown
                        Box {
                            OutlinedTextField(
                                value = currency,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.width(90.dp),
                                shape = RoundedCornerShape(50),
                                trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = BrandAccent,
                                    unfocusedContainerColor = BrandAccent
                                )
                            )
                            Box(modifier = Modifier.matchParentSize().clickable { currencyExpanded = true })
                            DropdownMenu(
                                expanded = currencyExpanded,
                                onDismissRequest = { currencyExpanded = false },
                                modifier = Modifier.background(BrandAccent)
                            ) {
                                DropdownMenuItem(text = { Text("$") }, onClick = {
                                    currency = "$"
                                    currencyExpanded = false
                                })
                                DropdownMenuItem(text = { Text("₹") }, onClick = {
                                    currency = "₹"
                                    currencyExpanded = false
                                })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            isPaid = true
                            totalPayout += salary.toDoubleOrNull() ?: 0.0
                            payoutCurrency = currency
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = if (isPaid) Color.Green else BrandAccent),
                        enabled = selectedEmployee != null && salary.isNotBlank() && !isPaid
                    ) {
                        Text(if (isPaid) "PAID SUCCESSFULLY" else "MARK AS PAID", color = BrandDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TotalMonthlyPayout(totalPayout: Double, currency: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("TOTAL MONTHLY PAYOUT", color = Color.White, fontSize = 16.sp)
            Text("$currency${String.format(Locale.getDefault(), "%.2f", totalPayout)}", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            Text("Based on active attendance logs for current cycle", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}
