package com.fit2081.nutritrack

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fit2081.nutritrack.nutriCoachTips.NutriCoachActivity
import com.fit2081.nutritrack.user.PatientViewModel
import com.fit2081.nutritrack.user.PatientViewModelFactory

class InsightsScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NutriTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InsightsScreenContent(
                        context = this,
                        patientViewModel = viewModel(factory = PatientViewModelFactory(applicationContext as android.app.Application))
                    )
                }
            }
        }
    }
}

/**
 * This function contains all the contents require in the insights screen.
 * **/
@Composable
fun InsightsScreenContent(
    context: Context,
    patientViewModel: PatientViewModel = viewModel(factory = PatientViewModelFactory(context.applicationContext as android.app.Application))
) {
    val patient by patientViewModel.currentPatient.observeAsState()
    val foodQualityScore = patient?.totalHeifaScore ?: 0.0
    // a list of food categories with the patient's score
    val foodCategories = listOf(
        Triple("Vegetables", patient?.vegetableScore ?: 0.0, 10f),
        Triple("Fruits", patient?.fruitScore ?: 0.0, 10f),
        Triple("Grains & Cereals", patient?.grainScore ?: 0.0, 10f),
        Triple("Meat & Alternatives", patient?.proteinScore ?: 0.0, 10f),
        Triple("Dairy", patient?.dairyScore ?: 0.0, 10f),
        Triple("Water", patient?.waterScore ?: 0.0, 5f),
        Triple("Unsaturated Fats", patient?.fatScore ?: 0.0, 10f),
        Triple("Sodium", patient?.saltScore ?: 0.0, 10f),
        Triple("Sugar", patient?.sugarScore ?: 0.0, 10f),
        Triple("Alcohol", patient?.alcoholScore ?: 0.0, 5f)
    )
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
                    selected = true,
                    onClick = { /* Already on InsightsScreen */ }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Info, contentDescription = "NutriCoach") },
                    label = { Text("NutriCoach") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, NutriCoachActivity::class.java).apply {
                            putExtra("USER_ID", patient?.userId ?: "")
                            putExtra("FOOD_QUALITY_SCORE", foodQualityScore)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = {
                        val intent = Intent(context, SettingsActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = "Insights: Food Score",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bars for food categories
            foodCategories.forEach { (category, score, maxScore) ->
                ProgressBarItem(category = category, score = score.toFloat(), maxScore = maxScore)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Total Food Quality Score
            Text(
                text = "Total Food Quality Score",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var barWidth by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .onGloballyPositioned { coordinates ->
                            barWidth = coordinates.size.width.toFloat()
                        }
                ) {
                    LinearProgressIndicator(
                        progress = { (foodQualityScore / 100.0).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = Color.Green,
                        trackColor = Color.LightGray
                    )

                    // Dot indicator in the progress bar
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${String.format("%.1f", foodQualityScore)}/100",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { /* Share button */ },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Magenta)
                ) {
                    Text("Share with someone")
                }
                Button(
                    onClick = {
                        val intent = Intent(context, NutriCoachActivity::class.java).apply {
                            putExtra("USER_ID", patient?.userId ?: "Unknown User")
                            putExtra("FOOD_QUALITY_SCORE", patient?.totalHeifaScore?.toFloat() ?: 0f)
                        }
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Magenta)
                ) {
                    Text("Improve my diet!")
                }
            }
        }
    }
}

/**
 * This function display a food category score as a progress bar and the dot indicator.
 * **/
@Composable
fun ProgressBarItem(category: String, score: Float, maxScore: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        // Store the width of the progress bar to place the dot
        var barWidth by remember { mutableFloatStateOf(0f) }
        // This is use to place the dot indicator accurately on the progress bar
        val density = LocalDensity.current

        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .onGloballyPositioned { coordinates ->
                    barWidth = coordinates.size.width.toFloat()
                }
        ) {
            LinearProgressIndicator(
                progress = { score / maxScore },
                modifier = Modifier
                    .fillMaxSize(),
                color = Color.Green,
                trackColor = Color.LightGray
            )

            // A dot indicator
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = with(density) { ((score / maxScore) * barWidth).toDp() })
                    .size(9.dp)
                    .background(Color.Black, shape = CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${String.format("%.1f", score)}/${String.format("%.1f", maxScore)}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

