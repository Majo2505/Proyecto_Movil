package ucb.edu.bo.core.localization

import android.content.Context

class SharedPreferencesLanguageStorage(context: Context) : LanguageStorage {

    private val preferences = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun read(): String? = preferences.getString(KEY_LANGUAGE, null)

    override fun save(value: String) {
        preferences.edit().putString(KEY_LANGUAGE, value).apply()
    }

    private companion object {
        const val FILE_NAME = "breaku_language"
        const val KEY_LANGUAGE = "app_language"
    }
}