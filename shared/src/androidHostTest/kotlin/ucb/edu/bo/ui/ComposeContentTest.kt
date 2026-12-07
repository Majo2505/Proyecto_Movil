package ucb.edu.bo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.localization.LocalAppLocale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "es-rBO-w411dp-h891dp-xhdpi")
abstract class ComposeContentTest {

    @get:Rule
    val compose = createComposeRule()

    protected fun setAppContent(content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalAppLocale provides "es") {
                BreakUTheme(DsThemeMode.LIGHT, content)
            }
        }
    }
}
