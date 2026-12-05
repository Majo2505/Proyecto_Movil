package ucb.edu.bo.register.domain

import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

enum class RegisterValidationError {
    INVALID_EMAIL,
    SHORT_PASSWORD,
    PASSWORD_MISMATCH,
}

fun validateRegistration(
    email: String,
    password: String,
    confirmPassword: String,
): RegisterValidationError? {
    val normalizedEmail = email.trim().lowercase()

    return when {
        normalizedEmail.any { it.isWhitespace() } ||
                !Email(normalizedEmail).isValid() ->
            RegisterValidationError.INVALID_EMAIL

        !Password(password).isValid() ->
            RegisterValidationError.SHORT_PASSWORD

        password != confirmPassword ->
            RegisterValidationError.PASSWORD_MISMATCH

        else -> null
    }
}
