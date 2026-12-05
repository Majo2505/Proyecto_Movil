package ucb.edu.bo.signin.domain.model

enum class SignInError {
    INVALID_EMAIL,
    SHORT_PASSWORD,
    PASSWORD_MISMATCH,
    EMAIL_ALREADY_EXISTS,
    WEAK_PASSWORD,
    INVALID_CREDENTIALS,
    NO_CONNECTION,
    UNKNOWN,
}

class SignInException(
    val error: SignInError,
    cause: Throwable? = null,
) : IllegalArgumentException(error.name, cause)
