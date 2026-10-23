package ucb.edu.bo.home.domain.repository

import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion

interface HomeRepository {
    suspend fun getCurrentGap(): Result<Gap>

    suspend fun getSuggestions(): Result<List<HomeSuggestion>>
}