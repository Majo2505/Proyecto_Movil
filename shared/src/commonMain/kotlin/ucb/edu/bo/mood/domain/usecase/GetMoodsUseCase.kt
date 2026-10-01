package ucb.edu.bo.mood.domain.usecase

import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.repository.MoodRepository

class GetMoodsUseCase(private val repository: MoodRepository) {
    suspend operator fun invoke(): List<Mood> = repository.getMoods()
}
