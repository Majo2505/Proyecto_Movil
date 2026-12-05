
package ucb.edu.bo.signin.data.repository

import kotlinx.coroutines.delay
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class AuthRepositoryImpl : AuthRepository {

    override suspend fun login(
        email: Email,
        password: Password,
    ): Result<UserModel> = safeCall {
        delay(500)
        val normalized = email.value.trim().lowercase()
        UserModel(
            id = normalized,
            email = normalized,
            token = "fake-token",
        )
    }

    override suspend fun register(
        email: Email,
        password: Password,
    ): Result<UserModel> =
        Result.failure(
            UnsupportedOperationException("Registration requires Firebase Auth")
        )

    override suspend fun logout(): Result<Unit> = safeCall {
        delay(100)
    }
}
