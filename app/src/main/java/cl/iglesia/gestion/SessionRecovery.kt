package cl.iglesia.gestion

import java.io.IOException

/**
 * Qué hacer cuando falla la carga del perfil con una sesión guardada. Son funciones puras para poder
 * probarlas sin Android.
 *
 * El caso que motivó esto: el token de acceso vence, la app intenta renovarlo justo cuando no hay red,
 * el servidor responde 401 y la app cerraba la sesión aunque la contraseña seguía siendo válida.
 */
internal object SessionRecovery {
    enum class Cause {
        /** No hay red o expiró la conexión: se conserva la sesión y se ofrece reintentar. */
        Network,

        /** El servidor rechazó el token (401): puede estar vencido; se intenta renovar antes de decidir. */
        TokenRefused,

        /** Cualquier otra falla: se decide con las reglas de siempre (cuenta rechazada, etc.). */
        Other,
    }

    private val NETWORK_ERROR_NAMES = setOf(
        "HttpRequestException",
        "HttpRequestTimeoutException",
        "ConnectTimeoutException",
        "SocketTimeoutException",
        "UnresolvedAddressException",
        "UnknownHostException",
        "ConnectException",
    )

    /** Verdadero si la falla, o alguna de sus causas, es de red y no una respuesta del servidor. */
    fun isNetworkFailure(error: Throwable?): Boolean {
        var current = error
        var depth = 0
        while (current != null && depth < 6) {
            if (current is IOException || current::class.simpleName in NETWORK_ERROR_NAMES) return true
            current = current.cause
            depth++
        }
        return false
    }

    fun classify(error: Throwable): Cause = when {
        isNetworkFailure(error) -> Cause.Network
        // Se compara por nombre para no depender de construir la clase de supabase-kt en las pruebas.
        error::class.simpleName == "UnauthorizedRestException" -> Cause.TokenRefused
        else -> Cause.Other
    }
}
