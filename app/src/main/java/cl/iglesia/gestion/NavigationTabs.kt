package cl.iglesia.gestion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pestañas de la barra inferior: las mismas de la web CMAA en el celular. [More] no sale en la barra: es la
 * página "Mi cuenta" (avisos, registros de reuniones, contraseña, privacidad y cerrar sesión), a la que se
 * entra desde la campana y desde el menú del avatar.
 */
enum class AppTab(val label: String, val icon: ImageVector) {
    Schedule("Cronograma", Icons.Outlined.CalendarMonth),
    MySchedule("Mi cron.", Icons.Outlined.EventAvailable),
    Ministries("Ministerios", Icons.Outlined.Groups),
    Worship("Alabanza", Icons.Outlined.LibraryMusic),
    Users("Usuarios", Icons.Outlined.Person),
    Projects("Proyectos", Icons.Outlined.Work),
    More("Mi cuenta", Icons.Outlined.Person),
}

/** Qué pestañas ve cada persona. Son funciones puras para poder probarlas sin Android. */
internal object AppNavigation {
    /** Pantalla de entrada: la web aterriza en "Mi cronograma" para todos. */
    val landing = AppTab.MySchedule

    /**
     * Misma regla de la web (songCatalogGuard): ve Alabanza el Pastor, quien es del ministerio de alabanza y quien
     * es predicador o director de alabanza de algún culto.
     */
    fun canViewWorship(member: Member, worshipMinistryId: String?, activities: List<ChurchActivity>): Boolean = when {
        member.isPastor -> true
        worshipMinistryId != null && worshipMinistryId in member.ministryIds -> true
        else -> activities.any {
            it.kind == ItemKind.Activity && it.category == ActivityTypes.CULTO &&
                (it.preacherId == member.id || it.worshipLeaderId == member.id)
        }
    }

    /**
     * Pestañas de la barra, en el orden de la web. Usuarios no va en la barra: el Pastor/Administrador entra
     * desde Mi cuenta → Administración.
     */
    fun visibleTabs(member: Member, canViewWorship: Boolean): List<AppTab> = buildList {
        add(AppTab.Schedule)
        add(AppTab.MySchedule)
        add(AppTab.Ministries)
        if (canViewWorship) add(AppTab.Worship)
        add(AppTab.Projects)
    }

    /**
     * Si la pestaña guardada ya no existe para este rol, se vuelve a la de entrada. "Mi cuenta" siempre vale, y
     * Usuarios solo para quien administra usuarios.
     */
    fun resolve(current: AppTab, tabs: List<AppTab>, canManageUsers: Boolean = false): AppTab = when {
        current == AppTab.More || current in tabs -> current
        current == AppTab.Users && canManageUsers -> current
        else -> landing
    }

    /** Título de la barra superior: dice en qué sección está la persona. */
    fun title(tab: AppTab): String = when (tab) {
        AppTab.MySchedule -> "Mi cronograma"
        else -> tab.label
    }
}

/**
 * Barra inferior como la de la web: íconos de contorno, la pestaña activa en azul con una barra dorada corta
 * arriba, y una franja azul bajo la barra (la zona de los gestos).
 */
@Composable
internal fun WebBottomBar(tabs: List<AppTab>, current: AppTab, onSelect: (AppTab) -> Unit) {
    Surface(color = Color.White, shadowElevation = 6.dp) {
        Column(Modifier.fillMaxWidth()) {
            HorizontalDivider(color = CardBorder)
            Row(Modifier.fillMaxWidth()) {
                tabs.forEach { tab ->
                    WebTab(tab, selected = tab == current, modifier = Modifier.weight(1f)) { onSelect(tab) }
                }
            }
            Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars).background(Brand))
        }
    }
}

@Composable
private fun WebTab(tab: AppTab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = if (selected) Brand else TextSecondary
    Column(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = tab.label
                role = Role.Tab
                this.selected = selected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                .background(if (selected) Gold else Color.Transparent),
        )
        Spacer(Modifier.height(7.dp))
        Icon(tab.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            tab.label,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            modifier = Modifier.padding(horizontal = 2.dp),
        )
    }
}
