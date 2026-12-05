package ucb.edu.bo.register.domain.usecase

import ucb.edu.bo.register.domain.RegisterValidationError
import ucb.edu.bo.register.domain.validateRegistration
import ucb.edu.bo.signin.domain.model.SignInError
import ucb.edu.bo.signin.domain.model.SignInException
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.repository.SessionRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class RegisterUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        confirmPassword: String,
    ): Result<UserModel> {
        val error = when (
            validateRegistration(email, password, confirmPassword)
        ) {
            RegisterValidationError.INVALID_EMAIL ->
                SignInError.INVALID_EMAIL

            RegisterValidationError.SHORT_PASSWORD ->
                SignInError.SHORT_PASSWORD

            RegisterValidationError.PASSWORD_MISMATCH ->
                SignInError.PASSWORD_MISMATCH

            null -> null
        }

        if (error != null) {
            return Result.failure(SignInException(error))
        }

        return authRepository.register(
            Email(email.trim().lowercase()),
            Password(password),
        ).onSuccess { user ->
            sessionRepository.save(user)
        }
    }
}
