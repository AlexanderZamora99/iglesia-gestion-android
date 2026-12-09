package cl.iglesia.gestion

import java.time.OffsetDateTime
import java.time.ZoneId

/**
 * Funciones puras para editar y borrar actividades y tareas con los RPC de CMAA
 * (`editar_actividad_completa`, `editar_tarea_completa`, `eliminar_actividad`, `eliminar_tarea`).
 *
 * La app todavía no crea series repetidas, así que siempre se usa el alcance `ESTA`: se cambia o se
 * borra solo el elemento elegido, aunque pertenezca a una serie creada en la web.
 */
object StagingEdits {

    /** Alcance de los RPC: solo el elemento elegido (el otro valor, `SIGUIENTES`, afecta a la serie). */
    const val SCOPE_THIS = "ESTA"

    /** Parámetros de `editar_actividad_completa`, ya traducidos a los valores de la base de datos. */
    data class ActivityEdit(
        val title: String,
        val tipo: String,
        val classification: String,
        val projectId: String?,
        val ministryId: String?,
        val description: String,
        val location: String,
        val start: OffsetDateTime,
        val end: OffsetDateTime,
        val responsibles: List<String>,
        val preacherId: String?,
        val worshipLeaderId: String?,
    )

    /**
     * Misma regla que al crear: el ministerio solo viaja con la clasificación Ministerio, el proyecto solo
     * con Proyecto, y el predicador y el director solo si es un culto.
     */
    fun activityEdit(draft: ActivityDraft, zone: ZoneId): ActivityEdit {
        val culto = draft.category == ActivityTypes.CULTO
        return ActivityEdit(
            title = draft.title.trim(),
            tipo = StagingMappings.activityTypeToStaging(draft.category),
            classification = StagingMappings.classificationToStaging(draft.classification),
            projectId = draft.projectId.takeIf { draft.classification == Classification.Project },
            ministryId = draft.ministryId.takeIf { draft.classification == Classification.Ministry },
            description = draft.description.trim(),
            location = draft.location.trim(),
            start = StagingActivities.combine(draft.date, draft.startTime, zone),
            end = StagingActivities.combine(draft.date, draft.endTime, zone),
            responsibles = draft.assigneeIds.distinct(),
            preacherId = draft.preacherId.takeIf { culto },
            worshipLeaderId = draft.worshipLeaderId.takeIf { culto },
        )
    }

    /** Parámetros de `editar_tarea_completa`. */
    data class TaskEdit(
        val title: String,
        val instructions: String?,
        val priority: String,
        val dueAt: OffsetDateTime?,
        val activityId: String,
        val assigneeId: String,
    )

    fun taskEdit(draft: TaskDraft): TaskEdit = TaskEdit(
        title = draft.title.trim(),
        instructions = draft.instructions.trim().ifBlank { null },
        priority = StagingMappings.priorityToStaging(draft.priority),
        dueAt = draft.dueAt,
        activityId = draft.activityId,
        assigneeId = draft.assigneeId,
    )

    /**
     * Mensaje para el usuario cuando falla el RPC. [serverMessage] es el texto de un error del servidor: sus
     * RPC responden con una frase en español pensada para mostrarse ("La fecha y la hora son obligatorias."),
     * que llega en la primera línea. Si no se ve como esa frase (o no hay), se explica de forma general sin
     * mostrar detalles técnicos.
     */
    fun failureMessage(action: String, serverMessage: String?): String {
        val text = serverMessage.orEmpty()
        val firstLine = text.lineSequence().firstOrNull().orEmpty().trim()
        return when {
            looksLikeUserMessage(firstLine) -> firstLine
            "42501" in text || text.contains("permission denied", ignoreCase = true) ->
                "No tienes permiso para $action."
            else -> "No se pudo $action. Revisa los datos y tu conexión e inténtalo de nuevo."
        }
    }

    private val technicalWords = listOf("permission denied", "function", "violates", "relation", "column", "syntax", "exception", "http")

    /** Una frase corta en español que empieza con mayúscula y termina en punto, sin palabras técnicas. */
    private fun looksLikeUserMessage(line: String): Boolean =
        line.length in 8..160 &&
            line.first().isUpperCase() &&
            line.endsWith(".") &&
            technicalWords.none { line.contains(it, ignoreCase = true) }

    /** Texto de confirmación al borrar; una actividad se lleva sus tareas. */
    fun deleteMessage(title: String, isTask: Boolean, taskCount: Int): String = when {
        isTask -> "Se eliminará la tarea \"$title\" y sus comentarios. No se puede deshacer."
        taskCount == 1 -> "Se eliminará la actividad \"$title\" y su tarea. No se puede deshacer."
        taskCount > 1 -> "Se eliminará la actividad \"$title\" y sus $taskCount tareas. No se puede deshacer."
        else -> "Se eliminará la actividad \"$title\". No se puede deshacer."
    }
}
