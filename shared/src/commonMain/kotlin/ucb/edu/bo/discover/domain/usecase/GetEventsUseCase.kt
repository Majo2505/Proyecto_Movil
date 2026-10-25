package ucb.edu.bo.discover.domain.usecase

import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository

class GetEventsUseCase(private val repository: DiscoverRepository) {
    suspend operator fun invoke(tab: EventTab): Result<List<UniversityEvent>> = repository.getEvents(tab)
}

class GetEventUseCase(private val repository: DiscoverRepository) {
    suspend operator fun invoke(id: Int): Result<UniversityEvent> = repository.getEvent(id)
}
