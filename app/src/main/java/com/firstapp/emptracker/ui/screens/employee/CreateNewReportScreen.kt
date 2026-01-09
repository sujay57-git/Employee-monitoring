package com.firstapp.emptracker.ui.screens.employee

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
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
import com.firstapp.emptracker.data.model.Report
import com.firstapp.emptracker.data.model.ReportStatus
import com.firstapp.emptracker.data.model.ReportStore
import com.firstapp.emptracker.data.model.User
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.HeaderColor
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNewReportScreen(navController: NavController) {
    val user by UserSession.currentUser.collectAsState()

    LaunchedEffect(user) {
        if (user == null) {
            navController.navigate("role_selection") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { Text("NEW REPORT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = HeaderColor)
            )
        }
    ) { paddingValues ->
        user?.let { currentUser ->
            CreateNewReportContent(paddingValues, currentUser, navController)
        } ?: Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateNewReportContent(
    paddingValues: PaddingValues,
    currentUser: User,
    navController: NavController
) {
    var reportTitle by remember { mutableStateOf("") }
    var reportDetails by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = reportTitle,
            onValueChange = { reportTitle = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Report Title", color = BrandDark.copy(alpha = 0.7f)) },
            shape = RoundedCornerShape(16.dp),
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
        OutlinedTextField(
            value = reportDetails,
            onValueChange = { reportDetails = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = { Text("Type your report details here...", color = BrandDark.copy(alpha = 0.7f)) },
            shape = RoundedCornerShape(16.dp),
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
        Button(
            onClick = {
                val newReport = Report(
                    id = UUID.randomUUID().toString(),
                    employeeName = currentUser.name,
                    title = reportTitle,
                    content = reportDetails,
                    status = ReportStatus.PENDING
                )
                ReportStore.addReport(newReport)
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
        ) {
            Text("SUBMIT REPORT", color = BrandDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
