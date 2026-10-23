package ucb.edu.bo.home.domain.usecase

import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion
import ucb.edu.bo.home.domain.repository.HomeRepository

class GetCurrentGapUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(): Result<Gap> = repository.getCurrentGap()
}

class GetHomeSuggestionsUseCase(private val repository: HomeRepository) {
    suspend operator fun invoke(): Result<List<HomeSuggestion>> = repository.getSuggestions()
}