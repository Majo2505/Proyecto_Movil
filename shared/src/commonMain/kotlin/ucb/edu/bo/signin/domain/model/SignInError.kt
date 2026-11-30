package ucb.edu.bo.signin.domain.model

enum class SignInError { INVALID_EMAIL, SHORT_PASSWORD }

class SignInException(val error: SignInError) : IllegalArgumentException(error.name)
