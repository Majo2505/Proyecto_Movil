package ucb.edu.bo.profile.presentation

import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.localization.AppLanguage

data class ProfileState(
    val email: String? = null,
    val userId: String? = null,
    val isLoading: Boolean = false,
    val themeMode: DsThemeMode = DsThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val notificationsEnabled: Boolean = false,
    val isUpdatingNotifications: Boolean = false,
    val notificationsMessage: String? = null,
)

sealed interface ProfileEvent {
    data object OnLogoutClick : ProfileEvent

    data class OnThemeSelected(val mode: DsThemeMode) : ProfileEvent

    data class OnLanguageSelected(val language: AppLanguage) : ProfileEvent

    data class OnNotificationsToggle(val enabled: Boolean) : ProfileEvent

    data object OnScheduleClick : ProfileEvent
}

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect

    data object NavigateToSchedule : ProfileEffect
}