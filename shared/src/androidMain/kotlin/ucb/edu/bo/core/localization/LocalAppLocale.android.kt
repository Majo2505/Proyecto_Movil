package ucb.edu.bo.core.localization

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

actual object LocalAppLocale {
    @Composable
    actual infix fun provides(tag: String?): ProvidedValue<*> {
        val context = LocalContext.current
        val locale = if (tag == null) deviceLocale(context) else Locale.forLanguageTag(tag)
        Locale.setDefault(locale)

        val configuration = Configuration(LocalConfiguration.current)
        configuration.setLocale(locale)
        val resources = context.resources
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return LocalConfiguration.provides(configuration)
    }

    private fun deviceLocale(context: Context): Locale {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            val locales = manager.applicationLocales.takeUnless { it.isEmpty } ?: manager.systemLocales
            return locales[0]
        }
        return Resources.getSystem().configuration.locales[0]
    }
}
