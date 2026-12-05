package ucb.edu.bo.core.localization

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageController(private val storage: LanguageStorage) {
    private val _language = MutableStateFlow(restore())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _language.value = language
        runCatching { storage.save(language.name) }
    }

    private fun restore(): AppLanguage {
        val saved = runCatching { storage.read() }.getOrNull()
        return AppLanguage.entries.firstOrNull { it.name == saved } ?: AppLanguage.SYSTEM
    }
}