package ucb.edu.bo.core.designsystem

import android.content.Context

class SharedPreferencesThemeStorage(context: Context) : ThemeStorage {

    private val preferences = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(KEY_MODE, null)

    override fun save(value: String) {
        preferences.edit().putString(KEY_MODE, value).apply()
    }

    private companion object {
        const val FILE_NAME = "breaku_theme"
        const val KEY_MODE = "theme_mode"
    }
}
