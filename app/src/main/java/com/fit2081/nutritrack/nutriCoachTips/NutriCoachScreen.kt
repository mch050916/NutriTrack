package com.fit2081.nutritrack.nutriCoachTips

import android.app.Application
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.setValue
import com.fit2081.nutritrack.HomeScreen
import com.fit2081.nutritrack.InsightsScreen
import com.fit2081.nutritrack.SettingsActivity

class NutriCoachActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userId = intent.getStringExtra("USER_ID") ?: "Unknown User"
        val foodQualityScore = intent.getFloatExtra("FOOD_QUALITY_SCORE", 0f)
        setContent {
            NutriTrackTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NutriCoachScreen(context = this, userId = userId, foodQualityScore = foodQualityScore)
                }
            }
        }
    }
}

/**
 * UI for NutriCoachScreen.
 * User can access fruit details and generate motivational messages and browse
 * all the tips generated before.
 * **/
@Composable
fun NutriCoachScreen(context: Context, userId: String, foodQualityScore: Float) {
    val nutriCoachViewModel: NutriCoachViewModel = viewModel(
        factory = NutriCoachViewModelFactory(
            context.applicationContext as Application,
            userId
        )
    )

    val selectedFruit by nutriCoachViewModel.selectedFruit.observeAsState()
    val isLoading by nutriCoachViewModel.isLoading.observeAsState(false)
    val latestTip by nutriCoachViewModel.generatedTip.observeAsState("")
    val tipHistory by nutriCoachViewModel.tipHistory.observeAsState(emptyList())
    var fruitName by remember { mutableStateOf("") }
    var showTipsDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, HomeScreen::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "Insights") },
                    label = { Text("Insights") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, InsightsScreen::class.java).apply {
                            putExtra("USER_ID", userId)
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "NutriCoach") },
                    label = { Text("NutriCoach") },
                    selected = true,
                    onClick = { /* Already on NutriCoach */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, SettingsActivity::class.java)
                        context.startActivity(intent)
                        (context as? ComponentActivity)?.finish()
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("NutriCoach", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = fruitName,
                    onValueChange = { fruitName = it },
                    label = { Text("Fruit Name") },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // get the fruit details by clicking this button
                Button(
                    onClick = {
                        nutriCoachViewModel.getFruitByName(fruitName)
                              },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Details")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fruit details table
            selectedFruit?.let { fruit ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium)
                        .padding(8.dp)
                ) {
                    FruitDetailRow("family", fruit.family)
                    FruitDetailRow("calories", fruit.nutritions.calories.toString())
                    FruitDetailRow("fat", fruit.nutritions.fat.toString())
                    FruitDetailRow("sugar", fruit.nutritions.sugar.toString())
                    FruitDetailRow("carbohydrates", fruit.nutritions.carbohydrates.toString())
                    FruitDetailRow("protein", fruit.nutritions.protein.toString())
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Motivational message button
            Button(
                onClick = { nutriCoachViewModel.refreshTip() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Motivational Message (AI)")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                CircularProgressIndicator()
                Text("Generating tip...")
            } else if (latestTip.isNotEmpty()) {
                Text(latestTip, modifier = Modifier.fillMaxWidth().padding(8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Shows All Tips button
            Button(
                onClick = { showTipsDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Shows All Tips")
            }

            // dialog displays all the motivational tips generated
            if (showTipsDialog) {
                AlertDialog(
                    onDismissRequest = { showTipsDialog = false },
                    title = { Text("All Motivational Tips") },
                    text = {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            tipHistory.forEach { tip ->
                                Text("- ${tip.tip}", modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showTipsDialog = false }) { Text("Close") }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // clear all the tips generated if it's needed.
            Button(onClick = { nutriCoachViewModel.clearAllTips() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
                ) {
                Text("Clear All Old Tips")
            }
        }
    }
}

/**
 * Composable for displaying fruit details in a row with alignment.
 * **/
@Composable
fun FruitDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(":", modifier = Modifier.padding(horizontal = 4.dp))
        Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
    }
}

class NutriCoachViewModelFactory(private val application: Application, private val userId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        NutriCoachViewModel(application, userId) as T
    }