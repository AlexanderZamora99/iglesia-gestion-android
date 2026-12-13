package cl.iglesia.gestion

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationTest {
    private fun member(role: String, ministryIds: List<String> = emptyList()) = Member(
        id = "u1",
        name = "Persona",
        role = role,
        initials = "P",
        email = "p@correo.com",
        ministryIds = ministryIds,
    )

    private fun service(
        category: String = ActivityTypes.CULTO,
        kind: ItemKind = ItemKind.Activity,
        preacherId: String? = null,
        worshipLeaderId: String? = null,
    ) = ChurchActivity(
        id = "a1",
        title = "Culto",
        description = "",
        date = LocalDate.of(2026, 12, 6),
        time = "19:00",
        endTime = "21:00",
        ministryId = null,
        location = "",
        status = "pending",
        kind = kind,
        category = category,
        preacherId = preacherId,
        worshipLeaderId = worshipLeaderId,
    )

    @Test fun pastorSeesFiveTabsInTheWebOrder() {
        val tabs = AppNavigation.visibleTabs(member(Roles.PASTOR), canViewWorship = true)
        assertEquals(
            listOf(AppTab.Schedule, AppTab.MySchedule, AppTab.Ministries, AppTab.Worship, AppTab.Projects),
            tabs,
        )
    }

    @Test fun aNormalLeaderWithoutWorshipAccessSeesFourTabs() {
        val tabs = AppNavigation.visibleTabs(member(Roles.LEADER), canViewWorship = false)
        assertEquals(listOf(AppTab.Schedule, AppTab.MySchedule, AppTab.Ministries, AppTab.Projects), tabs)
    }

    @Test fun usersIsNeverInTheBar() {
        assertFalse(AppTab.Users in AppNavigation.visibleTabs(member(Roles.PASTOR), canViewWorship = true))
        assertFalse(AppTab.Users in AppNavigation.visibleTabs(member(Roles.MINISTRY_LEADER), canViewWorship = true))
        assertFalse(AppTab.Users in AppNavigation.visibleTabs(member(Roles.LEADER), canViewWorship = true))
    }

    @Test fun theAccountPageIsNeverInTheBar() {
        assertFalse(AppTab.More in AppNavigation.visibleTabs(member(Roles.PASTOR), canViewWorship = true))
    }

    @Test fun thePastorAlwaysSeesWorship() {
        assertTrue(AppNavigation.canViewWorship(member(Roles.PASTOR), "w1", emptyList()))
    }

    @Test fun membersOfTheWorshipMinistrySeeWorship() {
        assertTrue(AppNavigation.canViewWorship(member(Roles.LEADER, listOf("w1")), "w1", emptyList()))
        assertFalse(AppNavigation.canViewWorship(member(Roles.LEADER, listOf("x9")), "w1", emptyList()))
    }

    @Test fun thePreacherOrWorshipDirectorOfAServiceSeesWorship() {
        val me = member(Roles.LEADER)
        assertTrue(AppNavigation.canViewWorship(me, "w1", listOf(service(preacherId = "u1"))))
        assertTrue(AppNavigation.canViewWorship(me, "w1", listOf(service(worshipLeaderId = "u1"))))
    }

    @Test fun otherActivityTypesAndTasksDoNotGrantWorshipAccess() {
        val me = member(Roles.LEADER)
        assertFalse(AppNavigation.canViewWorship(me, "w1", listOf(service(category = ActivityTypes.ENSAYO, preacherId = "u1"))))
        assertFalse(AppNavigation.canViewWorship(me, "w1", listOf(service(kind = ItemKind.Task, preacherId = "u1"))))
    }

    @Test fun withoutAWorshipMinistryOnlyServiceParticipantsGetAccess() {
        assertFalse(AppNavigation.canViewWorship(member(Roles.LEADER, listOf("w1")), null, emptyList()))
    }

    @Test fun aSavedTabThatNoLongerExistsFallsBackToTheLanding() {
        val tabs = AppNavigation.visibleTabs(member(Roles.LEADER), canViewWorship = false)
        assertEquals(AppNavigation.landing, AppNavigation.resolve(AppTab.Users, tabs))
        assertEquals(AppNavigation.landing, AppNavigation.resolve(AppTab.Worship, tabs))
    }

    @Test fun anAvailableTabOrTheAccountPageIsKept() {
        val tabs = AppNavigation.visibleTabs(member(Roles.LEADER), canViewWorship = false)
        assertEquals(AppTab.Projects, AppNavigation.resolve(AppTab.Projects, tabs))
        assertEquals(AppTab.More, AppNavigation.resolve(AppTab.More, tabs))
    }

    @Test fun usersIsKeptOnlyForWhoManagesUsers() {
        val tabs = AppNavigation.visibleTabs(member(Roles.PASTOR), canViewWorship = true)
        assertEquals(AppTab.Users, AppNavigation.resolve(AppTab.Users, tabs, canManageUsers = true))
        assertEquals(AppNavigation.landing, AppNavigation.resolve(AppTab.Users, tabs, canManageUsers = false))
    }

    @Test fun theLandingIsMySchedule() {
        assertEquals(AppTab.MySchedule, AppNavigation.landing)
    }
}
