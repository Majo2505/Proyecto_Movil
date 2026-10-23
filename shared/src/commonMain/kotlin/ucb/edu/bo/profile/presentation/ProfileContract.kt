package ucb.edu.bo.profile.presentation

data class ProfileState(
    val email: String? = null,
    val isLoading: Boolean = false,
)

sealed interface ProfileEvent {
    data object OnLogoutClick : ProfileEvent
}

sealed interface ProfileEffect {
    data object NavigateToLogin : ProfileEffect
}