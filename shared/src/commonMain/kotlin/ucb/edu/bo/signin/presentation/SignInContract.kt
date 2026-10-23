package ucb.edu.bo.signin.presentation

data class SignInState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed interface SignInEvent {
    data class OnEmailChange(val email: String) : SignInEvent

    data class OnPasswordChange(val password: String) : SignInEvent

    data object OnSubmit : SignInEvent
}

sealed interface SignInEffect {
    data object NavigateToHome : SignInEffect
}