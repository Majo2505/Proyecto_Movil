package ucb.edu.bo.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase

class SocialViewModel(
    private val getActivities: GetSocialActivitiesUseCase,
    private val joinActivity: JoinActivityUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SocialState())
    val state: StateFlow<SocialState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(activities = getActivities()) } }
    }

    fun emitEvent(event: SocialEvent) {
        when (event) {
            is SocialEvent.OnJoinClick -> viewModelScope.launch {
                _state.update { it.copy(activities = joinActivity(event.activityId)) }
            }
            SocialEvent.OnCreateClick -> Unit // Placeholder: aún no se pueden crear actividades
        }
    }
}
