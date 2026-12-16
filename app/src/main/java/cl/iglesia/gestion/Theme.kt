package cl.iglesia.gestion

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Paleta institucional. Todos los colores de texto cumplen WCAG AA (4.5:1) sobre blanco.
// Azul institucional tomado de las referencias visuales.
// Paleta de la web CMAA (src/styles.css): azul eléctrico, dorado, fondo y texto.
val Brand = Color(0xFF172BDE)
val BrandLight = Brand
val BrandSurface = Color(0xFFECEEFF)
val BrandContainer = Color(0xFFE3E7FF)
val BrandDark = Color(0xFF0D1678)
val Gold = Color(0xFFE0B23E)
val GoldText = Color(0xFF8A6A2B)
val GoldSurface = Color(0xFFFBF7EC)
val AppBackground = Color(0xFFF7F7F8)
val CardBorder = Color(0xFFE4E4E7)
val MutedSurface = Color(0xFFF2F4F6)
val TextPrimary = Color(0xFF1F1F23)
val TextSecondary = Color(0xFF5F6168)
// Más oscuro que slate-500 para mantener 4.5:1 también sobre AppBackground y MutedSurface.
val TextMuted = Color(0xFF64727D)
val Success = Color(0xFF2F7A62)
val SuccessSurface = Color(0xFFDCFCE7)
val Warning = Color(0xFFB45309)
val WarningSurface = Color(0xFFFEF3C7)
val Danger = Color(0xFFB42318)
val DangerSurface = Color(0xFFFEE4E2)

/** Colores semánticos por estado: Por hacer, En curso, En pausa, Completada. */
data class StatusStyle(val label: String, val content: Color, val container: Color)

fun statusStyle(status: String, feminine: Boolean = true): StatusStyle = when (status) {
    "pending" -> StatusStyle("Por hacer", TextSecondary, MutedSurface)
    "in_progress" -> StatusStyle("En curso", BrandLight, BrandSurface)
    "paused" -> StatusStyle("En pausa", Warning, WarningSurface)
    "completed" -> StatusStyle(if (feminine) "Completada" else "Completado", Success, SuccessSurface)
    else -> StatusStyle("Sin estado", TextSecondary, MutedSurface)
}

// Jerarquía tipográfica moderada; los tamaños en sp respetan la escala del sistema.
private val ChurchTypography = Typography(
    displayLarge = TextStyle(fontSize = 36.sp, lineHeight = 42.sp, fontWeight = FontWeight.Bold, color = TextPrimary, letterSpacing = (-0.8).sp),
    displayMedium = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, color = TextPrimary, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = TextPrimary, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontSize = 27.sp, lineHeight = 33.sp, fontWeight = FontWeight.Bold, color = TextPrimary, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    titleSmall = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary),
    // Sin color fijo: es el estilo base de todo el texto y los botones lo heredan. Con color propio,
    // el texto de un botón azul salía oscuro en vez de blanco. El texto normal toma TextPrimary
    // por onSurface/onBackground del tema.
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 25.sp),
    // Sin color fijo, igual que bodyLarge: los mensajes (Snackbar) y botones lo heredan del contenedor.
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodySmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = TextSecondary),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
)

private val ChurchShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(24.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun ChurchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Brand,
            onPrimary = Color.White,
            primaryContainer = BrandContainer,
            onPrimaryContainer = Brand,
            secondary = GoldText,
            onSecondary = Color.White,
            secondaryContainer = GoldSurface,
            onSecondaryContainer = GoldText,
            tertiary = BrandLight,
            background = AppBackground,
            onBackground = TextPrimary,
            surface = Color.White,
            onSurface = TextPrimary,
            surfaceVariant = MutedSurface,
            onSurfaceVariant = TextSecondary,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color.White,
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = MutedSurface,
            outline = Color(0xFFCBD5E1),
            outlineVariant = CardBorder,
            error = Danger,
            errorContainer = DangerSurface,
        ),
        typography = ChurchTypography,
        shapes = ChurchShapes,
        content = content,
    )
}
