package ucb.edu.bo.signin.data.repository

import kotlinx.coroutines.delay
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

/**
 * Autenticacion simulada: acepta cualquier correo y clave validos.
 * Esta aislada detras de AuthRepository para cambiarla por Firebase Auth o Firestore sin tocar domain ni presentation.
 */
class AuthRepositoryImpl : AuthRepository {
    override suspend fun login(email: Email, password: Password): Result<UserModel> = safeCall {
        delay(500)
        val normalized = email.value.trim().lowercase()
        // El id sale del correo: cada usuario es distinto (necesario para el push por usuario)
        UserModel(id = normalized, email = normalized, token = "fake-token")
    }

    override suspend fun logout(): Result<Unit> = safeCall {
        delay(100)
    }
}