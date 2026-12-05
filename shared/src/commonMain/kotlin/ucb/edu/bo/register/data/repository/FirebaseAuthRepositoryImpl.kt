
package ucb.edu.bo.register.data.repository

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseNetworkException
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.FirebaseAuthInvalidCredentialsException
import dev.gitlive.firebase.auth.FirebaseAuthInvalidUserException
import dev.gitlive.firebase.auth.FirebaseAuthUserCollisionException
import dev.gitlive.firebase.auth.FirebaseAuthWeakPasswordException
import dev.gitlive.firebase.auth.auth
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.signin.domain.model.SignInError
import ucb.edu.bo.signin.domain.model.SignInException
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class FirebaseAuthRepositoryImpl(
    private val auth: FirebaseAuth = Firebase.auth,
) : AuthRepository {
    fun currentUser(): UserModel? {
        val email = auth.currentUser?.email
            ?.trim()
            ?.lowercase()
            ?: return null

        return UserModel(
            id = email,
            email = email,
            token = "",
        )
    }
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
    }.mapAuthError()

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
    }.mapAuthError(isRegistration = true)

    override suspend fun logout(): Result<Unit> = safeCall {
        auth.signOut()
    }.mapAuthError()

    private fun <T> Result<T>.mapAuthError(
        isRegistration: Boolean = false,
    ): Result<T> = recoverCatching { exception ->
        val error = when (exception) {
            is FirebaseAuthUserCollisionException ->
                SignInError.EMAIL_ALREADY_EXISTS

            is FirebaseAuthWeakPasswordException ->
                SignInError.WEAK_PASSWORD

            is FirebaseAuthInvalidCredentialsException ->
                if (isRegistration) SignInError.INVALID_EMAIL
                else SignInError.INVALID_CREDENTIALS

            is FirebaseAuthInvalidUserException ->
                SignInError.INVALID_CREDENTIALS

            is FirebaseNetworkException ->
                SignInError.NO_CONNECTION

            else -> SignInError.UNKNOWN
        }

        throw SignInException(error, exception)
    }
}
