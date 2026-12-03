package cl.iglesia.gestion

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Se llama igual que la clase de supabase-kt: SessionRecovery la reconoce por el nombre. */
private class UnauthorizedRestException : Exception("401")

class SessionRecoveryTest {
    @Test fun ioFailuresAreNetworkFailures() {
        assertTrue(SessionRecovery.isNetworkFailure(IOException("sin red")))
    }

    @Test fun networkFailureInsideACauseChainIsDetected() {
        assertTrue(SessionRecovery.isNetworkFailure(IllegalStateException("x", IOException("timeout"))))
    }

    @Test fun nullAndUnrelatedFailuresAreNotNetworkFailures() {
        assertFalse(SessionRecovery.isNetworkFailure(null))
        assertFalse(SessionRecovery.isNetworkFailure(IllegalArgumentException("otra cosa")))
    }

    @Test fun networkErrorsKeepTheSession() {
        assertEquals(SessionRecovery.Cause.Network, SessionRecovery.classify(IOException("sin red")))
    }

    @Test fun anUnauthorizedResponseIsATokenToRefresh() {
        assertEquals(SessionRecovery.Cause.TokenRefused, SessionRecovery.classify(UnauthorizedRestException()))
    }

    @Test fun aNetworkErrorWinsOverAnUnauthorizedCause() {
        // Si la causa real es la red, no se cierra la sesión aunque venga envuelta en un 401.
        val error = RuntimeException("envuelta", IOException("sin red"))
        assertEquals(SessionRecovery.Cause.Network, SessionRecovery.classify(error))
    }

    @Test fun anythingElseFollowsTheUsualRules() {
        assertEquals(SessionRecovery.Cause.Other, SessionRecovery.classify(IllegalStateException("cuenta inactiva")))
    }
}
