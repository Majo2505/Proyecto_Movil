package ucb.edu.bo.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.model.applyParticipants
import ucb.edu.bo.social.domain.usecase.CreateActivityUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.social.domain.usecase.LeaveActivityUseCase
import ucb.edu.bo.social.domain.usecase.ObserveActivityParticipantsUseCase

class SocialViewModel(
    private val getActivities: GetSocialActivitiesUseCase,
    private val observeParticipants: ObserveActivityParticipantsUseCase,
    private val joinActivity: JoinActivityUseCase,
    private val leaveActivity: LeaveActivityUseCase,
    private val createActivity: CreateActivityUseCase,
    private val observeCurrentUser: ObserveCurrentUserUseCase,
    private val syncAll: SyncAllUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SocialState())
    val state: StateFlow<SocialState> = _state.asStateFlow()

    private var baseActivities: List<SocialActivity> = emptyList()
    private var participants: LiveParticipants = emptyMap()

    init {
        load()
        observeLive()
        observeNetwork()
    }

    fun emitEvent(event: SocialEvent) {
        when (event) {
            is SocialEvent.OnJoinClick -> toggleParticipation(event.activityId)
            SocialEvent.OnCreateClick -> _state.update { it.copy(form = ActivityForm()) }
            is SocialEvent.OnFormChange -> _state.update { it.copy(form = event.form.copy(error = null)) }
            SocialEvent.OnFormDismiss -> _state.update { it.copy(form = null) }
            SocialEvent.OnFormSave -> save()
            SocialEvent.OnRetry -> load()
        }
    }

    private fun publish() {
        val userId = observeCurrentUser().value?.id
        _state.update { it.copy(activities = applyParticipants(baseActivities, participants, userId)) }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getActivities()
                .onSuccess { list ->
                    baseActivities = list
                    _state.update { it.copy(isLoading = false) }
                    publish()
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar las actividades")
                    }
                }
            syncAll()
            reloadActivities()
        }
    }

    private suspend fun reloadActivities() {
        getActivities().onSuccess { list ->
            baseActivities = list
            publish()
        }
    }

    private fun observeLive() {
        viewModelScope.launch {
            observeParticipants().collect { live ->
                participants = live
                publish()
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            observeConnectivity().collect { online ->
                val wasOffline = _state.value.isOffline
                _state.update { it.copy(isOffline = !online) }
                if (online && wasOffline) load()
            }
        }
    }

    private fun save() {
        val form = _state.value.form ?: return
        if (form.isSaving) return
        val userId = observeCurrentUser().value?.id
        if (userId == null) {
            _state.update { it.copy(form = form.copy(error = "Inicia sesión para crear una actividad")) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(form = form.copy(isSaving = true, error = null)) }
            createActivity(form.title, form.description, form.place, form.minutes, form.category, userId)
                .onSuccess {
                    _state.update { it.copy(form = null) }
                    reloadActivities()
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(form = form.copy(isSaving = false, error = e.message ?: "No se pudo crear la actividad"))
                    }
                }
        }
    }

    private fun toggleParticipation(activityId: Int) {
        val userId = observeCurrentUser().value?.id
        if (userId == null) {
            _state.update { it.copy(error = "Inicia sesión para unirte a una actividad") }
            return
        }
        val alreadyJoined = _state.value.activities.firstOrNull { it.id == activityId }?.joined == true
        viewModelScope.launch {
            val result = if (alreadyJoined) leaveActivity(activityId, userId) else joinActivity(activityId, userId)
            result
                .onSuccess { _state.update { it.copy(error = null) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            error = e.message ?: if (alreadyJoined) {
                                "No se pudo salir de la actividad"
                            } else {
                                "No se pudo unir a la actividad"
                            },
                        )
                    }
                }
        }
    }
}
