package com.chesterman.nutritrack.ui

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chesterman.nutritrack.NutriTrackApp
import com.chesterman.nutritrack.ui.auth.LoginScreen
import com.chesterman.nutritrack.ui.auth.RegisterScreen
import com.chesterman.nutritrack.ui.auth.WelcomeScreen
import com.chesterman.nutritrack.ui.clinician.ClinicianDashboardScreen
import com.chesterman.nutritrack.ui.clinician.ClinicianLoginScreen
import com.chesterman.nutritrack.ui.coach.CoachScreen
import com.chesterman.nutritrack.ui.home.HomeScreen
import com.chesterman.nutritrack.ui.insights.InsightsScreen
import com.chesterman.nutritrack.ui.questionnaire.QuestionnaireScreen
import com.chesterman.nutritrack.ui.settings.SettingsScreen

private object Route {
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val QUESTIONNAIRE = "questionnaire"
    const val HOME = "home"
    const val INSIGHTS = "insights"
    const val COACH = "coach"
    const val SETTINGS = "settings"
    const val CLINICIAN_LOGIN = "clinician/login"
    const val CLINICIAN = "clinician"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Route.HOME, "Home", Icons.Default.Home),
    Tab(Route.INSIGHTS, "Insights", Icons.AutoMirrored.Filled.List),
    Tab(Route.COACH, "NutriCoach", Icons.Default.Face),
    Tab(Route.SETTINGS, "Settings", Icons.Default.Settings),
)

/**
 * Clears the whole back stack and makes [route] the new root (after login/logout). Also drops each
 * tab's saved state, so one user's screens (e.g. their last AI tip) never reappear for the next user.
 */
private fun NavController.resetTo(route: String) {
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
    tabs.forEach { clearBackStack(it.route) }
}

private fun NavController.switchTab(route: String) = navigate(route) {
    popUpTo(Route.HOME) { saveState = true } // Home is always the root once logged in
    launchSingleTop = true
    restoreState = true
}

@Composable
fun NutriTrackNavHost(loggedIn: Boolean) {
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route

    // A user who quit before finishing the questionnaire is sent back to it on the next launch.
    if (loggedIn) {
        val container = (LocalContext.current.applicationContext as NutriTrackApp).container
        LaunchedEffect(Unit) {
            val id = container.accounts.currentUserId.value ?: return@LaunchedEffect
            if (container.questionnaires.get(id) == null) nav.resetTo(Route.QUESTIONNAIRE)
        }
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = { nav.switchTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (loggedIn) Route.HOME else Route.WELCOME,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Route.WELCOME) { WelcomeScreen(onStart = { nav.navigate(Route.LOGIN) }) }
            composable(Route.LOGIN) {
                LoginScreen(
                    onRegister = { nav.navigate(Route.REGISTER) },
                    onLoggedIn = { needsQuestionnaire -> nav.resetTo(if (needsQuestionnaire) Route.QUESTIONNAIRE else Route.HOME) },
                )
            }
            composable(Route.REGISTER) {
                RegisterScreen(onBack = { nav.popBackStack() }, onRegistered = { nav.resetTo(Route.QUESTIONNAIRE) })
            }
            composable(Route.QUESTIONNAIRE) {
                // First-time fill-in is the root of the stack, so there's nothing to go back to.
                val canGoBack = nav.previousBackStackEntry != null
                QuestionnaireScreen(
                    onBack = if (canGoBack) ({ nav.popBackStack() }) else null,
                    onSaved = { if (canGoBack) nav.popBackStack() else nav.resetTo(Route.HOME) },
                )
            }
            composable(Route.HOME) {
                HomeScreen(
                    onEditQuestionnaire = { nav.navigate(Route.QUESTIONNAIRE) },
                    onSeeBreakdown = { nav.switchTab(Route.INSIGHTS) },
                )
            }
            composable(Route.INSIGHTS) { InsightsScreen(onImprove = { nav.switchTab(Route.COACH) }) }
            composable(Route.COACH) { CoachScreen() }
            composable(Route.SETTINGS) {
                SettingsScreen(
                    onEditQuestionnaire = { nav.navigate(Route.QUESTIONNAIRE) },
                    onLoggedOut = { nav.resetTo(Route.WELCOME) },
                    onClinician = { nav.navigate(Route.CLINICIAN_LOGIN) },
                )
            }
            composable(Route.CLINICIAN_LOGIN) {
                ClinicianLoginScreen(
                    onBack = { nav.popBackStack() },
                    onSuccess = { nav.navigate(Route.CLINICIAN) { popUpTo(Route.CLINICIAN_LOGIN) { inclusive = true } } },
                )
            }
            composable(Route.CLINICIAN) { ClinicianDashboardScreen(onBack = { nav.popBackStack() }) }
        }
    }
}
