package com.fit2081.nutritrack

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fit2081.nutritrack.ui.theme.NutriTrackTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

//GENAI_API_KEY=AIzaSyA9FFc1kLF1kz4FXBQpE_9D351s26DeTrQ
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val authViewModel = ViewModelProvider(this, AuthViewModelFactory(application))[AuthViewModel::class.java]
        if (authViewModel.checkLoggedInStatus()) {
            // if user is logged in, go directly to HomeScreen
            val intent = Intent(this, HomeScreen::class.java)
            startActivity(intent)
            finish()
        } else {
            // if user is not logged in, go to WelcomeScreen
            setContent {
                NutriTrackTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        WelcomeScreen(context = this, authViewModel = authViewModel)
                    }
                }
            }
        }
    }
}

/**
 * This is the welcome screen to introduce the app and the disclaimer
 * **/
@Composable
fun WelcomeScreen(context: Context, authViewModel: AuthViewModel) {
    val isLoading by authViewModel.dataLoadingStatus.observeAsState(initial = false)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo), // The logo of the app.
                contentDescription = "NutriTrack Logo",
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // The name of the app.
            Text(
                text = "NutriTrack",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // The disclaimer.
            Text(
                text = "Disclaimer: This app provides dietary insights and is not a substitute for professional medical advice.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Visit Monash Nutrition Clinic", style = MaterialTheme.typography.bodyMedium) //The external link to Monash Nutrition Clinic(not clickable).

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Setting up app for first use... Please wait.")
            } else {
            Button(onClick = {
                val intent = Intent(context, LoginScreen::class.java)
                context.startActivity(intent)
            }) {
                Text("Login")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Man Cheuk Hin Chester (33413126)") //Student name + ID.
        }
    }
}

class AuthViewModelFactory(private val application: android.app.Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
