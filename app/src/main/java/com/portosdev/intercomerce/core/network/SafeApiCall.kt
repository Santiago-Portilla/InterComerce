package com.portosdev.intercomerce.core.network

import com.google.gson.JsonParseException
import kotlinx.coroutines.TimeoutCancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = runCatching { block() }
    .recoverCatching { throwable ->
        throw when (throwable) {
            is HttpException -> NetworkException.HttpError(
                code = throwable.code(),
                message = throwable.message()
            )
            is SocketTimeoutException,
            is TimeoutCancellationException -> NetworkException.Timeout
            is IOException -> NetworkException.NoInternet
            is JsonParseException,
            is IllegalStateException -> NetworkException.Serialization
            else -> NetworkException.Unknown(throwable)
        }
    }
