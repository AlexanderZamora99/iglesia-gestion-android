package cl.iglesia.gestion

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val SkeletonBase = Color(0xFFEEF0F4)
private val SkeletonShine = Color(0xFFF7F8FA)
private val SkeletonTile = Color(0xFFF2F3F6)

/**
 * Pantalla esqueleto mientras llegan los datos: la forma de las filas en gris, y un brillo suave y lento
 * solo en las líneas de texto. Si el teléfono tiene las animaciones apagadas, los bloques quedan quietos.
 */
@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val animate = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    val shift by rememberInfiniteTransition(label = "esqueleto").animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "brillo",
    )
    val brush = if (animate) {
        Brush.linearGradient(
            colors = listOf(SkeletonBase, SkeletonShine, SkeletonBase),
            start = Offset(shift * 900f - 300f, 0f),
            end = Offset(shift * 900f + 300f, 0f),
        )
    } else {
        Brush.linearGradient(listOf(SkeletonBase, SkeletonBase))
    }
    val widths = listOf(0.70f to 0.45f, 0.55f to 0.38f, 0.64f to 0.50f, 0.48f to 0.34f, 0.60f to 0.42f)
    Column(
        modifier.fillMaxSize().padding(16.dp).semantics { contentDescription = "Cargando" },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        listOf(3, 2).forEach { rows ->
            AppCard(contentPadding = 0.dp) {
                repeat(rows) { index ->
                    if (index > 0) HorizontalDivider(color = MutedSurface)
                    val (first, second) = widths[(index + rows) % widths.size]
                    SkeletonRow(brush, first, second)
                }
            }
        }
    }
}

@Composable
private fun SkeletonRow(brush: Brush, first: Float, second: Float) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(SkeletonTile))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonLine(brush, first, 14.dp)
            SkeletonLine(brush, second, 11.dp)
        }
    }
}

@Composable
private fun SkeletonLine(brush: Brush, fraction: Float, height: Dp) {
    Box(Modifier.fillMaxWidth(fraction).height(height).clip(RoundedCornerShape(6.dp)).background(brush))
}
