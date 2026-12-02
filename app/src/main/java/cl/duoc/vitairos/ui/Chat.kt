package cl.duoc.vitairos.ui

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.viewmodel.ChatViewModel
import kotlinx.coroutines.delay

@Composable
fun ChatScreen(vm: ChatViewModel, volver: () -> Unit, alAyuda: () -> Unit, alCrisis: () -> Unit, alPaso: (String) -> Unit) {
    val ctx = LocalContext.current
    val estado = rememberLazyListState()
    LaunchedEffect(Unit) { vm.iniciar() }
    LaunchedEffect(vm.mensajes.size) { if (vm.mensajes.isNotEmpty()) estado.animateScrollToItem(vm.mensajes.size - 1) }
    val nodo = Mocks.arbol.getValue(vm.nodo)

    Scaffold(topBar = { BarraSuperior("VITAIROS-M", volver, alAyuda) }) { p ->
        Column(Modifier.padding(p).fillMaxSize()) {
            LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), state = estado, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.mensajes.toList()) { m ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.esUsuario) Arrangement.End else Arrangement.Start) {
                        Surface(
                            shape = RoundedCornerShape(16.dp), color = if (m.esUsuario) AzulSuave else Mint,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) { Text(m.texto, Modifier.padding(12.dp)) }
                    }
                }
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val paso = nodo.paso
                if (paso != null) {
                    PasoCard(paso.accion, paso.porque) {
                        if (paso.destino == "guardar") Toast.makeText(ctx, "Guardado para después (demo)", Toast.LENGTH_SHORT).show()
                        else alPaso(paso.destino)
                    }
                    TextButton(onClick = { vm.reiniciar() }) { Text("Volver al inicio de la conversación") }
                } else {
                    nodo.opciones.forEach { (etiqueta, destino) -> BotonSecundario(etiqueta) { vm.elegir(etiqueta, destino) } }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        vm.texto, { vm.texto = it.take(280) }, Modifier.weight(1f),
                        placeholder = { Text("Escribe lo que quieras compartir") }, singleLine = true
                    )
                    IconButton(onClick = { if (vm.enviar()) alCrisis() }) { Icon(Icons.AutoMirrored.Filled.Send, "Enviar") }
                }
            }
        }
    }
}

@Composable
fun RespiracionScreen(volver: () -> Unit, alAyuda: () -> Unit) {
    var inhala by remember { mutableStateOf(true) }
    var segundos by remember { mutableStateOf(60) }
    LaunchedEffect(Unit) { while (true) { inhala = true; delay(4000); inhala = false; delay(4000) } }
    LaunchedEffect(Unit) { while (segundos > 0) { delay(1000); segundos-- } }
    val escala by animateFloatAsState(if (inhala) 1f else 0.6f, tween(4000), label = "respiracion")

    Scaffold(topBar = { BarraSuperior("Respiración guiada", volver, alAyuda) }) { p ->
        Column(
            Modifier.padding(p).fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(200.dp).scale(escala).background(Gradiente, CircleShape))
            Text(if (segundos == 0) "Listo. Gracias por darte este momento." else if (inhala) "Inhala" else "Exhala",
                style = MaterialTheme.typography.headlineMedium)
            Text("Sigue el ritmo del círculo. Quedan $segundos s.", color = Gris)
            Text("Es una pausa simple de autocuidado, no un tratamiento.", style = MaterialTheme.typography.bodySmall, color = Gris, textAlign = TextAlign.Center)
            BotonPrincipal(if (segundos == 0) "Terminar" else "Terminar antes", alClick = volver)
        }
    }
}
