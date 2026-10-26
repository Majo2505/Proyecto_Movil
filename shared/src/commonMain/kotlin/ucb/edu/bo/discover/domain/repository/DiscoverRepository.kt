package ucb.edu.bo.discover.domain.repository

import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

interface DiscoverRepository {
    suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>>

    suspend fun getEvent(id: Int): Result<UniversityEvent>

    suspend fun sync(): Result<Unit>
}
