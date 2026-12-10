package com.chesterman.nutritrack.ui.clinician

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.chesterman.nutritrack.AppContainer
import com.chesterman.nutritrack.ui.DetailScaffold
import com.chesterman.nutritrack.ui.ErrorText
import com.chesterman.nutritrack.ui.PasswordField
import com.chesterman.nutritrack.ui.ScoreBar
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ponytail: client-side demo key from the original assignment, anyone with the APK can read it.
// A real clinician login needs a server that checks credentials.
private const val CLINICIAN_KEY = "dollar-entry-apples"

@Composable
fun ClinicianLoginScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    var key by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    DetailScaffold("Clinician login", onBack) {
        Text("Enter the clinician key to view aggregate patient data.", style = MaterialTheme.typography.bodyMedium)
        PasswordField(key, { key = it; error = null }, "Clinician key")
        ErrorText(error)
        Button(
            onClick = { if (key.trim() == CLINICIAN_KEY) onSuccess() else error = "That key isn't right." },
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Continue") }
    }
}

data class DashboardState(
    val averageMale: Double? = null,
    val averageFemale: Double? = null,
    val loadingPatterns: Boolean = false,
    val patterns: List<String> = emptyList(),
    val error: String? = null,
)

class ClinicianViewModel(private val c: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update {
                it.copy(averageMale = c.patients.averageTotalScore("Male"), averageFemale = c.patients.averageTotalScore("Female"))
            }
        }
    }

    fun findPatterns() {
        _state.update { it.copy(loadingPatterns = true, error = null) }
        viewModelScope.launch {
            val result = c.coach.findPatterns(c.patients.all())
            _state.update {
                it.copy(loadingPatterns = false, patterns = result.getOrDefault(it.patterns), error = result.exceptionOrNull()?.message)
            }
        }
    }
}

@Composable
fun ClinicianDashboardScreen(onBack: () -> Unit) {
    val vm = appViewModel { ClinicianViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()

    DetailScaffold("Clinician dashboard", onBack) {
        SectionCard(title = "Average food quality score") {
            state.averageMale?.let { ScoreBar("Male patients", it, 100.0) }
            state.averageFemale?.let { ScoreBar("Female patients", it, 100.0) }
            if (state.averageMale == null && state.averageFemale == null) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        }
        SectionCard(title = "AI data patterns") {
            Text("Only sex and scores are sent to the AI. No names or contact details.", style = MaterialTheme.typography.bodySmall)
            state.patterns.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            ErrorText(state.error)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = vm::findPatterns, enabled = !state.loadingPatterns) { Text("Find patterns") }
                if (state.loadingPatterns) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }
    }
}
