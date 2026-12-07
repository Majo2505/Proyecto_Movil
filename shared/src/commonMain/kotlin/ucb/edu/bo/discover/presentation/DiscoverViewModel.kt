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
import ucb.edu.bo.core.time.LocalTimeProvider
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.usecase.GetDailyQuoteUseCase
import ucb.edu.bo.discover.domain.usecase.GetEventsUseCase

class DiscoverViewModel(
    private val getEvents: GetEventsUseCase,
    private val syncAll: SyncAllUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
    timeProvider: LocalTimeProvider,
    private val getDailyQuote: GetDailyQuoteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DiscoverState(quoteDay = timeProvider.now().dayOfYear))
    val state: StateFlow<DiscoverState> = _state.asStateFlow()

    private val _effect = Channel<DiscoverEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadJob: Job? = null
    private var quoteJob: Job? = null
    private var isEnglish = false

    init {
        loadEvents(EventTab.HOY)
        observeNetwork()
    }

    fun emitEvent(event: DiscoverEvent) {
        when (event) {
            is DiscoverEvent.OnTabSelected -> loadEvents(event.tab)
            is DiscoverEvent.OnDetailsClick -> viewModelScope.launch {
                _effect.send(DiscoverEffect.NavigateToDetail(event.eventId))
            }
            DiscoverEvent.OnRetry -> loadEvents(_state.value.selectedTab)
            is DiscoverEvent.OnLanguageShown -> {
                isEnglish = event.isEnglish
                loadRemoteQuote()
            }
        }
    }

    private fun loadRemoteQuote() {
        if (!isEnglish || _state.value.remoteQuote != null || quoteJob?.isActive == true) return
        quoteJob = viewModelScope.launch {
            getDailyQuote().onSuccess { quote -> _state.update { it.copy(remoteQuote = quote) } }
        }
    }

    private fun loadEvents(tab: EventTab) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(selectedTab = tab, isLoading = true, hasError = false) }
            getEvents(tab)
                .onSuccess { list ->
                    _state.update { it.copy(events = list, isLoading = false) }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            events = emptyList(),
                            isLoading = false,
                            hasError = true,
                        )
                    }
                }
            syncAll()
            getEvents(tab).onSuccess { list -> _state.update { it.copy(events = list) } }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            observeConnectivity().collect { online ->
                val wasOffline = _state.value.isOffline
                _state.update { it.copy(isOffline = !online) }
                if (online && wasOffline) {
                    loadEvents(_state.value.selectedTab)
                    loadRemoteQuote()
                }
            }
        }
    }
}
