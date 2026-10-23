package ucb.edu.bo.core.session

import platform.Foundation.NSUserDefaults

class UserDefaultsSessionStorage : SessionStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override fun save(userId: String, email: String) {
        defaults.setObject(userId, forKey = KEY_USER_ID)
        defaults.setObject(email, forKey = KEY_EMAIL)
    }

    override fun read(): StoredSession? {
        val userId = defaults.stringForKey(KEY_USER_ID) ?: return null
        val email = defaults.stringForKey(KEY_EMAIL) ?: return null
        return StoredSession(userId, email)
    }

    override fun clear() {
        defaults.removeObjectForKey(KEY_USER_ID)
        defaults.removeObjectForKey(KEY_EMAIL)
        defaults.removeObjectForKey(KEY_PUSH_TOKEN)
    }

    override fun savePushToken(token: String?) {
        if (token == null) {
            defaults.removeObjectForKey(KEY_PUSH_TOKEN)
        } else {
            defaults.setObject(token, forKey = KEY_PUSH_TOKEN)
        }
    }

    override fun readPushToken(): String? = defaults.stringForKey(KEY_PUSH_TOKEN)

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_PUSH_TOKEN = "push_token"
    }
}
