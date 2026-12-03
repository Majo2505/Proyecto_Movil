package ucb.edu.bo

import android.Manifest
import android.graphics.Color
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import org.koin.android.ext.android.inject
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.designsystem.ThemeController
import ucb.edu.bo.core.designsystem.resolveThemeMode
import ucb.edu.bo.push.NotificationHelper
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import ucb.edu.bo.signin.domain.repository.SessionRepository
class MainActivity : ComponentActivity() {

    private val themeController: ThemeController by inject()
    private val sessionRepository: SessionRepository by inject()
    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        val splashScreen = installSplashScreen()

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        var sessionReady = false

        splashScreen.setKeepOnScreenCondition {
            !sessionReady
        }

        sessionRepository.currentUser.value
        sessionReady = true

        splashScreen.setOnExitAnimationListener { provider ->
            provider.view.animate()
                .alpha(0f)
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(350L)
                .withEndAction {
                    provider.remove()
                }
                .start()
        }


        NotificationHelper.crearCanal(this)
        pedirPermisoNotificaciones()

        setContent {
            val mode by themeController.mode.collectAsState()
            val dark = resolveThemeMode(mode, systemInDarkTheme()) != DsThemeMode.LIGHT
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            Layout(
                content = { App() },
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            ) { measurables, constraints ->
                val placeables = measurables.map { it.measure(constraints) }
                layout(constraints.maxWidth, constraints.maxHeight) {
                    placeables.forEach { it.place(0, 0) }
                }
            }
        }
    }

    private fun systemInDarkTheme(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
