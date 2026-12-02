package cl.duoc.vitairos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cl.duoc.vitairos.data.Mocks
import cl.duoc.vitairos.util.Seguridad

data class Msg(val texto: String, val esUsuario: Boolean)

/** Orientación conversacional guiada por un árbol de decisiones fijo (sin IA real). */
class ChatViewModel : ViewModel() {
    val mensajes = mutableStateListOf<Msg>()
    var nodo by mutableStateOf("raiz")
    var texto by mutableStateOf("")

    fun iniciar() {
        if (mensajes.isEmpty()) mensajes.add(Msg(Mocks.arbol.getValue("raiz").texto, false))
    }

    fun elegir(etiqueta: String, destino: String) {
        mensajes.add(Msg(etiqueta, true))
        nodo = destino
        mensajes.add(Msg(Mocks.arbol.getValue(destino).texto, false))
    }

    /** Devuelve true si el mensaje contiene una expresión crítica y hay que activar el protocolo de ayuda urgente. */
    fun enviar(): Boolean {
        val t = texto.trim()
        if (t.isEmpty()) return false
        texto = ""
        mensajes.add(Msg(t, true))
        if (Seguridad.esCritico(t)) return true
        mensajes.add(Msg("Gracias por contarlo. ¿Cómo te gustaría que te acompañe ahora?", false))
        nodo = "raiz"
        return false
    }

    fun reiniciar() {
        mensajes.clear(); nodo = "raiz"; iniciar()
    }
}
