package com.chesterman.nutritrack.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chesterman.nutritrack.NutriTrackApp
import com.chesterman.nutritrack.ui.auth.LoginScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = NutriTrackApp::class)
class LoginScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun continueWithoutCredentialsShowsValidationError() {
        rule.setContent { LoginScreen(onRegister = {}, onLoggedIn = {}) }
        rule.onNodeWithText("Continue").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Select your ID and enter your password.").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
