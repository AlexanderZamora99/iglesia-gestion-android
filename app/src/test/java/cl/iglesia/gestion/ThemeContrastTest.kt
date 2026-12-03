package cl.iglesia.gestion

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Los colores del tema siguen la web CMAA. Esta prueba protege la legibilidad (WCAG AA, 4.5:1 para texto
 * normal) de las parejas texto/fondo que más se usan, para que un cambio de paleta no deje texto ilegible.
 */
class ThemeContrastTest {
    private fun channel(value: Float): Double {
        val c = value.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(color: Color): Double =
        0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)

    private fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun assertReadable(name: String, text: Color, background: Color) {
        val value = ratio(text, background)
        assertTrue("$name: contraste %.2f, se pide al menos 4.5".format(value), value >= 4.5)
    }

    @Test fun primaryTextIsReadableOnThePageAndOnCards() {
        assertReadable("texto sobre el fondo", TextPrimary, AppBackground)
        assertReadable("texto sobre tarjeta blanca", TextPrimary, Color.White)
    }

    @Test fun secondaryAndMutedTextAreReadableOnWhite() {
        assertReadable("texto secundario", TextSecondary, Color.White)
        assertReadable("texto atenuado", TextMuted, Color.White)
    }

    @Test fun brandBlueWorksAsTextAndAsAButtonBackground() {
        assertReadable("azul sobre blanco", Brand, Color.White)
        assertReadable("blanco sobre azul", Color.White, Brand)
    }

    @Test fun goldTextIsReadableOnItsSurface() {
        assertReadable("dorado oscuro sobre su fondo", GoldText, GoldSurface)
    }

    @Test fun statusColorsAreReadableOnTheirSurfaces() {
        assertReadable("éxito", Success, SuccessSurface)
        assertReadable("advertencia", Warning, WarningSurface)
        assertReadable("peligro", Danger, DangerSurface)
    }

    @Test fun darkTextIsReadableOnTheGoldBadge() {
        // El contador de avisos usa texto oscuro sobre dorado.
        assertReadable("contador de avisos", TextPrimary, Gold)
    }
}
