package ucb.edu.bo.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.designsystem.ThemeController
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase
import ucb.edu.bo.signin.domain.usecase.LogoutUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase

class ProfileViewModel(
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val unregisterPushToken: UnregisterPushTokenUseCase,
    private val themeController: ThemeController,
): ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effect = Channel<ProfileEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeCurrentUser().collect { user ->
                _state.update { it.copy(email = user?.email) }
            }
        }
        viewModelScope.launch {
            themeController.mode.collect { mode ->
                _state.update { it.copy(themeMode = mode) }
            }
        }
    }

    fun emitEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.OnLogoutClick -> logout()
            is ProfileEvent.OnThemeSelected -> themeController.setMode(event.mode)
        }
    }

    private fun logout() {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            unregisterPushToken()
            // La sesion local se borra siempre, aunque falle el cierre remoto
            logoutUseCase()
            _state.update { it.copy(isLoading = false) }
            _effect.send(ProfileEffect.NavigateToLogin)
        }
    }
}