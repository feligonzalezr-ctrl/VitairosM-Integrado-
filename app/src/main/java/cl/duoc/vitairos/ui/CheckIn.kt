package cl.duoc.vitairos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.viewmodel.CheckInViewModel

private val ICONOS = listOf(
    Icons.Default.SentimentVeryDissatisfied, Icons.Default.SentimentDissatisfied, Icons.Default.SentimentNeutral,
    Icons.Default.SentimentSatisfied, Icons.Default.SentimentVerySatisfied
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInScreen(
    vm: CheckInViewModel, volver: () -> Unit, alCrisis: () -> Unit, alRespiracion: () -> Unit,
    alHistorial: () -> Unit, alAyuda: () -> Unit
) {
    var confirmado by remember { mutableStateOf(false) }
    var borrando by remember { mutableStateOf(false) }

    Scaffold(topBar = { BarraSuperior(if (vm.editando == null) "Check-in" else "Editar check-in", volver, alAyuda) }) { p ->
        Column(
            Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (confirmado) {
                Text("Gracias por registrarlo.", style = MaterialTheme.typography.headlineSmall)
                Text("Si te sirve, puedes elegir un pequeño paso para ahora.", color = Gris)
                PasoCard("Hacer actividad", "Una pausa breve de respiración puede ayudarte a bajar el ritmo.") { alRespiracion() }
                BotonSecundario("Ver mi historial") { alHistorial() }
                return@Column
            }

            Text("¿Cómo te sientes ahora?", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ICONOS.forEachIndexed { i, icono ->
                    val sel = vm.animo == i + 1
                    val fondo by animateColorAsState(if (sel) Mint else Seccion, label = "fondo")
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(fondo)
                            .border(if (sel) 2.dp else 0.5.dp, if (sel) CianTexto else Borde, RoundedCornerShape(14.dp))
                            .clickable { vm.animo = i + 1 }.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(icono, null, tint = if (sel) CianTexto else Gris)
                        Text(Mocks.animos[i], fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            AnimatedVisibility(vm.errAnimo != null) { Text(vm.errAnimo ?: "", color = MaterialTheme.colorScheme.error) }

            Text("Categoría (opcional)", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mocks.categorias.forEach { c ->
                    FilterChip(vm.categoria == c, { vm.categoria = if (vm.categoria == c) null else c }, { Text(c) })
                }
            }
            Text("Etiquetas emocionales (opcional)", style = MaterialTheme.typography.labelLarge)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mocks.etiquetas.forEach { e ->
                    FilterChip(e in vm.etiquetas, { vm.etiquetas = if (e in vm.etiquetas) vm.etiquetas - e else vm.etiquetas + e }, { Text(e) })
                }
            }
            Text("Nivel de energía (opcional)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { n -> FilterChip(vm.energia == n, { vm.energia = if (vm.energia == n) null else n }, { Text("$n") }) }
            }
            Campo(vm.nota, { vm.nota = it }, "Nota personal (opcional)", Icons.Default.Edit, vm.errNota, lineas = 3,
                ayuda = "${vm.nota.length}/280")

            Cargando(vm.guardando)
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            BotonPrincipal("Guardar check-in") {
                vm.guardar { critico -> if (critico) alCrisis() else confirmado = true }
            }
            if (vm.editando != null) TextButton(onClick = { borrando = true }) {
                Icon(Icons.Default.Delete, null); Spacer(Modifier.width(6.dp)); Text("Eliminar este registro")
            }
            Text("Este registro es una herramienta de reflexión personal, no una evaluación ni un diagnóstico.",
                style = MaterialTheme.typography.bodySmall, color = Gris)
        }
    }

    if (borrando) AlertDialog(
        onDismissRequest = { borrando = false }, title = { Text("Eliminar registro") },
        text = { Text("Este registro se eliminará de tu historial.") },
        confirmButton = { TextButton(onClick = { vm.editando?.let { vm.borrar(it) }; borrando = false; volver() }) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = { borrando = false }) { Text("Cancelar") } }
    )
}

@Composable
fun HistorialScreen(vm: CheckInViewModel, volver: () -> Unit, alNuevo: () -> Unit, alEditar: (CheckIn) -> Unit, alAyuda: () -> Unit) {
    val lista by vm.checkins.collectAsState()
    LaunchedEffect(Unit) { vm.cargar() }
    val desde = System.currentTimeMillis() - 7L * 24 * 3600 * 1000
    val recientes = lista.filter { it.fecha >= desde }
    val conteos = (1..5).map { n -> recientes.count { it.animo == n } }
    val maximo = (conteos.maxOrNull() ?: 0).coerceAtLeast(1)

    Scaffold(
        topBar = { BarraSuperior("Historial", volver, alAyuda) },
        floatingActionButton = { FloatingActionButton(onClick = alNuevo, containerColor = Mint) { Icon(Icons.Default.Add, "Nuevo check-in") } }
    ) { p ->
        LazyColumn(Modifier.padding(p).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Cargando(vm.cargando)
                vm.error?.let { ErrorConexion(it) { vm.cargar() } }
            }
            item {
                Tarjeta(fondo = Seccion) {
                    Text("Así has registrado tu ánimo durante los últimos 7 días", style = MaterialTheme.typography.titleSmall)
                    conteos.forEachIndexed { i, n ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(Mocks.animos[i], Modifier.width(70.dp), style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(progress = n.toFloat() / maximo, Modifier.weight(1f), color = CianTexto, trackColor = AzulSuave)
                            Text("  $n", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text("Es una herramienta de reflexión personal, no una evaluación ni un diagnóstico clínico.",
                        style = MaterialTheme.typography.bodySmall, color = Gris)
                }
            }
            if (lista.isEmpty() && !vm.cargando && vm.error == null) item { Text("Aquí aparecerán tus check-ins. Cuando quieras, registra el primero.", color = Gris) }
            items(lista, key = { it.id }) { c ->
                Tarjeta(Modifier.clickable { alEditar(c) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(ICONOS[c.animo - 1], null, tint = CianTexto)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(Mocks.animos[c.animo - 1], style = MaterialTheme.typography.titleSmall)
                            Text(fechaHora(c.fecha) + if (c.actualizadoEn != null) " · editado" else "", style = MaterialTheme.typography.bodySmall, color = Gris)
                        }
                    }
                    val extra = listOfNotNull(c.categoria, c.etiquetas.takeIf { it.isNotBlank() }?.replace(",", ", ")).joinToString(" · ")
                    if (extra.isNotBlank()) Text(extra, style = MaterialTheme.typography.bodySmall)
                    c.nota?.let { Text(if (it.length > 80) it.take(80) + "…" else it, style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}
