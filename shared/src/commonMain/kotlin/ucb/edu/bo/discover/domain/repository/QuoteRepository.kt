package ucb.edu.bo.discover.domain.repository

import ucb.edu.bo.discover.domain.model.DailyQuote

interface QuoteRepository {
    suspend fun getQuote(): Result<DailyQuote>
}
