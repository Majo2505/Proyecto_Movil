package ucb.edu.bo.schedule.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.schedule_error_delete
import proyecto.shared.generated.resources.schedule_error_empty_name
import proyecto.shared.generated.resources.schedule_error_end_before_start
import proyecto.shared.generated.resources.schedule_error_invalid_day
import proyecto.shared.generated.resources.schedule_error_invalid_end
import proyecto.shared.generated.resources.schedule_error_invalid_start
import proyecto.shared.generated.resources.schedule_error_load
import proyecto.shared.generated.resources.schedule_error_load_sample
import proyecto.shared.generated.resources.schedule_error_login_required
import proyecto.shared.generated.resources.schedule_error_overlap
import proyecto.shared.generated.resources.schedule_error_save
import ucb.edu.bo.schedule.domain.model.ScheduleError
import ucb.edu.bo.schedule.domain.model.ScheduleException
import ucb.edu.bo.schedule.domain.usecase.AddClassUseCase
import ucb.edu.bo.schedule.domain.usecase.DeleteClassUseCase
import ucb.edu.bo.schedule.domain.usecase.GetCurrentDayUseCase
import ucb.edu.bo.schedule.domain.usecase.LoadSampleScheduleUseCase
import ucb.edu.bo.schedule.domain.usecase.ObserveScheduleUseCase

class ScheduleViewModel(
    private val observeSchedule: ObserveScheduleUseCase,
    private val addClass: AddClassUseCase,
    private val deleteClass: DeleteClassUseCase,
    private val loadSampleSchedule: LoadSampleScheduleUseCase,
    getCurrentDay: GetCurrentDayUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(ScheduleState(selectedDay = getCurrentDay()))
    val state: StateFlow<ScheduleState> = _state.asStateFlow()

    private val _effect = Channel<ScheduleEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var scheduleJob: Job? = null

    init {
        observe()
    }

    fun emitEvent(event: ScheduleEvent) {
        when (event) {
            is ScheduleEvent.OnDaySelected -> _state.update { it.copy(selectedDay = event.day) }
            ScheduleEvent.OnAddClick -> _state.update { it.copy(form = ClassForm()) }
            is ScheduleEvent.OnFormChange -> _state.update { it.copy(form = event.form.copy(error = null)) }
            ScheduleEvent.OnFormDismiss -> _state.update { it.copy(form = null) }
            ScheduleEvent.OnFormSave -> save()
            is ScheduleEvent.OnDeleteClick -> delete(event.id)
            ScheduleEvent.OnLoadSampleClick -> loadSample()
            ScheduleEvent.OnBackClick -> viewModelScope.launch { _effect.send(ScheduleEffect.NavigateBack) }
            ScheduleEvent.OnRetry -> observe()
        }
    }

    private fun observe() {
        scheduleJob?.cancel()
        scheduleJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            observeSchedule()
                .catch {
                    val message = getString(Res.string.schedule_error_load)
                    _state.update { it.copy(isLoading = false, error = message) }
                }
                .collect { list -> _state.update { it.copy(classes = list, isLoading = false) } }
        }
    }

    private fun save() {
        val form = _state.value.form ?: return
        if (form.isSaving) return
        val day = _state.value.selectedDay
        viewModelScope.launch {
            _state.update { it.copy(form = form.copy(isSaving = true, error = null)) }
            addClass(form.name, form.room, day, form.start, form.end)
                .onSuccess { _state.update { it.copy(form = null) } }
                .onFailure { e ->
                    val message = errorMessage(e, Res.string.schedule_error_save)
                    _state.update { it.copy(form = form.copy(isSaving = false, error = message)) }
                }
        }
    }

    private fun delete(id: Long) {
        viewModelScope.launch {
            deleteClass(id).onFailure {
                val message = getString(Res.string.schedule_error_delete)
                _state.update { it.copy(error = message) }
            }
        }
    }

    private fun loadSample() {
        viewModelScope.launch {
            loadSampleSchedule().onFailure { e ->
                val message = errorMessage(e, Res.string.schedule_error_load_sample)
                _state.update { it.copy(error = message) }
            }
        }
    }

    private suspend fun errorMessage(e: Throwable, fallback: StringResource): String {
        val resource = when ((e as? ScheduleException)?.error) {
            ScheduleError.LOGIN_REQUIRED -> Res.string.schedule_error_login_required
            ScheduleError.EMPTY_NAME -> Res.string.schedule_error_empty_name
            ScheduleError.INVALID_DAY -> Res.string.schedule_error_invalid_day
            ScheduleError.INVALID_START -> Res.string.schedule_error_invalid_start
            ScheduleError.INVALID_END -> Res.string.schedule_error_invalid_end
            ScheduleError.END_BEFORE_START -> Res.string.schedule_error_end_before_start
            ScheduleError.OVERLAP -> Res.string.schedule_error_overlap
            null -> fallback
        }
        return getString(resource)
    }
}
