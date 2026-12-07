package ucb.edu.bo.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.AnnotatedString
import kotlin.test.assertEquals
import org.junit.Test
import ucb.edu.bo.signin.presentation.LoginContent
import ucb.edu.bo.signin.presentation.SignInEvent
import ucb.edu.bo.signin.presentation.SignInState

class LoginContentTest : ComposeContentTest() {

    private val events = mutableListOf<SignInEvent>()

    @Test
    fun showsErrorAndSubmitButtonEmitsOnSubmit() {
        val state = SignInState(
            email = "ana@ucb.edu.bo",
            password = "secreto1",
            error = "Correo o contraseña incorrectos",
        )
        setAppContent { LoginContent(state = state, onEvent = events::add) }

        compose.onNodeWithTag("login_error")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Correo o contraseña incorrectos")
        compose.onNodeWithTag("login_submit").performScrollTo().performClick()

        compose.runOnIdle { assertEquals(listOf<SignInEvent>(SignInEvent.OnSubmit), events) }
    }

    @Test
    fun eyeButtonTogglesPasswordVisibility() {
        val state = SignInState(email = "ana@ucb.edu.bo", password = "secreto1")
        setAppContent { LoginContent(state = state, onEvent = events::add) }

        assertPasswordShown("••••••••")

        compose.onNodeWithTag("login_toggle_password").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Ocultar contraseña", useUnmergedTree = true).assertExists()
        assertPasswordShown("secreto1")

        compose.onNodeWithTag("login_toggle_password").performClick()
        compose.onNodeWithContentDescription("Mostrar contraseña", useUnmergedTree = true).assertExists()
        assertPasswordShown("••••••••")
    }

    private fun assertPasswordShown(text: String) {
        compose.onNodeWithTag("login_password")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text)))
    }
}
