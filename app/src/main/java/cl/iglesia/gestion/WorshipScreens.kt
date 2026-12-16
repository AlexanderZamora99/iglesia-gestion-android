package cl.iglesia.gestion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Cuánto falta para una fecha, en palabras cortas: "hoy", "mañana", "en 4 días", "en 1 semana", "en 2 meses".
 * Pura para poder probarla sin Android.
 */
internal fun untilLabel(date: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days <= 0L -> "hoy"
        days == 1L -> "mañana"
        days < 7L -> "en $days días"
        days < 30L -> (days / 7).let { if (it == 1L) "en 1 semana" else "en $it semanas" }
        else -> (days / 30).let { if (it == 1L) "en 1 mes" else "en $it meses" }
    }
}

/** La misma idea para la ventana del culto: "Hoy", "Mañana" o "Dentro de 4 días". */
internal fun untilSentence(date: LocalDate, today: LocalDate): String = when (val short = untilLabel(date, today)) {
    "hoy" -> "hoy"
    "mañana" -> "mañana"
    else -> "dentro de " + short.removePrefix("en ")
}

/**
 * Alabanza: dos pestañas. "Cultos" es la lista de los próximos cultos (el más cercano primero); al tocar uno se abre
 * una ventana con su fecha, hora, quién predica y dirige, cuánto falta y las canciones con su tono.
 * "Catálogo de canciones" es la lista compacta del catálogo; al tocar una canción se abre su ventana con todo lo demás.
 */
@Composable
fun WorshipScreen(
    activities: List<ChurchActivity>,
    members: List<Member>,
    songs: List<WorshipSong>,
    worshipSets: List<WorshipSet>,
    canManage: Boolean,
    onBack: (() -> Unit)? = null,
    onCreateSong: () -> Unit,
    onEditRepertoire: () -> Unit,
    submitting: Boolean = false,
    onOpenFile: (RecordFile) -> Unit = {},
    onAddSongFiles: (WorshipSong, List<PickedFile>) -> Unit = { _, _ -> },
    onDeleteSongFile: (RecordFile) -> Unit = {},
    onError: (String) -> Unit = {},
    onEditSong: (WorshipSong) -> Unit = {},
    onDeleteSong: (WorshipSong) -> Unit = {},
) {
    val today = LocalDate.now()
    var attachTo by remember { mutableStateOf<WorshipSong?>(null) }
    var deletingSong by remember { mutableStateOf<WorshipSong?>(null) }
    var deletingFile by remember { mutableStateOf<RecordFile?>(null) }
    val pickFiles = rememberFilePicker(
        onPicked = { files -> attachTo?.let { onAddSongFiles(it, files) } },
        onError = onError,
    )
    var showCatalog by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var openCultoId by rememberSaveable { mutableStateOf<String?>(null) }
    var openSongId by rememberSaveable { mutableStateOf<String?>(null) }
    val cultos = activities
        .filter { it.kind == ItemKind.Activity && it.category == ActivityTypes.CULTO && !it.date.isBefore(today) }
        .sortedWith(compareBy(ChurchActivity::date, ChurchActivity::time))
    val repertoire = worshipSets.ministryRepertoire()
    val inRepertoire = repertoire?.songs.orEmpty().associateBy { it.songId }
    val filteredSongs = songs.filter {
        it.title.contains(query.trim(), ignoreCase = true) || it.artist.contains(query.trim(), ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        onBack?.let { item { BackLink(it) } }
        item {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf(false to "Cultos", true to "Catálogo de canciones").forEachIndexed { index, (value, label) ->
                    SegmentedButton(
                        selected = showCatalog == value,
                        onClick = { showCatalog = value },
                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = Brand, activeContentColor = Color.White),
                    ) { Text(label, maxLines = 1) }
                }
            }
        }
        if (!showCatalog) {
            item {
                Text(
                    "Próximos cultos",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary,
                    modifier = Modifier.semantics { heading() },
                )
            }
            if (cultos.isEmpty()) {
                item { EmptyState("Sin cultos próximos", "Los cultos programados aparecerán aquí.", Icons.Outlined.Event) }
            } else {
                item {
                    AppCard(contentPadding = 0.dp) {
                        cultos.forEachIndexed { index, culto ->
                            if (index > 0) HorizontalDivider(color = MutedSurface)
                            CultoRow(culto, today, first = index == 0) { openCultoId = culto.id }
                        }
                    }
                }
            }
        } else {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextInput(
                        value = query,
                        onValueChange = { query = it },
                        label = "Buscar canción o artista",
                        modifier = Modifier.weight(1f),
                    )
                    if (canManage) {
                        Button(
                            onClick = onCreateSong,
                            colors = ButtonDefaults.buttonColors(containerColor = Brand),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nueva")
                        }
                    }
                }
            }
            if (songs.isNotEmpty()) {
                item {
                    val count = songs.count { it.id in inRepertoire }
                    Text(
                        (if (songs.size == 1) "1 canción" else "${songs.size} canciones") + " · $count en el repertorio",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
            if (filteredSongs.isEmpty()) {
                item {
                    EmptyState(
                        if (songs.isEmpty()) "Catálogo vacío" else "Sin coincidencias",
                        if (songs.isEmpty()) "Las canciones del ministerio aparecerán aquí." else "Prueba con otra búsqueda.",
                        Icons.Outlined.LibraryMusic,
                    )
                }
            } else {
                item {
                    AppCard(contentPadding = 0.dp) {
                        filteredSongs.forEachIndexed { index, song ->
                            if (index > 0) HorizontalDivider(color = MutedSurface)
                            SongRow(song, inRepertoire = song.id in inRepertoire) { openSongId = song.id }
                        }
                    }
                }
            }
        }
    }

    cultos.firstOrNull { it.id == openCultoId }?.let { culto ->
        CultoDialog(
            culto = culto,
            today = today,
            members = members,
            repertoire = repertoire,
            songs = songs,
            canManage = canManage,
            onOpenFile = onOpenFile,
            onAddSong = {
                openCultoId = null
                onEditRepertoire()
            },
            onDismiss = { openCultoId = null },
        )
    }
    songs.firstOrNull { it.id == openSongId }?.let { song ->
        SongDialog(
            song = song,
            position = inRepertoire[song.id]?.position,
            canManage = canManage,
            submitting = submitting,
            onOpenFile = onOpenFile,
            onAttach = {
                attachTo = song
                pickFiles()
            },
            onRemoveFile = { deletingFile = it },
            onEdit = {
                openSongId = null
                onEditSong(song)
            },
            onDelete = { deletingSong = song },
            onDismiss = { openSongId = null },
        )
    }

    deletingSong?.let { song ->
        ConfirmDialog(
            title = "¿Eliminar \"${song.title}\"?",
            message = "Se quitará del catálogo y del repertorio" +
                (if (song.files.isEmpty()) "" else ", junto con sus ${song.files.size} archivo(s)") +
                ". Esta acción no se puede deshacer.",
            confirmLabel = "Eliminar",
            destructive = true,
            onDismiss = { deletingSong = null },
            onConfirm = {
                deletingSong = null
                openSongId = null
                onDeleteSong(song)
            },
        )
    }
    deletingFile?.let { file ->
        ConfirmDialog(
            title = "¿Eliminar el archivo?",
            message = "\"${file.name}\" dejará de estar disponible para todos.",
            confirmLabel = "Eliminar",
            destructive = true,
            onDismiss = { deletingFile = null },
            onConfirm = {
                deletingFile = null
                onDeleteSongFile(file)
            },
        )
    }
}

private val MonthShort = DateTimeFormatter.ofPattern("MMM", AppLocale)
private val DayLong = DateTimeFormatter.ofPattern("d 'de' MMMM", AppLocale)
private val WeekDay = DateTimeFormatter.ofPattern("EEEE", AppLocale)

/** Fila de un culto: cuadrito con mes y día, nombre, día de la semana y hora, y cuánto falta. */
@Composable
private fun CultoRow(culto: ChurchActivity, today: LocalDate, first: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = "Ver el culto", onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.size(width = 48.dp, height = 52.dp).clip(RoundedCornerShape(12.dp)).background(if (first) Brand else BrandSurface),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val ink = if (first) Color.White else Brand
            Text(culto.date.format(MonthShort).replace(".", "").uppercase(AppLocale), color = ink, style = MaterialTheme.typography.labelSmall)
            Text(culto.date.dayOfMonth.toString(), color = ink, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(culto.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOf(culto.date.format(WeekDay).replaceFirstChar { it.titlecase(AppLocale) }, culto.time).filter(String::isNotBlank).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        Text(
            untilLabel(culto.date, today),
            style = MaterialTheme.typography.labelMedium,
            color = if (first) Brand else TextSecondary,
        )
    }
}

/** Fila de una canción del catálogo: nombre, artista (y si está en el repertorio) y su tono. */
@Composable
private fun SongRow(song: WorshipSong, inRepertoire: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = "Ver la canción", onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(Icons.Outlined.MusicNote, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val detail = listOfNotNull(song.artist.takeIf(String::isNotBlank), if (inRepertoire) "en el repertorio" else null)
            if (detail.isNotEmpty()) {
                Text(detail.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (song.defaultKey.isNotBlank()) Pill(song.defaultKey, Brand, BrandSurface)
    }
}

/** Ventana centrada y desplazable, con título y botón de cerrar. */
@Composable
private fun CenteredSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, tonalElevation = 0.dp, shadowElevation = 12.dp) {
            Column(
                Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextPrimary)
                    }
                }
                content()
            }
        }
    }
}

/** Fila "ícono + Etiqueta: valor" de las ventanas. */
@Composable
private fun InfoLine(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Brand, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            buildAnnotatedLabel(label, value),
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
        )
    }
}

private fun buildAnnotatedLabel(label: String, value: String) = androidx.compose.ui.text.buildAnnotatedString {
    pushStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold))
    append("$label: ")
    pop()
    append(value)
}

@Composable
private fun CultoDialog(
    culto: ChurchActivity,
    today: LocalDate,
    members: List<Member>,
    repertoire: WorshipSet?,
    songs: List<WorshipSong>,
    canManage: Boolean,
    onOpenFile: (RecordFile) -> Unit,
    onAddSong: () -> Unit,
    onDismiss: () -> Unit,
) {
    CenteredSheet(culto.date.format(DayLong), onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (culto.time.isNotBlank()) InfoLine(Icons.Outlined.Schedule, "Hora", culto.time)
            InfoLine(Icons.Outlined.Person, "Predica", members.find { it.id == culto.preacherId }?.name ?: "Sin asignar")
            InfoLine(Icons.Outlined.Mic, "Dirige", members.find { it.id == culto.worshipLeaderId }?.name ?: "Sin asignar")
            InfoLine(Icons.Outlined.Event, "Cuándo", "el ${culto.date.format(WeekDay)}, ${untilSentence(culto.date, today)}")
        }
        val count = repertoire?.songs?.size ?: 0
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Canciones", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f).semantics { heading() })
            Text(if (count == 1) "1 canción" else "$count canciones", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        RepertoireList(repertoire, songs, members, onOpenFile)
        if (canManage) {
            OutlinedButton(onClick = onAddSong, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Agregar canción del catálogo")
            }
        }
    }
}

@Composable
private fun SongDialog(
    song: WorshipSong,
    position: Int?,
    canManage: Boolean,
    submitting: Boolean,
    onOpenFile: (RecordFile) -> Unit,
    onAttach: () -> Unit,
    onRemoveFile: (RecordFile) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    CenteredSheet(song.title, onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (song.artist.isNotBlank()) InfoLine(Icons.Outlined.Person, "Artista", song.artist)
            if (song.defaultKey.isNotBlank()) InfoLine(Icons.Outlined.MusicNote, "Tono", song.defaultKey)
            InfoLine(
                Icons.Outlined.QueueMusic,
                "Repertorio",
                if (position != null) "canción $position del repertorio vigente" else "no está en el repertorio",
            )
        }
        if (song.referenceUrl.startsWith("https://")) {
            OutlinedButton(
                onClick = { runCatching { uriHandler.openUri(song.referenceUrl) } },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Escuchar versión de referencia")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Partituras y letra", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f).semantics { heading() })
            Text(if (song.files.size == 1) "1 archivo" else "${song.files.size} archivos", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        if (song.files.isEmpty()) {
            Text("Aún no hay archivos.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        song.files.forEach { file ->
            FileRow(
                name = file.name,
                contentType = file.contentType,
                size = file.sizeBytes,
                onOpen = { onOpenFile(file) },
                onRemove = if (canManage && !submitting) ({ onRemoveFile(file) }) else null,
            )
        }
        if (canManage) {
            TextButton(onClick = onAttach, enabled = !submitting) {
                Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Adjuntar partitura o letra")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onEdit, enabled = !submitting, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Editar") }
                OutlinedButton(onClick = onDelete, enabled = !submitting, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Eliminar", color = Danger)
                }
            }
        }
    }
}
