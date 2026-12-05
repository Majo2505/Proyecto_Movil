package ucb.edu.bo.discover.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface FavoriteEventsRepository {
    val favorites: StateFlow<Set<Int>>

    fun toggle(eventId: Int)
}
