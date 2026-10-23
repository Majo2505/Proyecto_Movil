package ucb.edu.bo.core.session

import android.content.Context

class SharedPreferencesSessionStorage(context: Context) : SessionStorage {

    private val preferences = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun save(userId: String, email: String) {
        preferences.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    override fun read(): StoredSession? {
        val userId = preferences.getString(KEY_USER_ID, null) ?: return null
        val email = preferences.getString(KEY_EMAIL, null) ?: return null
        return StoredSession(userId, email)
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }

    override fun savePushToken(token: String?) {
        preferences.edit().putString(KEY_PUSH_TOKEN, token).apply()
    }

    override fun readPushToken(): String? = preferences.getString(KEY_PUSH_TOKEN, null)

    private companion object {
        const val FILE_NAME = "breaku_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_PUSH_TOKEN = "push_token"
    }
}
