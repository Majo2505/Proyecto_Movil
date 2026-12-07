package ucb.edu.bo.signin.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun LightStatusBarIcons(darkIconsOnExit: Boolean) {
    val view = LocalView.current

    DisposableEffect(view, darkIconsOnExit) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val keepLight = ViewTreeObserver.OnPreDrawListener {
            if (controller?.isAppearanceLightStatusBars == true) {
                controller.isAppearanceLightStatusBars = false
            }
            true
        }
        controller?.isAppearanceLightStatusBars = false
        view.viewTreeObserver.addOnPreDrawListener(keepLight)

        onDispose {
            view.viewTreeObserver.removeOnPreDrawListener(keepLight)
            controller?.isAppearanceLightStatusBars = darkIconsOnExit
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
