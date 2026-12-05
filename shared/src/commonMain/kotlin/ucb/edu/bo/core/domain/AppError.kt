package ucb.edu.bo.core.domain

sealed interface AppError {
    data object NoConnection : AppError

    data object Timeout : AppError

    data object Unauthorized : AppError

    data object NotFound : AppError

    data class Server(val code: Int) : AppError

    data class Unknown(val message: String) : AppError
}

class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.toString(), cause)

fun Throwable.toAppError(): AppError = (this as? AppException)?.error ?: AppError.Unknown(message.orEmpty())

fun httpStatusToAppError(code: Int): AppError = when (code) {
    401, 403 -> AppError.Unauthorized
    404 -> AppError.NotFound
    else -> AppError.Server(code)
}

suspend fun <T> safeCall(mapError: (Throwable) -> AppError, block: suspend () -> T): Result<T> =
    safeCall(block).recoverCatching { throw AppException(mapError(it), it) }
