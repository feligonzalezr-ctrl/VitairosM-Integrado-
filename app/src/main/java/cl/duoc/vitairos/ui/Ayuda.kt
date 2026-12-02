package cl.duoc.vitairos.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.util.Recursos
import cl.duoc.vitairos.viewmodel.AuthViewModel

@Composable
fun AyudaScreen(esCrisis: Boolean, auth: AuthViewModel, volver: () -> Unit, alProfesionales: () -> Unit) {
    val ctx = LocalContext.current
    var enviado by remember { mutableStateOf(false) }
    Scaffold(topBar = { BarraSuperior(if (esCrisis) "Estamos contigo" else "Ayuda urgente", volver) }) { p ->
        Column(Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Tarjeta(fondo = AzulSuave) {
                Text(
                    if (esCrisis) "Gracias por contarlo. Lo que sientes importa, y lo más importante ahora es que hables con alguien que pueda acompañarte de inmediato."
                    else "Si existe riesgo inmediato o una emergencia, busca ayuda presencial y utiliza los canales oficiales disponibles en Chile.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            BotonPrincipal("Llamar al Fono Prevención del Suicidio (*4141)") { Recursos.llamar(ctx, "*4141") }
            BotonSecundario("Llamar a Salud Responde (600 360 7777)") { Recursos.llamar(ctx, "6003607777") }
            BotonSecundario("Emergencias: ambulancia SAMU (131)") { Recursos.llamar(ctx, "131") }
            BotonSecundario("Contactar a mi persona de confianza") {
                auth.usuario?.contacto?.takeIf { it.isNotBlank() }?.let { Recursos.llamar(ctx, it); enviado = true }
            }
            AnimatedVisibility(enviado) {
                Tarjeta(fondo = Mint) {
                    Text("Mensaje automático enviado (simulado) a ${auth.usuario?.contacto}.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            TextButton(onClick = alProfesionales) { Text("Ver profesionales disponibles en la app") }
            Text("VITAIROS-M no es un servicio de emergencia ni reemplaza la atención profesional.", style = MaterialTheme.typography.bodySmall, color = Gris)
        }
    }
}

@Composable
fun PinScreen(auth: AuthViewModel, alDesbloquear: () -> Unit, alSalir: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ingresa tu PIN", style = MaterialTheme.typography.headlineMedium)
        Text("Protege tus registros si el teléfono se comparte.", color = Gris)
        Campo(pin, { pin = it.take(4); error = null }, "PIN de 4 dígitos", Icons.Default.Lock, error, KeyboardType.NumberPassword, esClave = true)
        BotonPrincipal("Desbloquear") { if (auth.desbloquear(pin)) alDesbloquear() else error = "PIN incorrecto" }
        TextButton(onClick = alSalir) { Text("Cerrar sesión") }
    }
}

@Composable
fun AjustesScreen(auth: AuthViewModel, volver: () -> Unit, alSalir: () -> Unit, alAyuda: () -> Unit) {
    val ctx = LocalContext.current
    val u = auth.usuario ?: return
    var alias by remember { mutableStateOf(u.alias) }
    var contacto by remember { mutableStateOf(u.contacto) }
    var nuevoPin by remember { mutableStateOf("") }
    var activandoPin by remember { mutableStateOf(false) }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) Notificaciones.mostrar(ctx, 1, "Check-in de bienestar", "¿Te gustaría registrar cómo estás hoy? Cuando quieras.")
        else Toast.makeText(ctx, "Sin permiso de notificaciones no podemos enviar recordatorios", Toast.LENGTH_SHORT).show()
    }

    Scaffold(topBar = { BarraSuperior("Ajustes", volver, alAyuda) }) { p ->
        Column(Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Perfil", style = MaterialTheme.typography.titleMedium)
            Campo(alias, { alias = it }, "Alias", Icons.Default.Person, auth.errAliasPerfil)
            Campo(contacto, { contacto = it }, "Persona de confianza (teléfono)", Icons.Default.Phone, auth.errContactoPerfil, KeyboardType.Phone)
            BotonSecundario("Guardar perfil") {
                if (auth.guardarPerfil(alias, contacto)) Toast.makeText(ctx, "Perfil actualizado", Toast.LENGTH_SHORT).show()
            }
            auth.info?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Gris) }

            Text("Recordatorios (simulados)", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(u.recCheckinOn, { auth.actualizar(u.copy(recCheckinOn = it)); auth.reprogramar(ctx) })
                Spacer(Modifier.width(10.dp)); Text("Check-in diario de bienestar", Modifier.weight(1f))
            }
            if (u.recCheckinOn) Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hora: %02d:%02d".format(u.recHora, u.recMinuto), Modifier.weight(1f))
                TextButton(onClick = { auth.actualizar(u.copy(recHora = (u.recHora + 23) % 24)); auth.reprogramar(ctx) }) { Text("−1 h") }
                TextButton(onClick = { auth.actualizar(u.copy(recHora = (u.recHora + 1) % 24)); auth.reprogramar(ctx) }) { Text("+1 h") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(u.recCitaOn, { auth.actualizar(u.copy(recCitaOn = it)) })
                Spacer(Modifier.width(10.dp)); Text("Aviso 2 horas antes de una cita", Modifier.weight(1f))
            }
            BotonSecundario("Probar un recordatorio ahora") {
                if (Notificaciones.tienePermiso(ctx)) Notificaciones.mostrar(ctx, 1, "Check-in de bienestar", "¿Te gustaría registrar cómo estás hoy? Cuando quieras.")
                else permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }

            Text("Privacidad", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(u.pinHash != null || activandoPin, { on ->
                    if (on) activandoPin = true else { auth.quitarPin(); activandoPin = false; nuevoPin = "" }
                })
                Spacer(Modifier.width(10.dp)); Text("Bloqueo con PIN de 4 dígitos", Modifier.weight(1f))
            }
            if (activandoPin && u.pinHash == null) {
                Campo(nuevoPin, { nuevoPin = it.take(4); auth.errPin = null }, "Nuevo PIN", Icons.Default.Lock, auth.errPin, KeyboardType.NumberPassword, esClave = true)
                BotonSecundario("Guardar PIN") { if (auth.activarPin(nuevoPin)) { activandoPin = false; nuevoPin = "" } }
            }

            Text("Ayuda y acerca de", style = MaterialTheme.typography.titleMedium)
            Tarjeta(fondo = Mint) { Text(Mocks.DISCLAIMER, style = MaterialTheme.typography.bodyMedium) }

            TextButton(onClick = alSalir) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null); Spacer(Modifier.width(6.dp)); Text("Cerrar sesión")
            }
        }
    }
}
