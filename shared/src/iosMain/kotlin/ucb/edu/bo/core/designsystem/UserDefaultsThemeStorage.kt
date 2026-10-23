package ucb.edu.bo.core.designsystem

import platform.Foundation.NSUserDefaults

class UserDefaultsThemeStorage : ThemeStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun read(): String? = defaults.stringForKey(KEY_MODE)

    override fun save(value: String) {
        defaults.setObject(value, forKey = KEY_MODE)
    }

    private companion object {
        const val KEY_MODE = "theme_mode"
    }
}
