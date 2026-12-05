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
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsScreens
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.core.designsystem.ThemeController
import ucb.edu.bo.core.localization.LanguageController
import ucb.edu.bo.push.domain.usecase.IsPushEnabledUseCase
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase
import ucb.edu.bo.signin.domain.usecase.LogoutUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase

class ProfileViewModel(
    private val observeCurrentUser: ObserveCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val registerPushToken: RegisterPushTokenUseCase,
    private val unregisterPushToken: UnregisterPushTokenUseCase,
    private val isPushEnabled: IsPushEnabledUseCase,
    private val themeController: ThemeController,
    private val languageController: LanguageController,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effect = Channel<ProfileEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        analytics.logScreen(AnalyticsScreens.PROFILE)
        viewModelScope.launch {
            observeCurrentUser().collect { user ->
                _state.update {
                    it.copy(email = user?.email, userId = user?.id, notificationsEnabled = isPushEnabled())
                }
            }
        }
        viewModelScope.launch {
            themeController.mode.collect { mode ->
                _state.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            languageController.language.collect { language ->
                _state.update { it.copy(language = language) }
            }
        }
    }

    fun emitEvent(event: ProfileEvent) {
        when (event) {
            ProfileEvent.OnLogoutClick -> logout()
            is ProfileEvent.OnThemeSelected -> {
                themeController.setMode(event.mode)
                analytics.logEvent(AnalyticsEvents.THEME_CHANGED, mapOf(AnalyticsParams.MODE to event.mode.name))
            }
            is ProfileEvent.OnLanguageSelected -> languageController.setLanguage(event.language)
            is ProfileEvent.OnNotificationsToggle -> toggleNotifications(event.enabled)
            ProfileEvent.OnScheduleClick -> viewModelScope.launch { _effect.send(ProfileEffect.NavigateToSchedule) }
        }
    }

    private fun toggleNotifications(enabled: Boolean) {
        if (_state.value.isUpdatingNotifications) return
        val user = observeCurrentUser().value ?: return
        viewModelScope.launch {
            _state.update { it.copy(isUpdatingNotifications = true, notificationsMessage = null) }
            val result = if (enabled) registerPushToken(user.id, user.email) else unregisterPushToken()
            _state.update {
                it.copy(
                    notificationsEnabled = isPushEnabled(),
                    isUpdatingNotifications = false,
                    notificationsMessage = result.exceptionOrNull()?.let { e ->
                        e.message ?: "No se pudo actualizar las notificaciones"
                    },
                )
            }
        }
    }

    private fun logout() {
        if (_state.value.isLoading) return
        analytics.logEvent(AnalyticsEvents.LOGOUT)
        analytics.setUserId(null)
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            unregisterPushToken()
            logoutUseCase()
            _state.update { it.copy(isLoading = false) }
            _effect.send(ProfileEffect.NavigateToLogin)
        }
    }
}