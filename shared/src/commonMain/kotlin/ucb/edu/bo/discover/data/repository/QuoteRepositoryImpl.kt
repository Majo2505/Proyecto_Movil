package ucb.edu.bo.discover.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.network.RemoteApi
import ucb.edu.bo.core.network.toNetworkError
import ucb.edu.bo.discover.domain.model.DailyQuote
import ucb.edu.bo.discover.domain.repository.QuoteRepository

class QuoteRepositoryImpl(private val api: RemoteApi) : QuoteRepository {
    override suspend fun getQuote(): Result<DailyQuote> = safeCall({ it.toNetworkError() }) {
        val dto = api.randomQuote()
        DailyQuote(text = dto.quote, author = dto.author)
    }
}
