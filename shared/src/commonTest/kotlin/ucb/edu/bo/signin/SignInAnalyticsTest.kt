package ucb.edu.bo.signin

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.push.domain.repository.PushTokenRepository
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.signin.domain.repository.AuthRepository
import ucb.edu.bo.signin.domain.usecase.LoginUseCase
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password
import ucb.edu.bo.signin.presentation.SignInEvent
import ucb.edu.bo.signin.presentation.SignInViewModel
import ucb.edu.bo.testing.FakeSessionStorage

private class SuccessfulAuthRepository : AuthRepository {
    override suspend fun login(
        email: Email,
        password: Password,
    ): Result<UserModel> =
        Result.success(
            UserModel(
                id = "usuario-1",
                email = email.value,
                token = "token",
            )
        )

    override suspend fun register(
        email: Email,
        password: Password,
    ): Result<UserModel> = login(email, password)

    override suspend fun logout(): Result<Unit> =
        Result.success(Unit)
}

private class SilentPushTokenRepository : PushTokenRepository {
    override suspend fun register(userId: String, email: String): Result<Unit> = Result.success(Unit)

    override suspend fun unregister(): Result<Unit> = Result.success(Unit)

    override suspend fun refresh(newToken: String): Result<Unit> = Result.success(Unit)

    override fun isRegistered(): Boolean = false
}

private fun signInViewModel(tracker: FakeAnalyticsTracker) = SignInViewModel(
    LoginUseCase(SuccessfulAuthRepository(), SessionRepositoryImpl(FakeSessionStorage())),
    RegisterPushTokenUseCase(SilentPushTokenRepository()),
    tracker,
)

@OptIn(ExperimentalCoroutinesApi::class)
class SignInAnalyticsTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun iniciarSesionRegistraLoginSuccessSinDatosPersonales() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = signInViewModel(tracker)
        viewModel.emitEvent(SignInEvent.OnEmailChange("ana@ucb.edu.bo"))
        viewModel.emitEvent(SignInEvent.OnPasswordChange("clave-de-prueba"))

        viewModel.emitEvent(SignInEvent.OnSubmit)

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.LOGIN_SUCCESS, event.name)
        assertEquals(mapOf(AnalyticsParams.METHOD to "email"), event.params)
        assertNull(tracker.userId)
    }
}
