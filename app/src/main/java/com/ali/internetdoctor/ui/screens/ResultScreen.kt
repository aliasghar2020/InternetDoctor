package com.ali.internetdoctor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ali.internetdoctor.diagnosis.ProblemLevel
import com.ali.internetdoctor.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    navController: NavController,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("نتیجه بررسی") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.isChecking) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text(uiState.progressMessage)
                    }
                }
            } else {
                val diagnosis = uiState.diagnosis
                if (diagnosis != null) {
                    val containerColor = when (diagnosis.level) {
                        ProblemLevel.OK -> MaterialTheme.colorScheme.primaryContainer
                        ProblemLevel.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                        ProblemLevel.ERROR -> MaterialTheme.colorScheme.errorContainer
                    }
                    val icon = when (diagnosis.level) {
                        ProblemLevel.OK -> Icons.Default.CheckCircle
                        ProblemLevel.WARNING -> Icons.Default.Warning
                        ProblemLevel.ERROR -> Icons.Default.Error
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = diagnosis.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = diagnosis.message,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    if (diagnosis.solutions.isNotEmpty()) {
                        Text(
                            text = "راهکارهای پیشنهادی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        diagnosis.solutions.forEachIndexed { index, solution ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "${index + 1}.",
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(text = solution)
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "جزئیات تست",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )

                ResultItem("پینگ", if (uiState.pingMs >= 0) "${uiState.pingMs} ms" else "—")
                ResultItem("سرعت دانلود", if (uiState.downloadMbps > 0) "%.1f Mbps".format(uiState.downloadMbps) else "—")
                ResultItem("سرعت آپلود", if (uiState.uploadMbps > 0) "%.1f Mbps".format(uiState.uploadMbps) else "—")
                ResultItem("نوع شبکه", uiState.networkType)
                ResultItem("Gateway (مودم)", uiState.gatewayIp.ifEmpty { "پیدا نشد" })
            }
        }
    }
}

@Composable
private fun ResultItem(label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label)
            Text(value, fontWeight = FontWeight.Medium)
        }
    }
}
