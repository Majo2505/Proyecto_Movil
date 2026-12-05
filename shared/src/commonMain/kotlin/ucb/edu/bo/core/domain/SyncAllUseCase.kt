package ucb.edu.bo.core.domain

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.mood.domain.usecase.SyncMoodsUseCase
import ucb.edu.bo.places.domain.repository.PlacesRepository
import ucb.edu.bo.social.domain.repository.SocialRepository
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository

class SyncAllUseCase(
    private val suggestions: SuggestionsRepository,
    private val places: PlacesRepository,
    private val discover: DiscoverRepository,
    private val social: SocialRepository,
    private val syncMoods: SyncMoodsUseCase,
) {
    private val mutex = Mutex()

    suspend operator fun invoke() {
        mutex.withLock {
            suggestions.sync()
            places.sync()
            discover.sync()
            social.sync()
            syncMoods()
        }
    }
}
