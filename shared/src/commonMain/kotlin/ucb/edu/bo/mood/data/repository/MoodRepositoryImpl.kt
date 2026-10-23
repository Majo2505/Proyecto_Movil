package ucb.edu.bo.mood.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.mood.data.datasource.MoodDataSource
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.repository.MoodRepository

class MoodRepositoryImpl(private val dataSource: MoodDataSource) : MoodRepository {
    override suspend fun getMoods(): Result<List<Mood>> = safeCall { dataSource.getMoods() }
}