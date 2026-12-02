package cl.duoc.vitairos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.viewmodel.AuthViewModel
import cl.duoc.vitairos.viewmodel.CitasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfesionalesScreen(cv: CitasViewModel, volver: () -> Unit, alDetalle: () -> Unit, alCitas: () -> Unit, alAyuda: () -> Unit) {
    val profesionales by cv.profesionales.collectAsState()
    LaunchedEffect(Unit) { cv.cargarProfesionales() }
    val lista = profesionales.filter { cv.filtro == null || cv.filtro in it.areas }
    Scaffold(topBar = {
        BarraSuperior("Profesionales", volver, alAyuda, acciones = {
            IconButton(onClick = alCitas) { Icon(Icons.Default.Event, "Mis citas") }
        })
    }) { p ->
        LazyColumn(Modifier.padding(p).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("Perfiles ficticios de demostración.", color = Gris)
                Cargando(cv.cargando)
                cv.error?.let { ErrorConexion(it) { cv.cargarProfesionales() } }
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(cv.filtro == null, { cv.filtro = null }, { Text("Todos") })
                    Mocks.areas.forEach { a -> FilterChip(cv.filtro == a, { cv.filtro = if (cv.filtro == a) null else a }, { Text(a) }) }
                }
            }
            items(lista, key = { it.id }) { pr ->
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).background(Mint, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, tint = CianTexto) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(pr.nombre, style = MaterialTheme.typography.titleSmall)
                            Text("${pr.rol} · Online (simulada)", style = MaterialTheme.typography.bodySmall, color = Gris)
                        }
                    }
                    Text(pr.areas.joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = CianTexto)
                    Text(pr.descripcion, style = MaterialTheme.typography.bodyMedium)
                    Text("Perfil verificado · demo (ficticio)", style = MaterialTheme.typography.bodySmall, color = Gris)
                    BotonPrincipal("Ver horarios") { cv.elegir(pr); alDetalle() }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgendarScreen(cv: CitasViewModel, auth: AuthViewModel, volver: () -> Unit, alListo: () -> Unit, alAyuda: () -> Unit) {
    val ctx = LocalContext.current
    val pr = cv.profesional ?: return
    val repro = cv.reprogramando != null
    val recordar = auth.usuario?.recCitaOn == true
    Scaffold(topBar = { BarraSuperior(if (repro) "Reprogramar cita" else "Agendar cita", volver, alAyuda) }) { p ->
        Column(Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(pr.nombre, style = MaterialTheme.typography.titleLarge)
            Text("${pr.rol} · Online (simulada)", color = Gris)
            Text("Horarios disponibles (simulados)", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pr.bloques.forEach { b -> FilterChip(cv.bloque == b, { cv.bloque = b }, { Text(b.label) }) }
            }
            AnimatedVisibility(cv.errBloque != null) { Text(cv.errBloque ?: "", color = MaterialTheme.colorScheme.error) }
            if (!repro) {
                Campo(cv.motivo, { cv.motivo = it.take(200) }, "Motivo breve de consulta", Icons.Default.Edit, cv.errMotivo, lineas = 3, ayuda = "${cv.motivo.length}/200")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(cv.autoriza, { cv.autoriza = it })
                    Spacer(Modifier.width(10.dp))
                    Text("Autorizo asociar una guía de contexto a esta cita", Modifier.weight(1f))
                }
                Text("Solo se compartiría con tu autorización, y puedes cambiarla cuando quieras.", style = MaterialTheme.typography.bodySmall, color = Gris)
            }
            AnimatedVisibility(cv.bloque != null) {
                Tarjeta(fondo = Seccion) {
                    Text("Resumen", style = MaterialTheme.typography.titleSmall)
                    Text("${pr.nombre} · ${cv.bloque?.label ?: ""}")
                    if (!repro) Text("Guía de contexto: ${if (cv.autoriza) "autorizada" else "no autorizada"}", color = Gris)
                }
            }
            Cargando(cv.guardando)
            cv.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            BotonPrincipal(if (repro) "Confirmar nuevo horario" else "Confirmar cita (demo)") {
                if (repro) cv.confirmarReprogramacion(ctx, recordar, alListo) else cv.confirmar(ctx, recordar, alListo)
            }
        }
    }
}

private fun iconoEstado(e: String) = when (e) {
    "Solicitada" -> Icons.Default.Schedule
    "Confirmada" -> Icons.Default.CheckCircle
    "Reprogramada" -> Icons.Default.Refresh
    "Cancelada" -> Icons.Default.Cancel
    else -> Icons.Default.Done
}

@Composable
fun MisCitasScreen(cv: CitasViewModel, volver: () -> Unit, alReprogramar: () -> Unit, alAyuda: () -> Unit) {
    val citas by cv.citas.collectAsState()
    LaunchedEffect(Unit) { cv.cargarCitas() }
    Scaffold(topBar = { BarraSuperior("Mis citas", volver, alAyuda) }) { p ->
        LazyColumn(Modifier.padding(p).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Cargando(cv.cargando)
                cv.error?.let { ErrorConexion(it) { cv.cargarCitas() } }
            }
            if (citas.isEmpty() && !cv.cargando && cv.error == null) item { Text("Aún no tienes citas. Puedes explorar profesionales cuando quieras.", color = Gris) }
            items(citas, key = { it.id }) { c ->
                val activa = c.estado in listOf("Solicitada", "Confirmada", "Reprogramada")
                Tarjeta {
                    Text(cv.nombreProfesional(c.profesionalId), style = MaterialTheme.typography.titleSmall)
                    Text("${c.bloque} · ${fechaHora(c.fechaMs)}", style = MaterialTheme.typography.bodySmall, color = Gris)
                    Text(c.motivo)
                    AssistChip(onClick = {}, label = { Text(c.estado) }, leadingIcon = { Icon(iconoEstado(c.estado), null, Modifier.size(18.dp)) })
                    if (c.estado == "Solicitada") TextButton(onClick = { cv.cambiarEstado(c, "Confirmada") }) { Text("Simular confirmación (demo)") }
                    if (activa) Row {
                        TextButton(onClick = { cv.reprogramar(c); alReprogramar() }) { Text("Reprogramar") }
                        TextButton(onClick = { cv.cambiarEstado(c, "Cancelada") }) { Text("Cancelar") }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfesionalHomeScreen(cv: CitasViewModel, auth: AuthViewModel, alSalir: () -> Unit, alAyuda: () -> Unit) {
    val citas by cv.citasProfesional.collectAsState()
    LaunchedEffect(Unit) { cv.cargarVistaProfesional() }
    Scaffold(topBar = {
        BarraSuperior("Vista profesional (demo)", alAyuda = alAyuda, acciones = {
            IconButton(onClick = alSalir) { Icon(Icons.AutoMirrored.Filled.ExitToApp, "Cerrar sesión") }
        })
    }) { p ->
        LazyColumn(Modifier.padding(p).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Tarjeta(fondo = Mint) {
                    Text("Datos ficticios de demostración.", style = MaterialTheme.typography.titleSmall)
                    Text("Aquí solo se ve la información que la persona autoriza compartir. Las conversaciones privadas nunca se muestran.", style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Cargando(cv.cargando)
                cv.error?.let { ErrorConexion(it) { cv.cargarVistaProfesional() } }
            }
            if (citas.isEmpty() && !cv.cargando && cv.error == null) item { Text("Todavía no hay citas de demostración.", color = Gris) }
            items(citas, key = { it.cita.id }) { ca ->
                val c: Cita = ca.cita
                Tarjeta {
                    Text("${ca.alias} · ${c.bloque}", style = MaterialTheme.typography.titleSmall)
                    Text("Motivo: ${c.motivo}")
                    Text(if (c.autorizaGuia) "Guía de contexto autorizada: ${ca.checkins7} check-ins en los últimos 7 días" else "Sin guía de contexto autorizada", style = MaterialTheme.typography.bodySmall, color = Gris)
                    AssistChip(onClick = {}, label = { Text(c.estado) }, leadingIcon = { Icon(iconoEstado(c.estado), null, Modifier.size(18.dp)) })
                    if (c.estado == "Solicitada") TextButton(onClick = { cv.cambiarEstado(c, "Confirmada") }) { Text("Confirmar cita") }
                    if (c.estado == "Confirmada" || c.estado == "Reprogramada") TextButton(onClick = { cv.cambiarEstado(c, "Realizada") }) { Text("Marcar como realizada") }
                }
            }
        }
    }
}
