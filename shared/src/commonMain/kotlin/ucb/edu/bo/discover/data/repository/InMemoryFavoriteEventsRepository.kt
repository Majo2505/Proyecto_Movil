package ucb.edu.bo.discover.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ucb.edu.bo.discover.domain.repository.FavoriteEventsRepository

class InMemoryFavoriteEventsRepository : FavoriteEventsRepository {
    private val _favorites = MutableStateFlow(emptySet<Int>())
    override val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    override fun toggle(eventId: Int) {
        _favorites.update { if (eventId in it) it - eventId else it + eventId }
    }
}
