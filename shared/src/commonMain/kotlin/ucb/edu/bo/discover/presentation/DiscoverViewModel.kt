package ucb.edu.bo.discover.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.core.domain.toAppError
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.usecase.GetDailyQuoteUseCase
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase

class DiscoverViewModel(
    private val getEvents: GetEventsUseCase,
    private val syncAll: SyncAllUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
    private val getDailyQuote: GetDailyQuoteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DiscoverState())
    val state: StateFlow<DiscoverState> = _state.asStateFlow()

    private val _effect = Channel<DiscoverEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadJob: Job? = null
    private var quoteJob: Job? = null

    init {
        loadEvents(EventTab.HOY)
        loadQuote()
        observeNetwork()
    }

    fun emitEvent(event: DiscoverEvent) {
        when (event) {
            is DiscoverEvent.OnTabSelected -> loadEvents(event.tab)
            is DiscoverEvent.OnDetailsClick -> viewModelScope.launch {
                _effect.send(DiscoverEffect.NavigateToDetail(event.eventId))
            }
            DiscoverEvent.OnRetry -> loadEvents(_state.value.selectedTab)
            DiscoverEvent.OnRetryQuote -> loadQuote()
        }
    }

    private fun loadEvents(tab: EventTab) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(selectedTab = tab, isLoading = true, error = null) }
            getEvents(tab)
                .onSuccess { list ->
                    _state.update { it.copy(events = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            events = emptyList(),
                            isLoading = false,
                            error = e.message ?: "No se pudieron cargar los eventos",
                        )
                    }
                }
            syncAll()
            getEvents(tab).onSuccess { list -> _state.update { it.copy(events = list) } }
        }
    }

    private fun loadQuote() {
        quoteJob?.cancel()
        quoteJob = viewModelScope.launch {
            _state.update { it.copy(isQuoteLoading = true, quoteError = null) }
            getDailyQuote()
                .onSuccess { quote -> _state.update { it.copy(quote = quote, isQuoteLoading = false) } }
                .onFailure { e -> _state.update { it.copy(isQuoteLoading = false, quoteError = e.toAppError()) } }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            observeConnectivity().collect { online ->
                val wasOffline = _state.value.isOffline
                _state.update { it.copy(isOffline = !online) }
                if (online && wasOffline) {
                    loadEvents(_state.value.selectedTab)
                    loadQuote()
                }
            }
        }
    }
}
