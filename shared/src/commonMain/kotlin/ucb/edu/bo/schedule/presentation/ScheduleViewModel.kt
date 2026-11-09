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
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "No se pudo cargar tu horario") }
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
                    _state.update {
                        it.copy(form = form.copy(isSaving = false, error = e.message ?: "No se pudo guardar la clase"))
                    }
                }
        }
    }

    private fun delete(id: Long) {
        viewModelScope.launch {
            deleteClass(id).onFailure { e ->
                _state.update { it.copy(error = e.message ?: "No se pudo eliminar la clase") }
            }
        }
    }

    private fun loadSample() {
        viewModelScope.launch {
            loadSampleSchedule().onFailure { e ->
                _state.update { it.copy(error = e.message ?: "No se pudo cargar el horario de ejemplo") }
            }
        }
    }
}
