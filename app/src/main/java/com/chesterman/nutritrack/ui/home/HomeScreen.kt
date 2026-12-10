package com.chesterman.nutritrack.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.chesterman.nutritrack.AppContainer
import com.chesterman.nutritrack.R
import com.chesterman.nutritrack.data.Patient
import com.chesterman.nutritrack.ui.Page
import com.chesterman.nutritrack.ui.ScoreRing
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** The logged-in patient, kept up to date from the database. Shared by Home, Insights and Settings. */
class ProfileViewModel(private val c: AppContainer) : ViewModel() {
    @OptIn(ExperimentalCoroutinesApi::class)
    val patient: StateFlow<Patient?> = c.accounts.currentUserId
        .flatMapLatest { id -> if (id == null) flowOf(null) else c.patients.observe(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun logout() = c.accounts.logout()
}

@Composable
fun HomeScreen(onEditQuestionnaire: () -> Unit, onSeeBreakdown: () -> Unit) {
    val vm = appViewModel { ProfileViewModel(it) }
    val patient by vm.patient.collectAsStateWithLifecycle()

    Page(title = null) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Welcome back", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    patient?.name?.ifBlank { null } ?: "there",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            IconButton(onClick = onEditQuestionnaire) {
                Icon(Icons.Default.Edit, contentDescription = "Edit questionnaire")
            }
        }

        SectionCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Your food quality score", style = MaterialTheme.typography.titleMedium)
                ScoreRing(patient?.totalScore ?: 0.0)
                FilledTonalButton(onClick = onSeeBreakdown) { Text("See the breakdown") }
            }
        }

        SectionCard(title = "What is the food quality score?") {
            Image(
                painterResource(R.drawable.balanced_diet),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(160.dp),
            )
            Text(
                "It's a snapshot of how well your eating pattern lines up with the Australian dietary guidelines " +
                    "(the HEIFA index). It shows what you're already doing well and where there's room to improve.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
