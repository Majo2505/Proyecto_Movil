package ucb.edu.bo.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.social_error_create
import proyecto.shared.generated.resources.social_error_duration_range
import proyecto.shared.generated.resources.social_error_empty_place
import proyecto.shared.generated.resources.social_error_empty_title
import proyecto.shared.generated.resources.social_error_join
import proyecto.shared.generated.resources.social_error_leave
import proyecto.shared.generated.resources.social_error_load
import proyecto.shared.generated.resources.social_error_login_to_create
import proyecto.shared.generated.resources.social_error_login_to_join
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.model.SocialError
import ucb.edu.bo.social.domain.model.SocialException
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
    private val analytics: AnalyticsTracker,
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
                .onFailure {
                    val message = getString(Res.string.social_error_load)
                    _state.update { it.copy(isLoading = false, error = message) }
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
            viewModelScope.launch {
                val message = getString(Res.string.social_error_login_to_create)
                _state.update { it.copy(form = it.form?.copy(error = message)) }
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(form = form.copy(isSaving = true, error = null)) }
            createActivity(form.title, form.description, form.place, form.minutes, form.category, userId)
                .onSuccess { created ->
                    analytics.logEvent(
                        AnalyticsEvents.ACTIVITY_CREATED,
                        mapOf(
                            AnalyticsParams.CATEGORY to created.category.name,
                            AnalyticsParams.MINUTES to created.minutes.toString(),
                        ),
                    )
                    _state.update { it.copy(form = null) }
                    reloadActivities()
                }
                .onFailure { e ->
                    val message = createErrorMessage(e)
                    _state.update { it.copy(form = form.copy(isSaving = false, error = message)) }
                }
        }
    }

    private suspend fun createErrorMessage(e: Throwable): String =
        when ((e as? SocialException)?.error) {
            SocialError.EMPTY_TITLE -> getString(Res.string.social_error_empty_title)
            SocialError.EMPTY_PLACE -> getString(Res.string.social_error_empty_place)
            SocialError.DURATION_RANGE -> getString(
                Res.string.social_error_duration_range,
                CreateActivityUseCase.MIN_MINUTES,
                CreateActivityUseCase.MAX_MINUTES,
            )
            null -> getString(Res.string.social_error_create)
        }

    private fun toggleParticipation(activityId: Int) {
        val userId = observeCurrentUser().value?.id
        if (userId == null) {
            viewModelScope.launch {
                val message = getString(Res.string.social_error_login_to_join)
                _state.update { it.copy(error = message) }
            }
            return
        }
        val activity = _state.value.activities.firstOrNull { it.id == activityId }
        val alreadyJoined = activity?.joined == true
        viewModelScope.launch {
            val result = if (alreadyJoined) leaveActivity(activityId, userId) else joinActivity(activityId, userId)
            result
                .onSuccess {
                    if (!alreadyJoined && activity != null) logJoined(activity)
                    _state.update { it.copy(error = null) }
                }
                .onFailure {
                    val message = getString(
                        if (alreadyJoined) Res.string.social_error_leave else Res.string.social_error_join,
                    )
                    _state.update { it.copy(error = message) }
                }
        }
    }

    private fun logJoined(activity: SocialActivity) {
        analytics.logEvent(
            AnalyticsEvents.ACTIVITY_JOINED,
            mapOf(
                AnalyticsParams.ACTIVITY_ID to activity.id.toString(),
                AnalyticsParams.CATEGORY to activity.category.name,
            ),
        )
    }
}
