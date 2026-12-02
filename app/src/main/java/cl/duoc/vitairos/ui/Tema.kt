package cl.duoc.vitairos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val Navy = Color(0xFF000E2E)
val Gris = Color(0xFF536477)
val Verde = Color(0xFF00C98E)
val Cian = Color(0xFF00B9D3)
val Azul = Color(0xFF00A5F4)
val CianTexto = Color(0xFF007F9E)
val Blanco = Color(0xFFFEFEFE)
val Seccion = Color(0xFFF2F8FB)
val Mint = Color(0xFFDDF6F0)
val AzulSuave = Color(0xFFE1F3FE)
val Borde = Color(0xFFD5E3EA)
val Gradiente = Brush.horizontalGradient(listOf(Verde, Cian, Azul))

@Composable
fun TemaVitairos(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = CianTexto, onPrimary = Blanco, secondary = Azul, background = Blanco, surface = Blanco,
            onBackground = Navy, onSurface = Navy, surfaceVariant = Seccion, onSurfaceVariant = Gris,
            primaryContainer = Mint, onPrimaryContainer = Navy, secondaryContainer = AzulSuave,
            onSecondaryContainer = Navy, error = Color(0xFFB3261E)
        ),
        content = contenido
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    volver: (() -> Unit)? = null,
    alAyuda: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (volver != null) IconButton(onClick = volver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
        },
        actions = {
            acciones()
            if (alAyuda != null) TextButton(onClick = alAyuda) {
                Icon(Icons.Default.Call, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("Ayuda urgente")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Blanco, titleContentColor = Navy)
    )
}

/** Botón principal con el gradiente de marca, forma pill y animación de escala al presionar. */
@Composable
fun BotonPrincipal(texto: String, modifier: Modifier = Modifier, alClick: () -> Unit) {
    val fuente = remember { MutableInteractionSource() }
    val presionado by fuente.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, label = "escala")
    Box(
        modifier.fillMaxWidth().scale(escala).clip(RoundedCornerShape(50)).background(Gradiente)
            .clickable(interactionSource = fuente, indication = null, role = Role.Button, onClick = alClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(texto, color = Navy, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun BotonSecundario(texto: String, modifier: Modifier = Modifier, alClick: () -> Unit) {
    OutlinedButton(onClick = alClick, modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(50)) { Text(texto) }
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, fondo: Color = Blanco, contenido: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = fondo), border = BorderStroke(0.5.dp, Borde)
    ) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = contenido) }
}

@Composable
fun PasoCard(accion: String, porque: String, alClick: () -> Unit) {
    Tarjeta(fondo = Mint) {
        Text("Tu próximo paso", style = MaterialTheme.typography.labelLarge, color = CianTexto)
        Text(accion, style = MaterialTheme.typography.titleMedium)
        Text(porque, style = MaterialTheme.typography.bodyMedium, color = Gris)
        BotonPrincipal(accion, alClick = alClick)
    }
}

/** Campo con ícono, borde rojo, ícono de alerta y mensaje animado cuando hay error. */
@Composable
fun Campo(
    valor: String, alCambiar: (String) -> Unit, etiqueta: String, icono: ImageVector, error: String?,
    teclado: KeyboardType = KeyboardType.Text, esClave: Boolean = false, lineas: Int = 1, ayuda: String? = null
) {
    var ultimo by remember { mutableStateOf("") }
    if (error != null) ultimo = error
    OutlinedTextField(
        value = valor, onValueChange = alCambiar, label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, null) },
        trailingIcon = { if (error != null) Icon(Icons.Default.Warning, "Error", tint = MaterialTheme.colorScheme.error) },
        isError = error != null,
        supportingText = {
            Column {
                AnimatedVisibility(error != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) { Text(ultimo) }
                if (error == null && ayuda != null) Text(ayuda)
            }
        },
        singleLine = lineas == 1, minLines = lineas,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = if (esClave) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Barra de progreso mientras se espera respuesta de un microservicio. */
@Composable
fun Cargando(visible: Boolean) {
    if (visible) LinearProgressIndicator(Modifier.fillMaxWidth(), color = CianTexto, trackColor = AzulSuave)
}

/** Error de conexión con el servidor, con botón Reintentar. */
@Composable
fun ErrorConexion(mensaje: String, alReintentar: () -> Unit) {
    Tarjeta(fondo = AzulSuave) {
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        BotonSecundario("Reintentar") { alReintentar() }
    }
}

private val LOCALE = Locale("es", "CL")
fun fechaHora(ms: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE).format(Date(ms))
fun diaDe(ms: Long): Int = Calendar.getInstance().apply { timeInMillis = ms }.get(Calendar.DAY_OF_YEAR) +
    1000 * Calendar.getInstance().apply { timeInMillis = ms }.get(Calendar.YEAR)
fun mismoDia(a: Long, b: Long): Boolean = diaDe(a) == diaDe(b)
