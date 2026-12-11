package com.chesterman.nutritrack.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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

    @Test fun wrongPasswordShowsIncorrectCredentials() {
        rule.setContent { LoginScreen(onRegister = {}, onLoggedIn = {}) }
        rule.onNodeWithText("My ID").performClick()
        // The ID list fills in once the bundled CSV has been seeded into Room.
        rule.waitUntil(15_000) { rule.onAllNodesWithText("1").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("1").performClick()
        rule.onNodeWithText("Password").performTextInput("not-the-password")
        rule.onNodeWithText("Continue").performClick()
        rule.waitUntil(15_000) {
            rule.onAllNodesWithText("Incorrect ID or password.").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
