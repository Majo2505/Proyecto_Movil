package ucb.edu.bo.mood.domain.repository

import ucb.edu.bo.mood.domain.model.Mood

interface MoodRepository {
    suspend fun getMoods(): Result<List<Mood>>
}