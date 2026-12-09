package cl.iglesia.gestion

import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StagingEditsTest {
    private val bogota = ZoneId.of("America/Bogota")

    private fun draft(
        category: String = ActivityTypes.LIBRE,
        classification: Classification = Classification.Ministry,
    ) = ActivityDraft(
        title = "  Ensayo general  ",
        description = "  Traer instrumentos ",
        date = LocalDate.of(2026, 12, 6),
        startTime = LocalTime.of(19, 0),
        endTime = LocalTime.of(21, 0),
        classification = classification,
        ministryId = "min-1",
        projectId = "proy-1",
        location = " Santuario ",
        category = category,
        worshipLeaderId = "dir-1",
        preacherId = "pre-1",
        assigneeIds = listOf("a", "b", "a"),
    )

    @Test fun activityEditTrimsTextAndKeepsDistinctResponsibles() {
        val edit = StagingEdits.activityEdit(draft(), bogota)
        assertEquals("Ensayo general", edit.title)
        assertEquals("Traer instrumentos", edit.description)
        assertEquals("Santuario", edit.location)
        assertEquals(listOf("a", "b"), edit.responsibles)
    }

    @Test fun activityEditBuildsStartAndEndOnTheSameDay() {
        val edit = StagingEdits.activityEdit(draft(), bogota)
        assertEquals(OffsetDateTime.of(2026, 12, 6, 19, 0, 0, 0, ZoneOffset.ofHours(-5)), edit.start)
        assertEquals(OffsetDateTime.of(2026, 12, 6, 21, 0, 0, 0, ZoneOffset.ofHours(-5)), edit.end)
    }

    @Test fun ministryIdTravelsOnlyWithMinistryClassification() {
        val ministerial = StagingEdits.activityEdit(draft(classification = Classification.Ministry), bogota)
        assertEquals("MINISTERIAL", ministerial.classification)
        assertEquals("min-1", ministerial.ministryId)
        assertNull(ministerial.projectId)

        val project = StagingEdits.activityEdit(draft(classification = Classification.Project), bogota)
        assertEquals("PROYECTO", project.classification)
        assertEquals("proy-1", project.projectId)
        assertNull(project.ministryId)

        val individual = StagingEdits.activityEdit(draft(classification = Classification.Individual), bogota)
        assertEquals("INDIVIDUAL", individual.classification)
        assertNull(individual.ministryId)
        assertNull(individual.projectId)
    }

    @Test fun preacherAndDirectorTravelOnlyForACulto() {
        val culto = StagingEdits.activityEdit(draft(category = ActivityTypes.CULTO), bogota)
        assertEquals("CULTO", culto.tipo)
        assertEquals("pre-1", culto.preacherId)
        assertEquals("dir-1", culto.worshipLeaderId)

        val other = StagingEdits.activityEdit(draft(category = ActivityTypes.ASEO), bogota)
        assertEquals("ASEO", other.tipo)
        assertNull(other.preacherId)
        assertNull(other.worshipLeaderId)
    }

    @Test fun taskEditMapsPriorityAndBlankInstructions() {
        val due = OffsetDateTime.of(2026, 12, 7, 18, 0, 0, 0, ZoneOffset.ofHours(-5))
        val edit = StagingEdits.taskEdit(
            TaskDraft(
                activityId = "act-1",
                title = " Afinar guitarras ",
                instructions = "   ",
                assigneeId = "u-1",
                dueAt = due,
                priority = "high",
                comments = "se ignora al editar",
            ),
        )
        assertEquals("Afinar guitarras", edit.title)
        assertNull(edit.instructions)
        assertEquals("ALTA", edit.priority)
        assertEquals(due, edit.dueAt)
        assertEquals("act-1", edit.activityId)
        assertEquals("u-1", edit.assigneeId)
    }

    @Test fun taskEditAllowsNoDueDate() {
        val edit = StagingEdits.taskEdit(
            TaskDraft("act-1", "Tarea", "Hacer algo", "u-1", null, "low", ""),
        )
        assertNull(edit.dueAt)
        assertEquals("BAJA", edit.priority)
        assertEquals("Hacer algo", edit.instructions)
    }

    @Test fun scopeIsAlwaysThisOne() {
        assertEquals("ESTA", StagingEdits.SCOPE_THIS)
    }

    @Test fun failureMessageShowsTheServerMessageInSpanish() {
        assertEquals(
            "La fecha y la hora son obligatorias.",
            StagingEdits.failureMessage("editar la tarea", "La fecha y la hora son obligatorias.\nURL: https://x/rest/v1/rpc/editar_tarea_completa"),
        )
        assertEquals(
            "No tienes permiso para editar esta tarea.",
            StagingEdits.failureMessage("editar la tarea", "No tienes permiso para editar esta tarea."),
        )
    }

    @Test fun failureMessageExplainsMissingPermissionWhenTheTextIsTechnical() {
        assertEquals(
            "No tienes permiso para editar la actividad.",
            StagingEdits.failureMessage("editar la actividad", "permission denied for function editar (42501)"),
        )
    }

    @Test fun failureMessageHidesTechnicalDetails() {
        val message = StagingEdits.failureMessage("editar la tarea", "Unable to resolve host dmdysvq.supabase.co")
        assertEquals("No se pudo editar la tarea. Revisa los datos y tu conexión e inténtalo de nuevo.", message)
        val violation = StagingEdits.failureMessage("editar la tarea", "Fila rechazada: violates check constraint tarea_x.")
        assertEquals("No se pudo editar la tarea. Revisa los datos y tu conexión e inténtalo de nuevo.", violation)
    }

    @Test fun failureMessageHandlesNullServerMessage() {
        assertTrue(StagingEdits.failureMessage("eliminar la actividad", null).startsWith("No se pudo eliminar la actividad."))
    }

    @Test fun deleteMessageMentionsTasksOfAnActivity() {
        assertEquals(
            "Se eliminará la actividad \"Culto\". No se puede deshacer.",
            StagingEdits.deleteMessage("Culto", isTask = false, taskCount = 0),
        )
        assertEquals(
            "Se eliminará la actividad \"Culto\" y su tarea. No se puede deshacer.",
            StagingEdits.deleteMessage("Culto", isTask = false, taskCount = 1),
        )
        assertEquals(
            "Se eliminará la actividad \"Culto\" y sus 3 tareas. No se puede deshacer.",
            StagingEdits.deleteMessage("Culto", isTask = false, taskCount = 3),
        )
    }

    @Test fun deleteMessageForATaskMentionsComments() {
        assertEquals(
            "Se eliminará la tarea \"Afinar\" y sus comentarios. No se puede deshacer.",
            StagingEdits.deleteMessage("Afinar", isTask = true, taskCount = 0),
        )
    }
}
