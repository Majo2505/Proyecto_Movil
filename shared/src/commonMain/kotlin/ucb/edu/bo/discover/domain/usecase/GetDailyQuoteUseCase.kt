package ucb.edu.bo.discover.domain.usecase

import ucb.edu.bo.discover.domain.model.DailyQuote
import ucb.edu.bo.discover.domain.repository.QuoteRepository

class GetDailyQuoteUseCase(private val repository: QuoteRepository) {
    suspend operator fun invoke(): Result<DailyQuote> = repository.getQuote()
}
