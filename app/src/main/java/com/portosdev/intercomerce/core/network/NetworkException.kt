package com.portosdev.intercomerce.core.network

sealed class NetworkException(message: String? = null, cause: Throwable? = null) : Exception(message, cause) {
    data class HttpError(val code: Int, override val message: String?) : NetworkException(message)
    data object NoInternet : NetworkException("No hay conexión a internet")
    data object Timeout : NetworkException("La solicitud tardó demasiado")
    data object Serialization : NetworkException("No fue posible interpretar la respuesta del servidor")
    data class Unknown(override val cause: Throwable) : NetworkException(cause.message, cause)
}
