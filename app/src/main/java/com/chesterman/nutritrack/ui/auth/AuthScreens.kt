package com.chesterman.nutritrack.ui.auth

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.chesterman.nutritrack.AppContainer
import com.chesterman.nutritrack.R
import com.chesterman.nutritrack.SeedState
import com.chesterman.nutritrack.data.attempt
import com.chesterman.nutritrack.ui.DetailScaffold
import com.chesterman.nutritrack.ui.Dropdown
import com.chesterman.nutritrack.ui.ErrorText
import com.chesterman.nutritrack.ui.Page
import com.chesterman.nutritrack.ui.PasswordField
import com.chesterman.nutritrack.ui.SectionCard
import com.chesterman.nutritrack.ui.appViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [needsQuestionnaire] is non-null once login/claim succeeded: true when the questionnaire is still to do. */
data class AuthState(val busy: Boolean = false, val error: String? = null, val needsQuestionnaire: Boolean? = null)

class AuthViewModel(private val c: AppContainer) : ViewModel() {
    val seedState = c.seedState
    val userIds = c.accounts.userIds.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow(AuthState())
    val state = _state.asStateFlow()

    fun login(userId: String?, password: String) = submit {
        require(userId != null && password.isNotEmpty()) { "Select your ID and enter your password." }
        c.accounts.login(userId, password).getOrThrow()
        c.questionnaires.get(userId) == null
    }

    fun claim(userId: String?, phone: String, name: String, password: String, confirm: String) = submit {
        require(userId != null && phone.isNotBlank() && name.isNotBlank() && password.isNotEmpty()) { "Please fill in every field." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        require(password == confirm) { "Passwords don't match." }
        c.accounts.claim(userId, phone, name, password).getOrThrow()
        true
    }

    /** The result lands in [state] (not a callback) so it survives rotation while the request runs. */
    private fun submit(action: suspend () -> Boolean) {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.value = AuthState(busy = true)
            attempt { action() }
                .onSuccess { _state.value = AuthState(needsQuestionnaire = it) }
                .onFailure { _state.value = AuthState(error = it.message) }
        }
    }
}

private const val CLINIC_URL = "https://www.monash.edu/medicine/scs/nutrition/clinics/nutrition"

@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    val vm = appViewModel { AuthViewModel(it) }
    val seedState by vm.seedState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    BoxWithConstraints(Modifier.fillMaxSize()) {
    Column(
        // Scrolls in landscape / large fonts; min height keeps it centred otherwise.
        modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Image(painterResource(R.drawable.logo), contentDescription = null, modifier = Modifier.size(112.dp))
        Text("NutriTrack", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(
            "See how your eating habits measure up, and get small, practical tips to improve them.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "NutriTrack gives general dietary insights and is not a substitute for professional medical advice.",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = { uriHandler.openUri(CLINIC_URL) }, contentPadding = PaddingValues(0.dp)) {
                Text("Visit the Monash Nutrition Clinic")
            }
        }
        Spacer(Modifier.height(8.dp))
        when (seedState) {
            SeedState.READY -> Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Get started") }
            SeedState.LOADING -> {
                CircularProgressIndicator()
                Text("Setting up for first use…", style = MaterialTheme.typography.bodyMedium)
            }
            SeedState.FAILED -> ErrorText("Couldn't load the patient data. Reinstall the app or contact your clinician.")
        }
    }
    }
}

@Composable
fun LoginScreen(onRegister: () -> Unit, onLoggedIn: (needsQuestionnaire: Boolean) -> Unit) {
    val vm = appViewModel { AuthViewModel(it) }
    val ids by vm.userIds.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    var userId by rememberSaveable { mutableStateOf<String?>(null) }
    var password by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.needsQuestionnaire) { state.needsQuestionnaire?.let(onLoggedIn) }

    Page(title = "Log in") {
        Text("Pick the ID your clinician gave you.", style = MaterialTheme.typography.bodyMedium)
        Dropdown("My ID", ids, userId) { userId = it }
        PasswordField(password, { password = it }, "Password")
        ErrorText(state.error)
        Button(
            onClick = { vm.login(userId, password) },
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(if (state.busy) "Logging in…" else "Continue") }
        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("First visit? Claim your account")
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegistered: () -> Unit) {
    val vm = appViewModel { AuthViewModel(it) }
    val ids by vm.userIds.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    var userId by rememberSaveable { mutableStateOf<String?>(null) }
    var phone by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(state.needsQuestionnaire) { if (state.needsQuestionnaire != null) onRegistered() }

    DetailScaffold("Claim your account", onBack) {
        Text(
            "Confirm it's you with the phone number your clinician has on file, then choose a password.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Dropdown("My ID", ids, userId) { userId = it }
        OutlinedTextField(
            value = phone, onValueChange = { phone = it }, label = { Text("Phone number") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = name, onValueChange = { name = it }, label = { Text("Your name") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        PasswordField(password, { password = it }, "Password")
        PasswordField(confirm, { confirm = it }, "Confirm password")
        ErrorText(state.error)
        Button(
            onClick = { vm.claim(userId, phone, name, password, confirm) },
            enabled = !state.busy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text(if (state.busy) "Saving…" else "Claim account") }
    }
}
