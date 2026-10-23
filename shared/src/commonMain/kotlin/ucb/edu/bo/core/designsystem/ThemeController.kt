package ucb.edu.bo.core.designsystem

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeController(private val storage: ThemeStorage) {
    private val _mode = MutableStateFlow(restore())
    val mode: StateFlow<DsThemeMode> = _mode.asStateFlow()

    fun setMode(mode: DsThemeMode) {
        _mode.value = mode
        runCatching { storage.save(mode.name) }
    }

    private fun restore(): DsThemeMode {
        val saved = runCatching { storage.read() }.getOrNull()
        return DsThemeMode.entries.firstOrNull { it.name == saved } ?: DsThemeMode.SYSTEM
    }
}
