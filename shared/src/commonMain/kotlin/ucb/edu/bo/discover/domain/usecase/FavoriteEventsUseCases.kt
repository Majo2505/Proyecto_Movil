package ucb.edu.bo.discover.domain.usecase

import kotlinx.coroutines.flow.StateFlow
import ucb.edu.bo.discover.domain.repository.FavoriteEventsRepository

class ObserveFavoriteEventsUseCase(private val repository: FavoriteEventsRepository) {
    operator fun invoke(): StateFlow<Set<Int>> = repository.favorites
}

class ToggleFavoriteEventUseCase(private val repository: FavoriteEventsRepository) {
    operator fun invoke(eventId: Int) = repository.toggle(eventId)
}
