package ucb.edu.bo.signin.presentation

import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

data class SignInState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
) {
    val errorField: SignInField?
        get() = when {
            error == null -> null
            !Email(email.trim()).isValid() -> SignInField.EMAIL
            !Password(password).isValid() -> SignInField.PASSWORD
            else -> null
        }
}

enum class SignInField { EMAIL, PASSWORD }

sealed interface SignInEvent {
    data class OnEmailChange(val email: String) : SignInEvent

    data class OnPasswordChange(val password: String) : SignInEvent

    data object OnSubmit : SignInEvent
}

sealed interface SignInEffect {
    data object NavigateToHome : SignInEffect
}