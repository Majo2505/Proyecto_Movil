package ucb.edu.bo.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.Serializable

private const val QUOTES_BASE_URL = "https://dummyjson.com"

@Serializable
data class QuoteDto(
    val id: Int,
    val quote: String,
    val author: String,
)

interface RemoteApi {
    suspend fun randomQuote(): QuoteDto
}

class KtorRemoteApi(
    private val client: HttpClient,
    private val baseUrl: String = QUOTES_BASE_URL,
) : RemoteApi {
    override suspend fun randomQuote(): QuoteDto = client.get("$baseUrl/quotes/random").body()
}
