package cl.iglesia.gestion

import java.io.IOException

/**
 * Mensajes del inicio de sesión. Son funciones puras para poder probarlas sin Android.
 *
 * Antes toda falla decía "Correo o contraseña incorrectos, o no hay conexión", y no se sabía cuál de las
 * dos cosas había pasado (un correo mal escrito parecía un problema de red).
 */
internal object AuthMessages {
    const val NO_CONNECTION = "No hay conexión con el servidor. Revisa tu internet e inténtalo de nuevo."
    const val WRONG_CREDENTIALS = "Correo o contraseña incorrectos. Revisa que el correo esté bien escrito."

    private val EMAIL_SHAPE = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s.]{2,}$")

    /** Nombres de las fallas de red de Ktor y de supabase-kt, que no siempre extienden de [IOException]. */
    private val NETWORK_ERROR_NAMES = setOf(
        "HttpRequestException",
        "HttpRequestTimeoutException",
        "ConnectTimeoutException",
        "SocketTimeoutException",
        "UnresolvedAddressException",
        "UnknownHostException",
        "ConnectException",
    )

    /** Verdadero si la falla (o alguna de sus causas) es de red y no del servidor. */
    fun isNetworkError(error: Throwable): Boolean {
        var current: Throwable? = error
        var depth = 0
        while (current != null && depth < 6) {
            if (current is IOException || current::class.simpleName in NETWORK_ERROR_NAMES) return true
            current = current.cause
            depth++
        }
        return false
    }

    /** Qué decirle a la persona cuando el servidor o la red rechazaron el inicio de sesión. */
    fun loginFailure(error: Throwable): String =
        if (isNetworkError(error)) NO_CONNECTION else WRONG_CREDENTIALS

    /**
     * Revisión previa del correo, antes de llamar al servidor. Devuelve null si parece válido.
     * Atrapa el error más común: terminar en ".con" en lugar de ".com".
     */
    fun emailProblem(email: String): String? {
        val text = email.trim()
        if (text.isEmpty()) return null
        if (!EMAIL_SHAPE.matches(text)) return "Escribe un correo válido, por ejemplo nombre@correo.com."
        if (text.endsWith(".con", ignoreCase = true)) return "El correo termina en \".con\". ¿Quisiste escribir \".com\"?"
        return null
    }
}
