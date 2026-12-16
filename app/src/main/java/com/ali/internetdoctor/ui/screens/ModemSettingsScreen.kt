package com.ali.internetdoctor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ali.internetdoctor.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModemSettingsScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var modemIp by remember { mutableStateOf(uiState.modemIp.ifEmpty { uiState.gatewayIp.ifEmpty { "192.168.0.1" } }) }
    var username by remember { mutableStateOf(uiState.modemUsername.ifEmpty { "admin" }) }
    var password by remember { mutableStateOf(uiState.modemPassword) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("تنظیمات مودم D-Link") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "اطلاعات ورود به پنل مودم را وارد کنید. این اطلاعات فقط روی گوشی شما ذخیره می‌شود.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = modemIp,
                onValueChange = { modemIp = it },
                label = { Text("آدرس IP مودم") },
                placeholder = { Text("192.168.0.1") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("نام کاربری") },
                placeholder = { Text("admin") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("رمز عبور") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.saveModemSettings(modemIp.trim(), username.trim(), password)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ذخیره تنظیمات")
            }

            OutlinedButton(
                onClick = {
                    viewModel.saveModemSettings(modemIp.trim(), username.trim(), password)
                    navController.navigate("modem_webview")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("باز کردن پنل مودم")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "نکته: در مودم‌های D-Link معمولاً آدرس ۱۹۲.۱۶۸.۰.۱ یا ۱۹۲.۱۶۸.۱.۱ و نام کاربری admin است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
