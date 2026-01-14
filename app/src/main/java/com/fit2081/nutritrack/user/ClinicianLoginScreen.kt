package com.fit2081.nutritrack.user

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fit2081.nutritrack.HomeScreen
import com.fit2081.nutritrack.InsightsScreen
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachActivity
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme

class ClinicianLoginScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriTrackTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ClinicianLoginView(context = this)
                }
            }
        }
    }
}

/**
 * UI for clinician login. Ask the user to enter the secret key.
 * Navigate to ClinicianScreen if the user enter the correct key.
 * **/
@Composable
fun ClinicianLoginView(context: Context) {
    var key by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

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
                    onClick = { }
                )
            }
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Clinician Login", style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = key,
                onValueChange = { key = it },
                label = { Text("Clinician Key") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (key == "dollar-entry-apples") {
                        val intent = Intent(context, ClinicianScreen::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    } else {
                        error = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Clinician Login")
            }
            if (error) {
                Text("Invalid key. Please try again.", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}