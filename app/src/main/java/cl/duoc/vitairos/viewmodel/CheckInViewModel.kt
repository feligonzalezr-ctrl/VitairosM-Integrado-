package cl.duoc.vitairos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.CheckInRepository
import cl.duoc.vitairos.data.Errores
import cl.duoc.vitairos.util.Seguridad
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** CRUD de check-ins emocionales: la persistencia es REMOTA (microservicio checkins-service). */
class CheckInViewModel(private val repo: CheckInRepository) : ViewModel() {

    private var correo = ""
    private val _checkins = MutableStateFlow<List<CheckIn>>(emptyList())
    val checkins: StateFlow<List<CheckIn>> = _checkins.asStateFlow()

    var cargando by mutableStateOf(false)
    /** true mientras se guarda un check-in en el servidor (evita enviarlo dos veces). */
    var guardando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    // Estado del formulario
    var editando by mutableStateOf<CheckIn?>(null)
    var animo by mutableStateOf<Int?>(null)
    var categoria by mutableStateOf<String?>(null)
    var etiquetas by mutableStateOf(setOf<String>())
    var energia by mutableStateOf<Int?>(null)
    var nota by mutableStateOf("")
    var intentado by mutableStateOf(false)

    val errAnimo get() = if (intentado) Validador.animo(animo) else null
    val errNota get() = if (intentado) Validador.nota(nota) else null

    /** Se llama al iniciar o cerrar sesión: cambia de persona y carga su bitácora. */
    fun setUsuario(email: String) {
        correo = email
        _checkins.value = emptyList()
        error = null
        if (email.isNotBlank()) cargar()
    }

    /** GET /api/checkins?usuarioEmail=... */
    fun cargar() {
        if (correo.isBlank()) return
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                _checkins.value = repo.listar(correo)
            } catch (e: Exception) {
                error = Errores.mensaje(e, "cargar tu historial")
            }
            cargando = false
        }
    }

    fun nuevo() {
        editando = null; animo = null; categoria = null; etiquetas = emptySet(); energia = null; nota = ""
        intentado = false; error = null
    }

    fun editar(c: CheckIn) {
        editando = c; animo = c.animo; categoria = c.categoria
        etiquetas = c.etiquetas.split(",").filter { it.isNotBlank() }.toSet()
        energia = c.energia; nota = c.nota ?: ""; intentado = false; error = null
    }

    /**
     * POST /api/checkins (nuevo) o PUT /api/checkins/{id} (edición).
     * Si la nota contiene una expresión crítica se llama a [alExito] con true aunque el servidor falle:
     * el protocolo de ayuda urgente nunca debe depender de la conexión.
     */
    fun guardar(alExito: (Boolean) -> Unit) {
        intentado = true
        if (errAnimo != null || errNota != null) return
        if (guardando) return
        val ahora = System.currentTimeMillis()
        val previo = editando
        val c = CheckIn(
            id = previo?.id ?: 0L, usuarioEmail = correo, animo = animo!!, categoria = categoria,
            etiquetas = etiquetas.joinToString(","), energia = energia, nota = nota.trim().ifBlank { null },
            fecha = previo?.fecha ?: ahora, actualizadoEn = if (previo != null) ahora else null
        )
        val critico = Seguridad.esCritico(nota)
        viewModelScope.launch {
            guardando = true
            error = null
            try {
                if (previo == null) repo.crear(c) else repo.actualizar(previo.id, c)
                _checkins.value = repo.listar(correo)
                guardando = false
                alExito(critico)
            } catch (e: Exception) {
                guardando = false
                if (critico) alExito(true) else error = Errores.mensaje(e, "guardar el check-in")
            }
        }
    }

    /** DELETE /api/checkins/{id} */
    fun borrar(c: CheckIn) {
        viewModelScope.launch {
            try {
                repo.eliminar(c.id, correo)
                _checkins.value = repo.listar(correo)
                error = null
            } catch (e: Exception) {
                error = Errores.mensaje(e, "eliminar el registro")
            }
        }
    }
}
