package cl.iglesia.gestion

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WorshipDatesTest {
    private val today = LocalDate.of(2026, 12, 13)

    @Test fun shortLabels() {
        assertEquals("hoy", untilLabel(today, today))
        assertEquals("mañana", untilLabel(today.plusDays(1), today))
        assertEquals("en 4 días", untilLabel(today.plusDays(4), today))
        assertEquals("en 1 semana", untilLabel(today.plusDays(7), today))
        assertEquals("en 2 semanas", untilLabel(today.plusDays(14), today))
        assertEquals("en 1 mes", untilLabel(today.plusDays(31), today))
        assertEquals("en 3 meses", untilLabel(today.plusDays(95), today))
    }

    @Test fun sentenceForTheCultoWindow() {
        assertEquals("dentro de 4 días", untilSentence(today.plusDays(4), today))
        assertEquals("dentro de 1 semana", untilSentence(today.plusDays(8), today))
        assertEquals("mañana", untilSentence(today.plusDays(1), today))
    }
}

