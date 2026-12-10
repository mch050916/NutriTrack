@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.chesterman.nutritrack.ui.questionnaire

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.chesterman.nutritrack.AppContainer
import com.chesterman.nutritrack.data.Questionnaire
import com.chesterman.nutritrack.ui.DetailScaffold
import com.chesterman.nutritrack.ui.ErrorText
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime

data class QuestionnaireForm(
    val foods: Set<String> = emptySet(),
    val persona: String? = null,
    val biggestMeal: LocalTime = LocalTime.of(18, 0),
    val sleep: LocalTime = LocalTime.of(22, 30),
    val wake: LocalTime = LocalTime.of(7, 0),
    val error: String? = null,
    val saved: Boolean = false,
)

class QuestionnaireViewModel(private val c: AppContainer) : ViewModel() {
    /** Null until previous answers have loaded, so nothing the user edits can be overwritten by the load. */
    private val _form = MutableStateFlow<QuestionnaireForm?>(null)
    val form = _form.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = c.accounts.currentUserId.value?.let { c.questionnaires.get(it) }
            _form.value = saved?.let {
                QuestionnaireForm(it.foodCategories, it.persona, it.biggestMealTime, it.sleepTime, it.wakeTime)
            } ?: QuestionnaireForm()
        }
    }

    fun update(change: QuestionnaireForm.() -> QuestionnaireForm) = _form.update { it?.change()?.copy(error = null) }

    fun save() {
        val f = _form.value ?: return
        val userId = c.accounts.currentUserId.value ?: return
        if (f.persona == null) {
            _form.update { it?.copy(error = "Pick the persona that fits you best.") }
            return
        }
        viewModelScope.launch {
            c.questionnaires.save(Questionnaire(userId, f.foods, f.persona, f.biggestMeal, f.sleep, f.wake))
            _form.update { it?.copy(saved = true) }
        }
    }
}

@Composable
fun QuestionnaireScreen(onBack: (() -> Unit)?, onSaved: () -> Unit) {
    val vm = appViewModel { QuestionnaireViewModel(it) }
    val loaded by vm.form.collectAsStateWithLifecycle()
    val form = loaded
    LaunchedEffect(form?.saved) { if (form?.saved == true) onSaved() }

    DetailScaffold("About your eating", onBack) {
        if (form == null) {
            CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            return@DetailScaffold
        }
        SectionCard(title = "Which of these do you eat?") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                foodCategories.forEach { food ->
                    val selected = food in form.foods
                    FilterChip(
                        selected = selected,
                        onClick = { vm.update { copy(foods = if (selected) foods - food else foods + food) } },
                        label = { Text(food) },
                    )
                }
            }
        }

        SectionCard(title = "Which persona sounds most like you?") {
            Text("Tap one to read about it.", style = MaterialTheme.typography.bodySmall)
            PersonaPicker(selected = form.persona, onSelect = { vm.update { copy(persona = it) } })
        }

        SectionCard(title = "Your daily rhythm") {
            TimeRow("Biggest meal of the day", form.biggestMeal) { vm.update { copy(biggestMeal = it) } }
            TimeRow("Usual bedtime", form.sleep) { vm.update { copy(sleep = it) } }
            TimeRow("Usual wake-up time", form.wake) { vm.update { copy(wake = it) } }
        }

        ErrorText(form.error)
        Button(onClick = vm::save, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Save") }
    }
}

@Composable
private fun PersonaPicker(selected: String?, onSelect: (String) -> Unit) {
    var showing by remember { mutableStateOf<Persona?>(null) }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(personas) { persona ->
            val isSelected = persona.name == selected
            OutlinedCard(
                onClick = { showing = persona },
                border = BorderStroke(
                    if (isSelected) 2.dp else 1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.widthIn(min = 112.dp, max = 176.dp).heightIn(min = 136.dp).semantics { this.selected = isSelected },
            ) {
                Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(persona.image), contentDescription = null, modifier = Modifier.size(72.dp).clip(CircleShape))
                    Text(persona.name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }

    showing?.let { persona ->
        AlertDialog(
            onDismissRequest = { showing = null },
            icon = { Image(painterResource(persona.image), contentDescription = null, modifier = Modifier.size(96.dp).clip(CircleShape)) },
            title = { Text(persona.name) },
            text = { Text(persona.description, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { Button(onClick = { onSelect(persona.name); showing = null }) { Text("That's me") } },
            dismissButton = { TextButton(onClick = { showing = null }) { Text("Back") } },
        )
    }
}

@Composable
private fun TimeRow(label: String, time: LocalTime, onChange: (LocalTime) -> Unit) {
    var picking by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { picking = true }, modifier = Modifier.semantics { contentDescription = "$label, $time" }) { Text(time.toString()) }
    }
    if (picking) {
        val state = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { picking = false },
            text = { TimePicker(state) },
            confirmButton = { Button(onClick = { onChange(LocalTime.of(state.hour, state.minute)); picking = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } },
        )
    }
}
