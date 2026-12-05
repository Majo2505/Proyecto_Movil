package ucb.edu.bo.register.presentation

data class RegisterState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed interface RegisterEvent {
    data class OnEmailChange(val email: String) : RegisterEvent

    data class OnPasswordChange(val password: String) : RegisterEvent

    data class OnConfirmPasswordChange(
        val confirmPassword: String,
    ) : RegisterEvent

    data object OnSubmit : RegisterEvent
}

sealed interface RegisterEffect {
    data object NavigateToHome : RegisterEffect
}
