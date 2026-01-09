package com.firstapp.emptracker.ui.screens

import android.util.Patterns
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.firstapp.emptracker.data.model.Credentials
import com.firstapp.emptracker.data.model.CredentialStore
import com.firstapp.emptracker.data.model.User
import com.firstapp.emptracker.data.model.UserSession
import com.firstapp.emptracker.ui.theme.BrandAccent
import com.firstapp.emptracker.ui.theme.BrandDark
import com.firstapp.emptracker.ui.theme.BrandLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(navController: NavController, role: String, isLogin: Boolean) {
    if (isLogin) {
        LoginContent(navController, role)
    } else {
        CreateAccountContent(navController, role)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginContent(navController: NavController, role: String) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLoginEnabled = email.isNotBlank() && password.isNotBlank()

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "User Icon",
                    modifier = Modifier.size(70.dp),
                    tint = BrandDark
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "$role Login",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))
            TextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email", color = BrandDark.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password", color = BrandDark.copy(alpha = 0.5f)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    val user = CredentialStore.findUser(email, password)
                    if (user != null && user.role.equals(role, ignoreCase = true)) {
                        UserSession.login(user, rememberMe = true)
                        val route = if (role.equals("Admin", ignoreCase = true)) "admin_dashboard" else "employee_dashboard"
                        navController.navigate(route) {
                            popUpTo("role_selection") { inclusive = true }
                        }
                    }
                },
                enabled = isLoginEnabled,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = BrandLight)
            ) {
                Text(text = "LOGIN", color = Color.White, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TextButton(onClick = { navController.navigate("reset_password") }) {
                    Text("Forgot password?", color = BrandAccent)
                }
                TextButton(onClick = {
                    val route = if (role.equals("Admin", ignoreCase = true)) "auth/admin?isLogin=false" else "auth/employee?isLogin=false"
                    navController.navigate(route)
                }) {
                    Text("Create new account", color = BrandAccent)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateAccountContent(navController: NavController, role: String) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isCreateAccountEnabled = fullName.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank()

    fun validateAndCreateAccount() {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errorMessage = "Invalid email address"
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters long"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Passwords do not match"
            return
        }

        val user = User(fullName, email, role)
        val credentials = Credentials(email, password, user)
        CredentialStore.addUser(credentials)
        UserSession.login(user, rememberMe = true)
        val route = if (role.equals("Admin", ignoreCase = true)) "admin_dashboard" else "employee_dashboard"
        navController.navigate(route) {
            popUpTo("role_selection") { inclusive = true }
        }
    }

    Scaffold(
        containerColor = BrandDark,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "CREATE $role ACCOUNT".uppercase(),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            errorMessage?.let {
                Text(it, color = Color.Red, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
            }
            TextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = { Text("Full Name", color = BrandDark.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("Email", color = BrandDark.copy(alpha = 0.5f)) },
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password", color = BrandDark.copy(alpha = 0.5f)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = { Text("Confirm Password", color = BrandDark.copy(alpha = 0.5f)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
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
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { validateAndCreateAccount() },
                enabled = isCreateAccountEnabled,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = BrandLight)
            ) {
                Text(text = "CREATE ACCOUNT", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}
