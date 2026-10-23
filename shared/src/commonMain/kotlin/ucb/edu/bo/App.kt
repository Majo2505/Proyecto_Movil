package ucb.edu.bo

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.navigation.AppNavHost

@Composable
@Preview
fun App() {
    BreakUTheme {
        AppNavHost()
    }
}
