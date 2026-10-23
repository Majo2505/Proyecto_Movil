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
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.signin.domain.usecase.LoginUseCase
import ucb.edu.bo.signin.domain.vo.Email
import ucb.edu.bo.signin.domain.vo.Password

class SignInViewModel(
    private val login: LoginUseCase,
    private val registerPushToken: RegisterPushTokenUseCase,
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
                    registerPushToken(user.id, user.email)
                    _state.update { it.copy(isLoading = false, password = "") }
                    _effect.send(SignInEffect.NavigateToHome)
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudo iniciar sesión")
                    }
                }
        }
    }
}