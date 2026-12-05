package ucb.edu.bo.core.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import platform.Foundation.NSUserDefaults

actual object LocalAppLocale {
    private const val LANGUAGES_KEY = "AppleLanguages"

    @Composable
    actual infix fun provides(tag: String?): ProvidedValue<*> {
        val defaults = NSUserDefaults.standardUserDefaults
        if (tag == null) {
            defaults.removeObjectForKey(LANGUAGES_KEY)
        } else {
            defaults.setObject(listOf(tag), forKey = LANGUAGES_KEY)
        }
        return LocalLayoutDirection.provides(LocalLayoutDirection.current)
    }
}