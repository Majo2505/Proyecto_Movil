package ucb.edu.bo.register

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import ucb.edu.bo.register.domain.usecase.RegisterUseCase
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.SignInError
import ucb.edu.bo.signin.domain.model.SignInException
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password
import ucb.edu.bo.testing.FakeSessionStorage

private class FakeAuthRepository(
    private val failure: SignInError? = null,
) : AuthRepository {

    var registerCalls = 0

    override suspend fun login(
        email: Email,
        password: Password,
    ): Result<UserModel> =
        Result.success(
            UserModel(email.value, email.value, "")
        )

    override suspend fun register(
        email: Email,
        password: Password,
    ): Result<UserModel> {
        registerCalls++

        if (failure != null) {
            return Result.failure(SignInException(failure))
        }

        return Result.success(
            UserModel(email.value, email.value, "")
        )
    }

    override suspend fun logout(): Result<Unit> =
        Result.success(Unit)
}

class RegisterUseCaseTest {

    private val repository = FakeAuthRepository()
    private val session = SessionRepositoryImpl(FakeSessionStorage())
    private val register = RegisterUseCase(repository, session)

    @Test
    fun registroCorrectoGuardaSesion() = runTest {
        val result = register(
            "ANA@ucb.edu.bo",
            "clave123",
            "clave123",
        )

        assertTrue(result.isSuccess)
        assertEquals("ana@ucb.edu.bo", result.getOrThrow().id)
        assertEquals(result.getOrThrow(), session.currentUser.value)
        assertEquals(1, repository.registerCalls)
    }

    @Test
    fun correoInvalido() = runTest {
        val result = register(
            "correo-invalido",
            "clave123",
            "clave123",
        )

        assertError(result, SignInError.INVALID_EMAIL)
        assertEquals(0, repository.registerCalls)
        assertNull(session.currentUser.value)
    }

    @Test
    fun contrasenaCorta() = runTest {
        val result = register(
            "ana@ucb.edu.bo",
            "123",
            "123",
        )

        assertError(result, SignInError.SHORT_PASSWORD)
        assertEquals(0, repository.registerCalls)
    }

    @Test
    fun contrasenasDiferentes() = runTest {
        val result = register(
            "ana@ucb.edu.bo",
            "clave123",
            "clave456",
        )

        assertError(result, SignInError.PASSWORD_MISMATCH)
        assertEquals(0, repository.registerCalls)
    }

    @Test
    fun correoYaRegistrado() = runTest {
        comprobarErrorRemoto(SignInError.EMAIL_ALREADY_EXISTS)
    }

    @Test
    fun contrasenaDebil() = runTest {
        comprobarErrorRemoto(SignInError.WEAK_PASSWORD)
    }

    @Test
    fun sinConexion() = runTest {
        comprobarErrorRemoto(SignInError.NO_CONNECTION)
    }

    private suspend fun comprobarErrorRemoto(
        error: SignInError,
    ) {
        val fake = FakeAuthRepository(error)
        val useCase = RegisterUseCase(fake, session)

        val result = useCase(
            "ana@ucb.edu.bo",
            "clave123",
            "clave123",
        )

        assertError(result, error)
        assertEquals(1, fake.registerCalls)
        assertNull(session.currentUser.value)
    }

    private fun assertError(
        result: Result<UserModel>,
        expected: SignInError,
    ) {
        assertTrue(result.isFailure)

        val exception = result.exceptionOrNull() as SignInException

        assertEquals(expected, exception.error)
    }
}
