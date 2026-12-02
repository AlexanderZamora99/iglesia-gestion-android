package cl.iglesia.gestion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Fondo de la pantalla de ingreso de la web: lavanda muy suave arriba, blanco y un toque dorado abajo. */
private val LoginBackground = Brush.linearGradient(
    colors = listOf(Color(0xFFEEF0FF), Color.White, GoldSurface),
    start = Offset(0f, 0f),
    end = Offset(1200f, 2400f),
)

/**
 * Pantalla de ingreso con el aspecto de la web CMAA: emblema y lema, fondo suave con un escudo, tarjeta blanca y
 * campos con ícono. El comportamiento (ingresar y recuperar contraseña) es el de siempre.
 */
@Composable
internal fun LoginScreen(
    message: Pair<String, Boolean>?,
    loading: Boolean,
    onModeChange: () -> Unit,
    onLogin: (String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    resetCodeSent: Boolean = false,
    onConfirmReset: (email: String, code: String, newPassword: String) -> Unit = { _, _, _ -> },
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var resetMode by rememberSaveable { mutableStateOf(false) }
    var code by rememberSaveable { mutableStateOf("") }
    var reading by remember { mutableStateOf<LegalDocument?>(null) }
    reading?.let { document ->
        LegalDocumentScreen(document, onBack = { reading = null })
        return
    }
    val emailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    // Paso 2 de la recuperación: código del correo y contraseña nueva.
    val confirmingReset = resetMode && resetCodeSent
    val passwordIssue = if (confirmingReset && password.isNotEmpty()) passwordProblem(password) else null
    val canSubmit = !loading && emailValid && when {
        confirmingReset -> code.length >= 6 && password.isNotEmpty() && passwordIssue == null
        resetMode -> true
        else -> password.isNotBlank()
    }
    val submit = {
        when {
            confirmingReset -> onConfirmReset(email.trim(), code, password)
            resetMode -> onResetPassword(email.trim())
            else -> onLogin(email.trim(), password)
        }
    }
    val toggleMode = {
        resetMode = !resetMode
        onModeChange()
    }

    Box(Modifier.fillMaxSize().background(LoginBackground)) {
        ShieldWatermark(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = 56.dp)
                .size(width = 270.dp, height = 320.dp)
                .clearAndSetSemantics {},
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Emblema de la marca (el mismo de la web) y su lema. Es decorativo: se lee el nombre.
            Image(
                painter = painterResource(R.drawable.logo_emblem),
                contentDescription = null,
                modifier = Modifier.size(84.dp).clip(CircleShape).clearAndSetSemantics {},
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "Proyecto Nehemías",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
            )
            Text("edifica", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(
                "ADORACIÓN · SERVICIO · COMUNIÓN",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = GoldText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
            ) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        if (resetMode) "Recuperar contraseña" else "Bienvenido de nuevo",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        when {
                            confirmingReset -> "Revisa tu correo. Escribe el código que te enviamos y elige una contraseña nueva."
                            resetMode -> "Te enviaremos un código al correo de tu cuenta."
                            else -> "Ingresa a tu cuenta para continuar."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    LoginField("Correo electrónico") {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.trim() },
                            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Correo electrónico" },
                            placeholder = { Text("tu@gmail.com") },
                            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                            singleLine = true,
                            isError = email.isNotBlank() && !emailValid,
                            supportingText = if (email.isNotBlank() && !emailValid) {
                                { Text("Escribe un correo válido, por ejemplo nombre@gmail.com") }
                            } else {
                                null
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = if (resetMode) ImeAction.Done else ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(onDone = { if (canSubmit) submit() }),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !loading && !confirmingReset,
                        )
                    }
                    if (confirmingReset) {
                        LoginField("Código del correo") {
                            OutlinedTextField(
                                value = code,
                                onValueChange = { value -> code = value.filter(Char::isDigit).take(10) },
                                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Código del correo" },
                                placeholder = { Text("Código de 6 dígitos") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !loading,
                            )
                        }
                    }
                    if (!resetMode || confirmingReset) {
                        val passwordLabel = if (confirmingReset) "Nueva contraseña" else "Contraseña"
                        LoginField(passwordLabel) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                modifier = Modifier.fillMaxWidth().semantics { contentDescription = passwordLabel },
                                placeholder = { Text(if (confirmingReset) "Elige una contraseña nueva" else "Ingresa tu contraseña") },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                isError = passwordIssue != null,
                                supportingText = if (confirmingReset) {
                                    { Text(passwordIssue ?: "Mínimo 8 caracteres, con al menos una letra y un número.") }
                                } else {
                                    null
                                },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { if (canSubmit) submit() }),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !loading,
                            )
                        }
                    }
                    if (!resetMode) {
                        // Como en la web: el enlace de ayuda va a la derecha, justo debajo de la contraseña.
                        TextButton(
                            onClick = toggleMode,
                            enabled = !loading,
                            modifier = Modifier.align(Alignment.End),
                        ) { Text("¿Olvidaste tu contraseña?", color = GoldText) }
                    }
                    message?.let { (text, isError) ->
                        MessageBanner(text, if (isError) BannerTone.Error else BannerTone.Success)
                    }
                    Button(
                        onClick = submit,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = canSubmit,
                    ) {
                        if (loading) {
                            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Conectando…")
                        } else {
                            Text(
                                when {
                                    confirmingReset -> "Cambiar contraseña"
                                    resetMode -> "Enviar código"
                                    else -> "Iniciar sesión"
                                },
                            )
                        }
                    }
                    if (resetMode) {
                        TextButton(
                            onClick = toggleMode,
                            enabled = !loading,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) { Text("Volver al inicio de sesión", color = GoldText) }
                    }
                    if (confirmingReset) {
                        TextButton(
                            onClick = { onResetPassword(email.trim()) },
                            enabled = !loading,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        ) { Text("No me llegó el código: enviar otro", color = GoldText) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Las cuentas las crea el Pastor/Administrador.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            LegalLinks(onOpen = { reading = it })
        }
    }
}

/** Campo con su etiqueta arriba, como en la web. */
@Composable
private fun LoginField(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        content()
    }
}

/** Contorno de un escudo con ojo de cerradura, tenue, detrás del contenido (el adorno de la web). */
@Composable
private fun ShieldWatermark(modifier: Modifier = Modifier) {
    val color = Brand.copy(alpha = 0.10f)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 3.dp.toPx())
        val shield = Path().apply {
            moveTo(w * 0.5f, 0f)
            cubicTo(w * 0.68f, h * 0.10f, w * 0.85f, h * 0.14f, w, h * 0.14f)
            lineTo(w, h * 0.52f)
            cubicTo(w, h * 0.78f, w * 0.72f, h * 0.94f, w * 0.5f, h)
            cubicTo(w * 0.28f, h * 0.94f, 0f, h * 0.78f, 0f, h * 0.52f)
            lineTo(0f, h * 0.14f)
            cubicTo(w * 0.15f, h * 0.14f, w * 0.32f, h * 0.10f, w * 0.5f, 0f)
            close()
        }
        drawPath(shield, color, style = stroke)
        val keyholeCenter = Offset(w * 0.5f, h * 0.42f)
        val keyholeRadius = w * 0.075f
        drawCircle(color, radius = keyholeRadius, center = keyholeCenter, style = stroke)
        drawLine(
            color,
            start = Offset(keyholeCenter.x, keyholeCenter.y + keyholeRadius),
            end = Offset(keyholeCenter.x, h * 0.57f),
            strokeWidth = stroke.width,
        )
    }
}
