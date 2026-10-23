package ucb.edu.bo.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase

class SocialViewModel(
    private val getActivities: GetSocialActivitiesUseCase,
    private val joinActivity: JoinActivityUseCase,
    private val syncAll: SyncAllUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SocialState())
    val state: StateFlow<SocialState> = _state.asStateFlow()

    init {
        load()
    }

    fun emitEvent(event: SocialEvent) {
        when (event) {
            is SocialEvent.OnJoinClick -> join(event.activityId)
            SocialEvent.OnCreateClick -> Unit // Placeholder: aún no se pueden crear actividades
            SocialEvent.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getActivities()
                .onSuccess { list ->
                    _state.update { it.copy(activities = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar las actividades")
                    }
                }
            syncAll()
            getActivities().onSuccess { list -> _state.update { it.copy(activities = list) } }
        }
    }

    private fun join(activityId: Int) {
        viewModelScope.launch {
            joinActivity(activityId)
                .onSuccess { list ->
                    _state.update { it.copy(activities = list, error = null) }
                }
                .onFailure { e ->
                    // La lista se conserva; solo se muestra el error
                    _state.update { it.copy(error = e.message ?: "No se pudo unir a la actividad") }
                }
        }
    }
}