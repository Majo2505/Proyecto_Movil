package ucb.edu.bo.core.network

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.io.IOException
import ucb.edu.bo.core.domain.AppError
import ucb.edu.bo.core.domain.AppException
import ucb.edu.bo.core.domain.httpStatusToAppError

fun Throwable.toNetworkError(): AppError = when (this) {
    is AppException -> error
    is HttpRequestTimeoutException, is ConnectTimeoutException, is SocketTimeoutException -> AppError.Timeout
    is ResponseException -> httpStatusToAppError(response.status.value)
    is IOException -> AppError.NoConnection
    else -> AppError.Unknown(message.orEmpty())
}
