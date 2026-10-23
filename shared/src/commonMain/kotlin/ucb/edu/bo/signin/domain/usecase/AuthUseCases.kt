package ucb.edu.bo.signin.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.repository.SessionRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class LoginUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(email: Email, password: Password): Result<UserModel> {
        if (!email.isValid()) return Result.failure(IllegalArgumentException("Correo inválido"))
        if (!password.isValid()) {
            return Result.failure(IllegalArgumentException("La contraseña debe tener al menos 6 caracteres"))
        }
        return authRepository.login(email, password).onSuccess { user -> sessionRepository.save(user) }
    }
}

class LogoutUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        val result = authRepository.logout()
        // La sesion local se borra aunque falle el cierre remoto
        sessionRepository.clear()
        return result
    }
}

class ObserveCurrentUserUseCase(private val sessionRepository: SessionRepository) {
    operator fun invoke(): StateFlow<UserModel?> = sessionRepository.currentUser
}