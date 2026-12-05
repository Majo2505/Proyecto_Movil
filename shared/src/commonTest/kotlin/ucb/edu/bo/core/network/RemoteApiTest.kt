package ucb.edu.bo.core.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import ucb.edu.bo.core.domain.AppError
import ucb.edu.bo.core.domain.toAppError
import ucb.edu.bo.discover.data.repository.QuoteRepositoryImpl
import ucb.edu.bo.discover.domain.model.DailyQuote

class RemoteApiTest {

    private fun repository(
        timeoutMillis: Long = 5_000,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = QuoteRepositoryImpl(
        KtorRemoteApi(createHttpClient(MockEngine(handler), logRequests = false, timeoutMillis = timeoutMillis)),
    )

    private fun MockRequestHandleScope.json(body: String) =
        respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))

    @Test
    fun respuestaCorrectaDevuelveLaFrase() = runTest {
        val result = repository { json("""{"id":1,"quote":"Respira","author":"BreakU","extra":true}""") }.getQuote()

        assertEquals(DailyQuote("Respira", "BreakU"), result.getOrNull())
    }

    @Test
    fun error404DevuelveNotFound() = runTest {
        val result = repository { respond("", HttpStatusCode.NotFound) }.getQuote()

        assertEquals(AppError.NotFound, result.exceptionOrNull()?.toAppError())
    }

    @Test
    fun respuestaLentaDevuelveTimeout() = runTest {
        val result = repository(timeoutMillis = 100) {
            delay(2_000)
            json("""{"id":1,"quote":"Tarde","author":"BreakU"}""")
        }.getQuote()

        assertEquals(AppError.Timeout, result.exceptionOrNull()?.toAppError())
    }

    @Test
    fun falloDeRedDevuelveSinConexion() = runTest {
        val result = repository { throw IOException("offline") }.getQuote()

        assertEquals(AppError.NoConnection, result.exceptionOrNull()?.toAppError())
    }
}
