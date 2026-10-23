package ucb.edu.bo.profile.presentation

import ucb.edu.bo.core.designsystem.DsThemeMode

data class ProfileState(
    val email: String? = null,
    val isLoading: Boolean = false,
    val themeMode: DsThemeMode = DsThemeMode.SYSTEM,
)

sealed interface ProfileEvent {
    data object OnLogoutClick : ProfileEvent

    data class OnThemeSelected(val mode: DsThemeMode) : ProfileEvent
}

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect
}