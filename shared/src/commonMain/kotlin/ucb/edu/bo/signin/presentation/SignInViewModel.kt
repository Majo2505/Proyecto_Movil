package ucb.edu.bo.signin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.signin_error_generic
import proyecto.shared.generated.resources.signin_error_invalid_email
import proyecto.shared.generated.resources.signin_error_short_password
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.signin.domain.model.SignInError
import ucb.edu.bo.signin.domain.model.SignInException
import ucb.edu.bo.signin.domain.usecase.LoginUseCase
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password
import proyecto.shared.generated.resources.signin_error_invalid_credentials
import proyecto.shared.generated.resources.signin_error_network

class SignInViewModel(
    private val login: LoginUseCase,
    private val registerPushToken: RegisterPushTokenUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    private val _effect = Channel<SignInEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun emitEvent(event: SignInEvent) {
        when (event) {
            is SignInEvent.OnEmailChange -> _state.update { it.copy(email = event.email, error = null) }
            is SignInEvent.OnPasswordChange -> _state.update { it.copy(password = event.password, error = null) }
            SignInEvent.OnSubmit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            login(Email(current.email.trim()), Password(current.password))
                .onSuccess { user ->
                    analytics.logEvent(AnalyticsEvents.LOGIN_SUCCESS, mapOf(AnalyticsParams.METHOD to LOGIN_METHOD_EMAIL))
                    registerPushToken(user.id, user.email)
                    _state.update { it.copy(isLoading = false, password = "") }
                    _effect.send(SignInEffect.NavigateToHome)
                }
                .onFailure { e ->
                    val message = errorMessage(e)
                    _state.update { it.copy(isLoading = false, error = message) }
                }
        }
    }

    private suspend fun errorMessage(e: Throwable): String =
        when ((e as? SignInException)?.error) {
            SignInError.INVALID_EMAIL ->
                getString(Res.string.signin_error_invalid_email)

            SignInError.SHORT_PASSWORD ->
                getString(
                    Res.string.signin_error_short_password,
                    Password.MIN_LENGTH,
                )

            SignInError.INVALID_CREDENTIALS ->
                getString(Res.string.signin_error_invalid_credentials)

            SignInError.NO_CONNECTION ->
                getString(Res.string.signin_error_network)

            else ->
                getString(Res.string.signin_error_generic)
        }

    private companion object {
        const val LOGIN_METHOD_EMAIL = "email"
    }
}