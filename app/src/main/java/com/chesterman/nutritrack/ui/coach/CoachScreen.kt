package com.chesterman.nutritrack.ui.coach

import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.chesterman.nutritrack.AppContainer
import com.chesterman.nutritrack.data.CoachTip
import com.chesterman.nutritrack.data.Fruit
import com.chesterman.nutritrack.data.HeifaCategory
import com.chesterman.nutritrack.data.OPTIMAL_FRUIT_SCORE
import com.chesterman.nutritrack.data.Patient
import com.chesterman.nutritrack.ui.ErrorText
import com.chesterman.nutritrack.ui.Page
import com.chesterman.nutritrack.ui.ScoreBar
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoachState(
    val fruitLoading: Boolean = false,
    val fruit: Fruit? = null,
    val fruitError: String? = null,
    val tipLoading: Boolean = false,
    val tip: String? = null,
    val tipError: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class CoachViewModel(private val c: AppContainer) : ViewModel() {
    private val userId = c.accounts.currentUserId

    val patient: StateFlow<Patient?> = c.accounts.currentPatient.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val history: StateFlow<List<CoachTip>> = userId
        .flatMapLatest { if (it == null) emptyFlow() else c.coach.tips(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow(CoachState())
    val state = _state.asStateFlow()

    fun searchFruit(name: String) {
        if (name.isBlank()) return
        _state.update { it.copy(fruitLoading = true, fruitError = null) }
        viewModelScope.launch {
            val result = c.coach.fruit(name)
            _state.update { it.copy(fruitLoading = false, fruit = result.getOrNull(), fruitError = result.exceptionOrNull()?.message) }
        }
    }

    fun newTip() {
        val p = patient.value ?: return
        _state.update { it.copy(tipLoading = true, tipError = null) }
        viewModelScope.launch {
            val result = c.coach.newTip(p)
            _state.update { it.copy(tipLoading = false, tip = result.getOrNull() ?: it.tip, tipError = result.exceptionOrNull()?.message) }
        }
    }

    fun clearHistory() {
        val id = userId.value ?: return
        viewModelScope.launch { c.coach.clearTips(id) }
    }
}

@Composable
fun CoachScreen() {
    val vm = appViewModel { CoachViewModel(it) }
    val patient by vm.patient.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var showHistory by remember { mutableStateOf(false) }
    val fruitScore = patient?.score(HeifaCategory.FRUIT) ?: 0.0

    Page(title = "NutriCoach") {
        SectionCard(title = "Your fruit intake") {
            ScoreBar("Fruit", fruitScore, HeifaCategory.FRUIT.max)
            Text(
                if (fruitScore >= OPTIMAL_FRUIT_SCORE) "You're eating plenty of fruit. Keep it up!"
                else "There's room for more fruit. Look one up below to see what it offers.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        SectionCard(title = "Look up a fruit") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Fruit name, e.g. banana") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { vm.searchFruit(query) }),
                trailingIcon = {
                    if (state.fruitLoading) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    else IconButton(onClick = { vm.searchFruit(query) }) { Icon(Icons.Default.Search, "Search") }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            ErrorText(state.fruitError)
            state.fruit?.let { FruitFacts(it) }
        }

        SectionCard(title = "AI coach") {
            when {
                state.tipLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    Text("Thinking of a tip…")
                }
                state.tip != null -> Text(state.tip!!, style = MaterialTheme.typography.bodyLarge, fontStyle = FontStyle.Italic)
                else -> Text("Get a personalised tip based on your scores.", style = MaterialTheme.typography.bodyMedium)
            }
            ErrorText(state.tipError)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = vm::newTip, enabled = !state.tipLoading && patient != null) { Text("New tip") }
                OutlinedButton(onClick = { showHistory = true }, enabled = history.isNotEmpty()) { Text("Past tips (${history.size})") }
            }
        }
    }

    if (showHistory) {
        AlertDialog(
            onDismissRequest = { showHistory = false },
            title = { Text("Past tips") },
            text = {
                LazyColumn(Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(history, key = { it.id }) { Text(it.text) }
                }
            },
            confirmButton = { TextButton(onClick = { showHistory = false }) { Text("Close") } },
            dismissButton = {
                TextButton(
                    onClick = { vm.clearHistory(); showHistory = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Delete all tips") }
            },
        )
    }
}

@Composable
private fun FruitFacts(fruit: Fruit) {
    val n = fruit.nutrition ?: return
    Column {
        Text(listOfNotNull(fruit.name, fruit.family?.let { "($it family)" }).joinToString(" ") + ", per 100 g", style = MaterialTheme.typography.titleSmall)
        listOf(
            "Calories" to "${n.calories} kcal",
            "Carbohydrates" to "${n.carbohydrates} g",
            "Sugar" to "${n.sugar} g",
            "Protein" to "${n.protein} g",
            "Fat" to "${n.fat} g",
        ).forEach { (label, value) ->
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().heightIn(min = 36.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(value, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
