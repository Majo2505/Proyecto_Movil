package ucb.edu.bo.core.localization

import platform.Foundation.NSUserDefaults

class UserDefaultsLanguageStorage : LanguageStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun read(): String? = defaults.stringForKey(KEY_LANGUAGE)

    override fun save(value: String) {
        defaults.setObject(value, forKey = KEY_LANGUAGE)
    }

    private companion object {
        const val KEY_LANGUAGE = "app_language"
    }
}