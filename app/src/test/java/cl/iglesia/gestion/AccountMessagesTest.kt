package cl.iglesia.gestion

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MainActivity trata como "cuenta rechazada" (y cierra la sesión mostrando el mensaje) todo error cuyo texto
 * empieza con "Esta cuenta". Estas pruebas protegen ese acuerdo: si un mensaje cambia de comienzo, una
 * cuenta sin acceso pasaría a mostrarse como un problema de conexión.
 */
class AccountMessagesTest {
    @Test fun missingProfileMessageIsTreatedAsARejectedAccount() {
        assertTrue(StagingAccounts.MISSING_PROFILE.startsWith("Esta cuenta"))
    }

    @Test fun inactiveAccountMessageIsTreatedAsARejectedAccount() {
        val message = StagingAccounts.accessProblem("INACTIVO")
        assertNotNull(message)
        assertTrue(message!!.startsWith("Esta cuenta"))
    }
}
