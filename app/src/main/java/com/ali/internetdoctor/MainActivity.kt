package com.ali.internetdoctor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ali.internetdoctor.ui.screens.MainScreen
import com.ali.internetdoctor.ui.screens.ModemSettingsScreen
import com.ali.internetdoctor.ui.screens.ResultScreen
import com.ali.internetdoctor.ui.screens.ModemWebViewScreen
import com.ali.internetdoctor.ui.theme.InternetDoctorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InternetDoctorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainScreen(navController = navController)
                        }
                        composable("result") {
                            ResultScreen(navController = navController)
                        }
                        composable("modem_settings") {
                            ModemSettingsScreen(navController = navController)
                        }
                        composable("modem_webview") {
                            ModemWebViewScreen(navController = navController)
                        }
                    }
                }
            }
        }
    }
}
