package ucb.edu.bo.register.presentation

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
import proyecto.shared.generated.resources.*
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.register.domain.usecase.RegisterUseCase
import ucb.edu.bo.signin.domain.model.SignInError
import ucb.edu.bo.signin.domain.model.SignInException
import ucb.edu.bo.signin.domain.vo.Password

class RegisterViewModel(
    private val register: RegisterUseCase,
    private val registerPushToken: RegisterPushTokenUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun emitEvent(event: RegisterEvent) {
        if (_state.value.isLoading) return

        when (event) {
            is RegisterEvent.OnEmailChange ->
                _state.update {
                    it.copy(email = event.email, error = null)
                }

            is RegisterEvent.OnPasswordChange ->
                _state.update {
                    it.copy(password = event.password, error = null)
                }

            is RegisterEvent.OnConfirmPasswordChange ->
                _state.update {
                    it.copy(
                        confirmPassword = event.confirmPassword,
                        error = null,
                    )
                }

            RegisterEvent.OnSubmit -> submit()
        }
    }

    private fun submit() {
        val current = _state.value
        if (current.isLoading) return

        _state.update {
            it.copy(isLoading = true, error = null)
        }

        viewModelScope.launch {
            register(
                current.email,
                current.password,
                current.confirmPassword,
            ).onSuccess { user ->
                registerPushToken(user.id, user.email)

                _state.update {
                    it.copy(
                        isLoading = false,
                        password = "",
                        confirmPassword = "",
                    )
                }

                _effect.send(RegisterEffect.NavigateToHome)
            }.onFailure { e ->
                val message = errorMessage(e)

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = message,
                    )
                }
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

            SignInError.PASSWORD_MISMATCH ->
                getString(Res.string.register_error_password_mismatch)

            SignInError.EMAIL_ALREADY_EXISTS ->
                getString(Res.string.register_error_email_exists)

            SignInError.WEAK_PASSWORD ->
                getString(Res.string.register_error_weak_password)

            SignInError.NO_CONNECTION ->
                getString(Res.string.register_error_network)

            else ->
                getString(Res.string.register_error_generic)
        }
}
