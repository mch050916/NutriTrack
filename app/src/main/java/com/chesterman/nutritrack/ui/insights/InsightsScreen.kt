package com.chesterman.nutritrack.ui.insights

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chesterman.nutritrack.data.HeifaCategory
import com.chesterman.nutritrack.ui.Page
import com.chesterman.nutritrack.ui.ScoreBar
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import com.chesterman.nutritrack.ui.home.ProfileViewModel

@Composable
fun InsightsScreen(onImprove: () -> Unit) {
    val vm = appViewModel { ProfileViewModel(it) }
    val patient by vm.patient.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val total = patient?.totalScore ?: 0.0

    Page(title = "Insights") {
        SectionCard(title = "Total") {
            ScoreBar("Food quality score", total, 100.0)
        }
        SectionCard(title = "By food group") {
            HeifaCategory.entries.forEach { ScoreBar(it.label, patient?.score(it) ?: 0.0, it.max) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, "My NutriTrack food quality score is %.1f/100!".format(total))
                    context.startActivity(Intent.createChooser(send, "Share your score"))
                },
                modifier = Modifier.weight(1f),
            ) { Text("Share") }
            Button(onClick = onImprove, modifier = Modifier.weight(1f)) { Text("Improve my diet") }
        }
    }
}
