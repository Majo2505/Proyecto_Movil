package ucb.edu.bo.mood.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.signin.domain.repository.SessionRepository

class SaveMoodUseCase(
    private val repository: MoodHistoryRepository,
    private val session: SessionRepository,
) {
    suspend operator fun invoke(mood: Mood): Result<MoodEntry> {
        val user = session.currentUser.value ?: return Result.failure(IllegalStateException("Sin sesión"))
        return repository.save(user.id, mood)
    }
}

class ObserveMoodHistoryUseCase(
    private val repository: MoodHistoryRepository,
    private val session: SessionRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<MoodEntry>> = session.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observe(user.id)
    }
}

class GetLastMoodUseCase(private val observeHistory: ObserveMoodHistoryUseCase) {
    operator fun invoke(): Flow<Mood?> =
        observeHistory().map { history -> history.firstOrNull()?.mood }.distinctUntilChanged()
}

class SyncMoodsUseCase(
    private val repository: MoodHistoryRepository,
    private val session: SessionRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        val user = session.currentUser.value ?: return Result.success(Unit)
        return repository.sync(user.id)
    }
}
