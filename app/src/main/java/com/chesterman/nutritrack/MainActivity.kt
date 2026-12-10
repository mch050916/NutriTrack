package com.chesterman.nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.chesterman.nutritrack.ui.NutriTrackNavHost
import com.chesterman.nutritrack.ui.theme.NutriTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val loggedIn = (application as NutriTrackApp).container.accounts.currentUserId.value != null
        setContent {
            NutriTrackTheme { NutriTrackNavHost(loggedIn) }
        }
    }
}
