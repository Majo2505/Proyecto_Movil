package ucb.edu.bo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.core.designsystem.ThemeController
import ucb.edu.bo.core.localization.LanguageController
import ucb.edu.bo.core.localization.LocalAppLocale
import ucb.edu.bo.core.navigation.AppNavHost

@Composable
@Preview
fun App() {
    val themeController = koinInject<ThemeController>()
    val mode by themeController.mode.collectAsState()
    val languageController = koinInject<LanguageController>()
    val language by languageController.language.collectAsState()
    val syncAll = koinInject<SyncAllUseCase>()
    LaunchedEffect(Unit) { syncAll() }
    CompositionLocalProvider(LocalAppLocale provides language.tag) {
        BreakUTheme(mode) {
            AppNavHost()
        }
    }
}