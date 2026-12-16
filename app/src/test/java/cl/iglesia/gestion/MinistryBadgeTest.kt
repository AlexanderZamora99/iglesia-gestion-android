package cl.iglesia.gestion

import org.junit.Assert.assertEquals
import org.junit.Test

class MinistryBadgeTest {
    private fun ministry(name: String, icon: String = "") = Ministry(
        id = "m", name = name, description = "", icon = icon, color = 0xFF172BDE, leaderIds = emptyList(),
    )

    @Test fun usesTheIconWhenThereIsOne() = assertEquals("♫", ministry("Alabanza", "♫").badge)
    @Test fun twoWordsGiveTwoInitials() = assertEquals("AV", ministry("Apoyo Visual").badge)
    @Test fun oneWordGivesItsFirstTwoLetters() = assertEquals("CO", ministry("Consolidación").badge)
}

class MinistryBadgeNumbersTest {
    @Test fun numbersAreSkipped() = assertEquals(
        "EJ",
        Ministry(id = "m", name = "Ministerio 1 Ejemplo", icon = "", color = 0xFF172BDE, leaderIds = emptyList(), description = "").badge,
    )
}
