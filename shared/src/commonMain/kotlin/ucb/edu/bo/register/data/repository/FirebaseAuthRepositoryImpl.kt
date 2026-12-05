package ucb.edu.bo.register.data.repository

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.auth
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class FirebaseAuthRepositoryImpl(
    private val auth: FirebaseAuth = Firebase.auth,
) : AuthRepository {

    override suspend fun login(
        email: Email,
        password: Password,
    ): Result<UserModel> = safeCall {
        val normalized = email.value.trim().lowercase()

        val result = auth.signInWithEmailAndPassword(
            normalized,
            password.value,
        )

        val user = requireNotNull(result.user)
        val userEmail = requireNotNull(user.email).trim().lowercase()

        UserModel(
            id = userEmail,
            email = userEmail,
            token = "",
        )
    }

    override suspend fun register(
        email: Email,
        password: Password,
    ): Result<UserModel> = safeCall {
        val normalized = email.value.trim().lowercase()

        val result = auth.createUserWithEmailAndPassword(
            normalized,
            password.value,
        )

        val user = requireNotNull(result.user)
        val userEmail = requireNotNull(user.email).trim().lowercase()

        UserModel(
            id = userEmail,
            email = userEmail,
            token = "",
        )
    }

    override suspend fun logout(): Result<Unit> = safeCall {
        auth.signOut()
    }
}
