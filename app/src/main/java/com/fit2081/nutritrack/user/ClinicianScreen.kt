package com.fit2081.nutritrack.user

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fit2081.nutritrack.HomeScreen
import com.fit2081.nutritrack.InsightsScreen
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachActivity

class ClinicianScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClinicianDashBoard(context = this)
        }
    }
}

/**
 * UI for Clinician screen.
 * Displays the average scores of male and female patients.
 * generate pattern insights using GenAI.
 * **/
@Composable
fun ClinicianDashBoard(context: Context, viewModel: PatientViewModel = viewModel(factory = PatientViewModelFactory(context.applicationContext as Application))) {
    val avgMale by viewModel.avgHeifaMale.observeAsState(0.0)
    val avgFemale by viewModel.avgHeifaFemale.observeAsState(0.0)
    val insights by viewModel.insights.observeAsState(emptyList())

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Clinician Dashboard", style = MaterialTheme.typography.headlineMedium)

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = "Average HEIFA (Male): $avgMale",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge
            )
            OutlinedTextField(
                value = "Average HEIFA (Female): $avgFemale",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { viewModel.findDataPatterns() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Find Data Pattern")
            }

            Spacer(Modifier.height(16.dp))

            insights.forEach { insight ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                ) {
                    Text(insight, modifier = Modifier.padding(20.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Done button takes you back to settings screen
            Button(
                onClick = { (context as? Activity)?.finish() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Done")
            }
        }
    }
}
