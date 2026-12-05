package ucb.edu.bo.core.localization

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

actual object LocalAppLocale {
    private var systemLocale: Locale? = null

    @Composable
    actual infix fun provides(tag: String?): ProvidedValue<*> {
        if (systemLocale == null) systemLocale = Locale.getDefault()
        val locale = if (tag == null) systemLocale!! else Locale.forLanguageTag(tag)
        Locale.setDefault(locale)

        val configuration = Configuration(LocalConfiguration.current)
        configuration.setLocale(locale)
        val resources = LocalContext.current.resources
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return LocalConfiguration.provides(configuration)
    }
}