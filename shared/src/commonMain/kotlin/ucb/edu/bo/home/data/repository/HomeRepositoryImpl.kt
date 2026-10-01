package ucb.edu.bo.home.data.repository

import ucb.edu.bo.home.data.datasource.HomeDataSource
import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion
import ucb.edu.bo.home.domain.repository.HomeRepository

class HomeRepositoryImpl(private val dataSource: HomeDataSource) : HomeRepository {
    override suspend fun getCurrentGap(): Gap = dataSource.getCurrentGap()

    override suspend fun getSuggestions(): List<HomeSuggestion> = dataSource.getSuggestions()
}
