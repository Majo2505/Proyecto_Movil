package ucb.edu.bo.discover.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.discover.data.datasource.DiscoverDataSource
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository

class DiscoverRepositoryImpl(private val dataSource: DiscoverDataSource) : DiscoverRepository {
    override suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>> =
        safeCall { dataSource.getEvents(tab) }
}