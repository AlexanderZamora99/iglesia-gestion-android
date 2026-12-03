package cl.iglesia.gestion

import java.io.IOException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthMessagesTest {
    @Test fun ioFailuresAreNetworkErrors() {
        assertTrue(AuthMessages.isNetworkError(IOException("sin red")))
        assertTrue(AuthMessages.isNetworkError(UnknownHostException("host")))
    }

    @Test fun networkErrorsInsideACauseChainAreDetected() {
        val wrapped = IllegalStateException("fallo al iniciar", IOException("timeout"))
        assertTrue(AuthMessages.isNetworkError(wrapped))
    }

    @Test fun unrelatedFailuresAreNotNetworkErrors() {
        assertFalse(AuthMessages.isNetworkError(IllegalArgumentException("credenciales")))
        assertFalse(AuthMessages.isNetworkError(RuntimeException("otra cosa")))
    }

    @Test fun loginFailureDistinguishesNetworkFromCredentials() {
        assertEquals(AuthMessages.NO_CONNECTION, AuthMessages.loginFailure(IOException("sin red")))
        assertEquals(AuthMessages.WRONG_CREDENTIALS, AuthMessages.loginFailure(IllegalStateException("400")))
    }

    @Test fun validEmailsHaveNoProblem() {
        assertNull(AuthMessages.emailProblem("persona@gmail.com"))
        assertNull(AuthMessages.emailProblem("  persona@correounivalle.edu.co  "))
    }

    @Test fun emptyEmailIsLeftToTheRequiredFieldCheck() {
        assertNull(AuthMessages.emailProblem(""))
        assertNull(AuthMessages.emailProblem("   "))
    }

    @Test fun malformedEmailsAreReported() {
        assertEquals("Escribe un correo válido, por ejemplo nombre@correo.com.", AuthMessages.emailProblem("persona"))
        assertEquals("Escribe un correo válido, por ejemplo nombre@correo.com.", AuthMessages.emailProblem("persona@"))
        assertEquals("Escribe un correo válido, por ejemplo nombre@correo.com.", AuthMessages.emailProblem("persona@gmail"))
    }

    @Test fun dotConTypoSuggestsDotCom() {
        val message = AuthMessages.emailProblem("usuario@gmail.con")
        assertTrue(message != null && message.contains(".com"))
    }
}
