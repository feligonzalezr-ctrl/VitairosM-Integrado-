package cl.duoc.vitairos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.vitairos.R
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.viewmodel.AuthViewModel

@Composable
fun OnboardingScreen(auth: AuthViewModel, irRegistro: () -> Unit, irLogin: () -> Unit, alDemo: () -> Unit) {
    fun exigir(accion: () -> Unit) { if (auth.acepto) accion() else auth.faltaAceptar = true }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(R.drawable.logo_vitairos), "Logo de VITAIROS-M, salud mental digital",
            Modifier.fillMaxWidth().widthIn(max = 320.dp), contentScale = ContentScale.Fit
        )
        Text("La vida no ocurre solo en la sesión.", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Tarjeta(fondo = Mint) {
            Text("Antes de comenzar", style = MaterialTheme.typography.titleSmall)
            Text(Mocks.DISCLAIMER, style = MaterialTheme.typography.bodyMedium)
            Text("Tus registros de demostración se guardan en los servicios de prueba de VITAIROS-M y solo se compartirían con un profesional con tu autorización expresa. El PIN de bloqueo queda solo en este teléfono. Tendrás un acceso visible a ayuda urgente en las pantallas principales.",
                style = MaterialTheme.typography.bodyMedium, color = Gris)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = auth.acepto, onCheckedChange = { auth.acepto = it; if (it) auth.faltaAceptar = false })
            Text("Entiendo estos límites y quiero continuar", Modifier.weight(1f))
        }
        AnimatedVisibility(auth.faltaAceptar) {
            Text("Para continuar, acepta las condiciones.", color = MaterialTheme.colorScheme.error)
        }
        BotonPrincipal("Crear mi cuenta") { exigir(irRegistro) }
        BotonSecundario("Ya tengo cuenta") { exigir(irLogin) }
        TextButton(onClick = { exigir(alDemo) }) { Text("Ingresar como Usuario Demo") }
        Cargando(auth.trabajando)
        AnimatedVisibility(auth.error != null) { Text(auth.error ?: "", color = MaterialTheme.colorScheme.error) }
        TextButton(onClick = { auth.probarConexion() }) { Text("Probar conexión con el servidor") }
        auth.info?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Gris) }
    }
}

@Composable
fun LoginScreen(auth: AuthViewModel, volver: () -> Unit, irRegistro: () -> Unit, alEntrar: () -> Unit) {
    Scaffold(topBar = { BarraSuperior("Ingresar", volver = volver) }) { p ->
        Column(
            Modifier.padding(p).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Qué bueno verte de nuevo.", style = MaterialTheme.typography.headlineSmall)
            Campo(auth.email, { auth.email = it; auth.error = null }, "Correo", Icons.Default.Email, auth.errEmail, KeyboardType.Email)
            Campo(auth.clave, { auth.clave = it; auth.error = null }, "Contraseña", Icons.Default.Lock, auth.errClaveLogin, esClave = true)
            AnimatedVisibility(auth.error != null) { Text(auth.error ?: "", color = MaterialTheme.colorScheme.error) }
            Cargando(auth.trabajando)
            BotonPrincipal("Ingresar") { auth.login(alEntrar) }
            TextButton(onClick = { auth.limpiar(); irRegistro() }) { Text("¿Aún no tienes cuenta? Crear una") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(auth: AuthViewModel, volver: () -> Unit, alEntrar: () -> Unit) {
    Scaffold(topBar = { BarraSuperior("Crear cuenta", volver = volver) }) { p ->
        Column(
            Modifier.padding(p).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Cuéntanos lo justo para empezar.", style = MaterialTheme.typography.headlineSmall)
            Campo(auth.alias, { auth.alias = it }, "Cómo quieres que te llamemos", Icons.Default.Person, auth.errAlias)
            Campo(auth.email, { auth.email = it; auth.error = null }, "Correo (puede ser ficticio)", Icons.Default.Email, auth.errEmail, KeyboardType.Email)
            Campo(auth.clave, { auth.clave = it }, "Contraseña", Icons.Default.Lock, auth.errClave, esClave = true)
            Campo(auth.contacto, { auth.contacto = it }, "Persona de confianza (teléfono)", Icons.Default.Phone, auth.errContacto,
                KeyboardType.Phone, ayuda = "Solo se usaría en una situación de ayuda urgente.")
            Text("Tipo de cuenta", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(auth.rol == "PERSONA", { auth.rol = "PERSONA" }, { Text("Persona usuaria") })
                FilterChip(auth.rol == "PROFESIONAL", { auth.rol = "PROFESIONAL" }, { Text("Profesional (demo)") })
            }
            AnimatedVisibility(auth.error != null) { Text(auth.error ?: "", color = MaterialTheme.colorScheme.error) }
            Cargando(auth.trabajando)
            BotonPrincipal("Crear cuenta") { auth.registrar(alEntrar) }
        }
    }
}
