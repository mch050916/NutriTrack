package com.chesterman.nutritrack.ui.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chesterman.nutritrack.ui.Page
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import com.chesterman.nutritrack.ui.home.ProfileViewModel

@Composable
fun SettingsScreen(onEditQuestionnaire: () -> Unit, onLoggedOut: () -> Unit, onClinician: () -> Unit) {
    val vm = appViewModel { ProfileViewModel(it) }
    val patient by vm.patient.collectAsStateWithLifecycle()
    val rowColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Page(title = "Settings") {
        SectionCard(title = "Account") {
            ListItem(headlineContent = { Text(patient?.name ?: "-") }, overlineContent = { Text("Name") }, colors = rowColors)
            HorizontalDivider()
            ListItem(headlineContent = { Text(patient?.phoneNumber ?: "-") }, overlineContent = { Text("Phone") }, colors = rowColors)
            HorizontalDivider()
            ListItem(headlineContent = { Text(patient?.userId ?: "-") }, overlineContent = { Text("User ID") }, colors = rowColors)
        }
        OutlinedButton(onClick = onEditQuestionnaire, modifier = Modifier.fillMaxWidth()) { Text("Edit my questionnaire") }
        OutlinedButton(onClick = onClinician, modifier = Modifier.fillMaxWidth()) { Text("Clinician dashboard") }
        TextButton(
            onClick = { vm.logout(); onLoggedOut() },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Log out") }
    }
}
