package com.fit2081.nutritrack

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachActivity
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import com.fit2081.nutritrack.user.ClinicianLoginScreen

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NutriTrackTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SettingsScreen(context = this) {
                        // On logout, navigate back to LoginScreen
                        val intent = Intent(this, LoginScreen::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            }
        }
    }
}

/**
 * Setting screen UI which displays the user details.
 * Logout button for log out
 * Clinician Login button to bring the user to ClinicianLoginScreen
 * **/
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SettingsScreen(
    context: Context,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(context.applicationContext as android.app.Application)),
    onLogout: () -> Unit = {},
) {
    val userId = authViewModel.getUserId()
    val userInfo by authViewModel.currentUser.observeAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, HomeScreen::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Insights") },
                    label = { Text("Insights") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, InsightsScreen::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "NutriCoach") },
                    label = { Text("NutriCoach") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, NutriCoachActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = true,
                    onClick = { /* Already on SettingsScreen */ }
                )
            }
        }
    ) { innerPadding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(60.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text("Settings", style = MaterialTheme.typography.displayMedium, modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(modifier = Modifier.height(30.dp))

        Text("ACCOUNT", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

        Spacer(modifier = Modifier.height(30.dp))

        Text("Name: ${userInfo?.name ?: "-"}", style = MaterialTheme.typography.bodyLarge)

        Text("Phone: ${userInfo?.phoneNumber ?: "-"}", style = MaterialTheme.typography.bodyLarge)

        Text("User ID: $userId", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                authViewModel.logout()
                val intent = Intent(context, LoginScreen::class.java)
                context.startActivity(intent)
                if (context is Activity) context.finish()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
        Button(
            onClick = {
                val intent = Intent(context, ClinicianLoginScreen::class.java)
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clinician Login")
        }
    }
    }
} 