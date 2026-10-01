package ucb.edu.bo.discover.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase

class DiscoverViewModel(private val getEvents: GetEventsUseCase) : ViewModel() {

    private val _state = MutableStateFlow(DiscoverState())
    val state: StateFlow<DiscoverState> = _state.asStateFlow()

    init {
        loadEvents(EventTab.HOY)
    }

    fun emitEvent(event: DiscoverEvent) {
        when (event) {
            is DiscoverEvent.OnTabSelected -> loadEvents(event.tab)
            is DiscoverEvent.OnDetailsClick -> Unit // Placeholder: aún no hay detalle de evento
        }
    }

    private fun loadEvents(tab: EventTab) {
        viewModelScope.launch { _state.update { it.copy(selectedTab = tab, events = getEvents(tab)) } }
    }
}
