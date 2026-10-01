package ucb.edu.bo.mood.data.datasource

import ucb.edu.bo.mood.domain.model.Mood

interface MoodDataSource {
    suspend fun getMoods(): List<Mood>
}

class MockMoodDataSource : MoodDataSource {
    override suspend fun getMoods() = Mood.entries.toList()
}
