package cl.iglesia.gestion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.Badge
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun MoreScreen(
    member: Member,
    ministries: List<Ministry>,
    unreadNotifications: Int,
    onRecords: () -> Unit,
    onNotifications: () -> Unit,
    onChangePassword: () -> Unit,
    onPrivacy: () -> Unit,
    onLogout: () -> Unit,
    activeMembers: Int? = null,
    onUsers: () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(member.initials, size = 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(member.name, style = MaterialTheme.typography.titleMedium)
                        val myMinistries = ministries.filter { it.id in member.ministryIds }
                        Text(
                            buildString {
                                append(member.role)
                                if (myMinistries.isNotEmpty()) {
                                    append(" · ")
                                    append(myMinistries.joinToString { it.shortName + if (it.id in member.ledMinistryIds) " (líder)" else "" })
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        if (member.email.isNotBlank()) Text(member.email, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }
        // Administración: solo quien administra usuarios (activeMembers != null). Usuarios ya no va en la barra.
        if (activeMembers != null) {
            item {
                MoreGroup(
                    "Administración",
                    listOf(
                        MoreEntry(
                            Icons.Outlined.Groups,
                            "Usuarios",
                            if (activeMembers == 1) "1 miembro" else "$activeMembers miembros",
                            onClick = onUsers,
                        ),
                    ),
                )
            }
        }
        item {
            MoreGroup(
                "Reuniones",
                listOf(
                    MoreEntry(Icons.Outlined.Description, "Registros de reuniones", "Resúmenes, archivos y presentaciones", onClick = onRecords),
                ),
            )
        }
        item {
            MoreGroup(
                "Ajustes",
                listOf(
                    MoreEntry(
                        Icons.Outlined.NotificationsNone,
                        "Avisos",
                        if (unreadNotifications == 0) "No tienes avisos sin leer" else "$unreadNotifications avisos sin leer",
                        badge = unreadNotifications,
                        onClick = onNotifications,
                    ),
                    MoreEntry(Icons.Outlined.Lock, "Cambiar mi contraseña", "Actualiza la contraseña de tu cuenta", onClick = onChangePassword),
                    MoreEntry(Icons.Outlined.PrivacyTip, "Privacidad y datos", "Políticas, licencias y eliminación de tu cuenta", onClick = onPrivacy),
                ),
            )
        }
        item {
            MoreGroup(
                null,
                listOf(
                    MoreEntry(Icons.AutoMirrored.Outlined.Logout, "Cerrar sesión", "Salir de tu cuenta en este dispositivo", tint = Danger, onClick = onLogout),
                ),
            )
        }
    }
}

private data class MoreEntry(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val badge: Int = 0,
    val tint: Color = BrandLight,
    val onClick: () -> Unit,
)

/** Opciones agrupadas bajo un título corto, en una sola tarjeta con separadores. */
@Composable
private fun MoreGroup(title: String?, entries: List<MoreEntry>) {
    Column {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
        }
        val shape = RoundedCornerShape(16.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color.White)
                .border(1.dp, CardBorder, shape),
        ) {
            entries.forEachIndexed { index, entry ->
                if (index > 0) HorizontalDivider(color = CardBorder, modifier = Modifier.padding(start = 70.dp))
                val danger = entry.tint == Danger
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = entry.onClick)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(entry.icon, tint = entry.tint, container = if (danger) DangerSurface else BrandSurface)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.title, style = MaterialTheme.typography.titleSmall, color = if (danger) Danger else TextPrimary)
                        Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    if (entry.badge > 0) {
                        Badge(containerColor = Danger) { Text(entry.badge.toString()) }
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted)
                }
            }
        }
    }
}

// Alabanza ---------------------------------------------------------------------------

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
    var attachTo by androidx.compose.runtime.remember { mutableStateOf<WorshipSong?>(null) }
    var deletingSong by androidx.compose.runtime.remember { mutableStateOf<WorshipSong?>(null) }
    var deletingFile by androidx.compose.runtime.remember { mutableStateOf<RecordFile?>(null) }
    val pickFiles = rememberFilePicker(
        onPicked = { files -> attachTo?.let { onAddSongFiles(it, files) } },
        onError = onError,
    )
    var showCatalog by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val cultos = activities.filter {
        it.kind == ItemKind.Activity && it.category == ActivityTypes.CULTO && !it.date.isBefore(today)
    }
    var selectedCultoId by rememberSaveable { mutableStateOf<String?>(null) }
    val culto = cultos.firstOrNull { it.id == selectedCultoId } ?: cultos.firstOrNull()
    val repertoire = worshipSets.ministryRepertoire()
    val uriHandler = LocalUriHandler.current
    val filteredSongs = songs.filter {
        it.title.contains(query.trim(), ignoreCase = true) || it.artist.contains(query.trim(), ignoreCase = true)
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Como pestaña no lleva "volver".
            onBack?.let { item { BackLink(it) } }
            item { ScreenHeader("Ministerio de Alabanza", "Alabanza") }
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(false to "Repertorio", true to "Catálogo").forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = showCatalog == value,
                            onClick = { showCatalog = value },
                            shape = SegmentedButtonDefaults.itemShape(index, 2),
                            colors = SegmentedButtonDefaults.colors(activeContainerColor = BrandContainer, activeContentColor = Brand),
                        ) { Text(label) }
                    }
                }
            }
            if (!showCatalog) {
                // Repertorio único y reutilizable: no depende de que haya cultos programados.
                item {
                    SectionHeader(
                        "Repertorio vigente",
                        actionLabel = if (canManage) (if (repertoire == null) "Crear" else "Editar") else null,
                        onAction = onEditRepertoire,
                    )
                }
                item {
                    AppCard {
                        RepertoireList(repertoire, songs, members, onOpenFile)
                    }
                }
                if (cultos.isNotEmpty()) {
                    item { SectionHeader("Próximos cultos") }
                    if (cultos.size > 1) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(cultos, key = { it.id }) { option ->
                                    FilterChip(
                                        selected = option.id == culto?.id,
                                        onClick = { selectedCultoId = option.id },
                                        label = { Text(option.date.relativeLabel()) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandContainer, selectedLabelColor = Brand),
                                    )
                                }
                            }
                        }
                    }
                    culto?.let { current ->
                        item {
                            AppCard(containerColor = Brand) {
                                Text("CULTO", style = MaterialTheme.typography.labelSmall, color = Gold)
                                Spacer(Modifier.height(4.dp))
                                Text(current.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text(
                                    "${current.date.longLabel()} · ${current.time}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Predica: ${members.find { it.id == current.preacherId }?.name ?: "Sin asignar"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Text(
                                    "Dirige alabanza: ${members.find { it.id == current.worshipLeaderId }?.name ?: "Sin asignar"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            } else {
                item { TextInput(value = query, onValueChange = { query = it }, label = "Buscar canción o artista") }
                if (filteredSongs.isEmpty()) {
                    item {
                        EmptyState(
                            if (songs.isEmpty()) "Catálogo vacío" else "Sin coincidencias",
                            if (songs.isEmpty()) "Las canciones del ministerio aparecerán aquí." else "Prueba con otra búsqueda.",
                            Icons.Outlined.LibraryMusic,
                        )
                    }
                }
                items(filteredSongs, key = { it.id }) { song ->
                    AppCard(contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Outlined.MusicNote, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (song.artist.isNotBlank()) Text(song.artist, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Pill("Tono ${song.defaultKey}", Brand, BrandSurface)
                        }
                        if (song.referenceUrl.startsWith("https://")) {
                            TextButton(onClick = { runCatching { uriHandler.openUri(song.referenceUrl) } }) { Text("Escuchar versión de referencia") }
                        }
                        song.files.forEach { file ->
                            FileRow(
                                name = file.name,
                                contentType = file.contentType,
                                size = file.sizeBytes,
                                onOpen = { onOpenFile(file) },
                                onRemove = if (canManage && !submitting) ({ deletingFile = file }) else null,
                            )
                        }
                        if (canManage) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = {
                                    attachTo = song
                                    pickFiles()
                                },
                                enabled = !submitting,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            ) {
                                Icon(Icons.Outlined.AttachFile, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Adjuntar partitura o letra")
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.OutlinedButton(
                                    onClick = { onEditSong(song) },
                                    enabled = !submitting,
                                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                                ) { Text("Editar") }
                                androidx.compose.material3.OutlinedButton(
                                    onClick = { deletingSong = song },
                                    enabled = !submitting,
                                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                                ) { Text("Eliminar", color = Danger) }
                            }
                        }
                    }
                }
            }
            // Espacio para que el botón flotante no tape la última tarjeta.
            item { Spacer(Modifier.height(88.dp)) }
        }
        if (canManage && showCatalog) {
            ExtendedFloatingActionButton(
                onClick = onCreateSong,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Agregar canción") },
                containerColor = Brand,
                contentColor = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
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

// Personal -----------------------------------------------------------------------------

@Composable
fun PersonnelScreen(
    currentMember: Member,
    members: List<Member>,
    ministries: List<Ministry>,
    onBack: (() -> Unit)? = null,
    onEdit: (Member) -> Unit,
    onCreate: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var roleFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var showInactive by rememberSaveable { mutableStateOf(true) }
    val filtered = members.filter {
        (it.name.contains(query.trim(), ignoreCase = true) || it.email.contains(query.trim(), ignoreCase = true)) &&
            (roleFilter == null || it.role == roleFilter) &&
            (showInactive || it.active)
    }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ScreenPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        onBack?.let { item { BackLink(it) } }
        item {
            // El nombre de la sección ya va en la barra azul; aquí queda solo la ayuda.
            Text(
                if (currentMember.isPastor) "Crea cuentas y toca a una persona para gestionar su rol, ministerios y acceso." else "Personas visibles según tus permisos.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
        if (currentMember.isPastor) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "Activas" to members.count { it.active },
                        "Inactivas" to members.count { !it.active },
                        "Pastores" to members.count { it.isPastor && it.active },
                    ).forEach { (label, value) ->
                        AppCard(Modifier.weight(1f), contentPadding = 12.dp) {
                            Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = Brand)
                            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
        item { TextInput(value = query, onValueChange = { query = it }, label = if (currentMember.isPastor) "Buscar por nombre o correo" else "Buscar persona") }
        if (currentMember.isPastor) {
            item { SwitchRow("Mostrar cuentas inactivas", showInactive, { showInactive = it }) }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf<String?>(null) + Roles.all) { role ->
                    FilterChip(
                        selected = roleFilter == role,
                        onClick = { roleFilter = role },
                        label = { Text(role ?: "Todos") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandContainer, selectedLabelColor = Brand),
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item { EmptyState("Sin resultados", "No hay personas que coincidan con la búsqueda.", Icons.Outlined.PersonAddAlt) }
        }
        items(filtered, key = { it.id }) { person ->
            val personMinistries = ministries.filter { it.id in person.ministryIds }
            val accent = personMinistries.firstOrNull()?.color?.toColor() ?: BrandLight
            AppCard(onClick = if (currentMember.isPastor) ({ onEdit(person) }) else null, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(person.initials, accent, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(person.name, style = MaterialTheme.typography.titleSmall)
                        Text(person.role, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text(
                            personMinistries.joinToString { it.shortName }.ifBlank { "Sin ministerio" },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (currentMember.isPastor && person.email.isNotBlank()) {
                            Text(
                                person.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (!person.active) Pill("Inactiva", Danger, DangerSurface)
                    if (currentMember.isPastor) Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted)
                }
            }
        }
    }
    if (currentMember.isPastor) {
        ExtendedFloatingActionButton(
            onClick = onCreate,
            icon = { Icon(Icons.Outlined.PersonAddAlt, contentDescription = null) },
            text = { Text("Nueva cuenta") },
            containerColor = Brand,
            contentColor = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
    }
}

// Avisos ---------------------------------------------------------------------------------

@Composable
fun NotificationsScreen(
    notifications: List<ChurchNotification>,
    submitting: Boolean,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    val unreadCount = notifications.count { !it.read }
    // Filtro: "Sin leer" o "Todos". Arranca en "Sin leer" si hay algo pendiente.
    var onlyUnread by rememberSaveable { mutableStateOf(unreadCount > 0) }
    val shown = if (onlyUnread) notifications.filter { !it.read } else notifications
    val today = LocalDate.now()
    val groups = shown.groupBy { it.dayGroup(today) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { BackLink(onBack) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = onlyUnread,
                    onClick = { onlyUnread = true },
                    label = { Text(if (unreadCount > 0) "Sin leer ($unreadCount)" else "Sin leer") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand, selectedLabelColor = Color.White),
                )
                FilterChip(
                    selected = !onlyUnread,
                    onClick = { onlyUnread = false },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Brand, selectedLabelColor = Color.White),
                )
                Spacer(Modifier.weight(1f))
                if (unreadCount > 0) {
                    TextButton(onClick = onMarkAllRead, enabled = !submitting) { Text("Marcar todo leído") }
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                EmptyState(
                    if (onlyUnread) "Estás al día" else "Sin avisos",
                    if (onlyUnread) "No tienes avisos sin leer." else "Las notificaciones dirigidas a tu cuenta aparecerán aquí.",
                    Icons.Outlined.NotificationsNone,
                )
            }
        }
        NoticeDay.entries.forEach { day ->
            val dayItems = groups[day].orEmpty()
            if (dayItems.isNotEmpty()) {
                item(key = "d-" + day.name) {
                    Text(
                        day.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp).semantics { heading() },
                    )
                }
                item(key = "c-" + day.name) {
                    // Una sola tarjeta por día, con filas de dos líneas separadas por una raya fina.
                    AppCard(contentPadding = 0.dp) {
                        dayItems.forEachIndexed { index, notification ->
                            if (index > 0) HorizontalDivider(color = MutedSurface)
                            NotificationRow(notification, submitting, onMarkRead, onOpenItem)
                        }
                    }
                }
            }
        }
    }
}

/** Grupos por día de los avisos. */
private enum class NoticeDay(val title: String) { Today("Hoy"), Yesterday("Ayer"), Week("Esta semana"), Older("Anteriores") }

private fun ChurchNotification.dayGroup(today: LocalDate): NoticeDay {
    val day = createdAt?.atZoneSameInstant(java.time.ZoneId.systemDefault())?.toLocalDate() ?: return NoticeDay.Older
    return when {
        day == today -> NoticeDay.Today
        day == today.minusDays(1) -> NoticeDay.Yesterday
        day.isAfter(today.minusDays(7)) -> NoticeDay.Week
        else -> NoticeDay.Older
    }
}

@Composable
private fun NotificationRow(
    notification: ChurchNotification,
    submitting: Boolean,
    onMarkRead: (String) -> Unit,
    onOpenItem: (String) -> Unit,
) {
    val icon = when (notification.kind) {
        NotificationKind.Assignment -> Icons.Outlined.PersonAddAlt
        NotificationKind.Schedule -> Icons.Outlined.Event
        NotificationKind.System -> Icons.Outlined.Campaign
    }
    val itemId = notification.itemId
    val clickable = !submitting && !(notification.read && itemId == null)
    Row(
        Modifier
            .fillMaxWidth()
            .then(
                if (clickable) {
                    Modifier.clickable(onClickLabel = if (itemId != null) "Abrir" else "Marcar como leído") {
                        if (!notification.read) onMarkRead(notification.id)
                        itemId?.let(onOpenItem)
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tint = if (notification.read) TextMuted else Brand, container = if (notification.read) MutedSurface else BrandSurface, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                notification.message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (notification.read) FontWeight.Normal else FontWeight.SemiBold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(notification.kind.label(), notification.createdAt?.relativeLabel()).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!notification.read) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(8.dp).clip(CircleShape).background(Brand).semantics { contentDescription = "Sin leer" })
        }
    }
}

private fun NotificationKind.label(): String = when (this) {
    NotificationKind.Assignment -> "Asignación"
    NotificationKind.Schedule -> "Agenda"
    NotificationKind.System -> "Sistema"
}
