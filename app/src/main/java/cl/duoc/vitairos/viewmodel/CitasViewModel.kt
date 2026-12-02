package cl.duoc.vitairos.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.Bloque
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.CitaAlias
import cl.duoc.vitairos.data.CitaRepository
import cl.duoc.vitairos.data.Errores
import cl.duoc.vitairos.data.Profesional
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

/** Programa el aviso previo a una cita. Es una interfaz para poder reemplazarla en las pruebas unitarias. */
interface ProgramadorAvisos {
    fun avisoCita(ctx: Context, fechaCitaMs: Long)
}

/** Implementación real: notificación 2 horas antes, con AlarmManager. */
object ProgramadorAndroid : ProgramadorAvisos {
    override fun avisoCita(ctx: Context, fechaCitaMs: Long) {
        Notificaciones.programar(ctx, 2000 + ((fechaCitaMs / 60000) % 1000).toInt(), fechaCitaMs - HORAS_AVISO * 3600 * 1000,
            "Tu cita se acerca", "Tienes una cita de demostración en dos horas.")
    }
}

const val HORAS_AVISO = 2L

/** Profesionales y citas: la persistencia es REMOTA (microservicio citas-service). */
class CitasViewModel(
    private val repo: CitaRepository,
    private val programador: ProgramadorAvisos = ProgramadorAndroid
) : ViewModel() {

    private var correo = ""
    private var vistaProfesionalActiva = false

    private val _profesionales = MutableStateFlow<List<Profesional>>(emptyList())
    val profesionales: StateFlow<List<Profesional>> = _profesionales.asStateFlow()
    private val _citas = MutableStateFlow<List<Cita>>(emptyList())
    val citas: StateFlow<List<Cita>> = _citas.asStateFlow()
    private val _citasProfesional = MutableStateFlow<List<CitaAlias>>(emptyList())
    val citasProfesional: StateFlow<List<CitaAlias>> = _citasProfesional.asStateFlow()

    var cargando by mutableStateOf(false)
    /** true mientras se guarda una cita en el servidor (evita enviarla dos veces). */
    var guardando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    var filtro by mutableStateOf<String?>(null)
    var profesional by mutableStateOf<Profesional?>(null)
    var bloque by mutableStateOf<Bloque?>(null)
    var motivo by mutableStateOf("")
    var autoriza by mutableStateOf(false)
    var intentado by mutableStateOf(false)
    var reprogramando by mutableStateOf<Cita?>(null)

    val errBloque get() = if (intentado && bloque == null) "Elige un horario" else null
    val errMotivo get() = if (intentado && reprogramando == null) Validador.motivo(motivo) else null

    /** Se llama al iniciar o cerrar sesión: cambia de persona y carga sus citas. */
    fun setUsuario(email: String) {
        correo = email
        _citas.value = emptyList()
        _citasProfesional.value = emptyList()
        vistaProfesionalActiva = false
        error = null
        if (email.isNotBlank()) cargarCitas()
    }

    /** Nombre del profesional para mostrar en las tarjetas de cita. */
    fun nombreProfesional(id: Long): String = _profesionales.value.firstOrNull { it.id == id }?.nombre ?: "Profesional (demo)"

    /** GET /api/profesionales */
    fun cargarProfesionales() {
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                _profesionales.value = repo.profesionales()
            } catch (e: Exception) {
                error = Errores.mensaje(e, "cargar los profesionales")
            }
            cargando = false
        }
    }

    /** GET /api/citas?usuarioEmail=... (también trae los profesionales para poder mostrar sus nombres). */
    fun cargarCitas() {
        if (correo.isBlank()) return
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                if (_profesionales.value.isEmpty()) _profesionales.value = repo.profesionales()
                _citas.value = repo.listar(correo)
            } catch (e: Exception) {
                error = Errores.mensaje(e, "cargar tus citas")
            }
            cargando = false
        }
    }

    /** GET /api/citas/profesional (vista del profesional de prueba). */
    fun cargarVistaProfesional() {
        vistaProfesionalActiva = true
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                _citasProfesional.value = repo.vistaProfesional()
            } catch (e: Exception) {
                error = Errores.mensaje(e, "cargar las citas")
            }
            cargando = false
        }
    }

    fun elegir(p: Profesional) {
        profesional = p; bloque = null; motivo = ""; autoriza = false; intentado = false; reprogramando = null
    }

    fun reprogramar(c: Cita) {
        elegir(_profesionales.value.firstOrNull { it.id == c.profesionalId } ?: return)
        reprogramando = c
    }

    private fun fechaBloque(b: Bloque): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, b.dias); set(Calendar.HOUR_OF_DAY, b.hora); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun avisoPrevio(ctx: Context, ms: Long, recordar: Boolean) {
        val en = ms - HORAS_AVISO * 3600 * 1000
        if (recordar && en > System.currentTimeMillis()) programador.avisoCita(ctx, ms)
    }

    /** POST /api/citas */
    fun confirmar(ctx: Context, recordar: Boolean, alExito: () -> Unit) {
        intentado = true
        val b = bloque; val p = profesional
        if (errBloque != null || errMotivo != null || b == null || p == null) return
        if (guardando) return
        val ms = fechaBloque(b)
        val c = Cita(usuarioEmail = correo, profesionalId = p.id, bloque = b.label, fechaMs = ms,
            motivo = motivo.trim(), autorizaGuia = autoriza, estado = "Solicitada")
        viewModelScope.launch {
            guardando = true
            error = null
            try {
                repo.crear(c)
                _citas.value = repo.listar(correo)
                guardando = false
                avisoPrevio(ctx, ms, recordar)
                alExito()
            } catch (e: Exception) {
                guardando = false
                error = Errores.mensaje(e, "agendar la cita")
            }
        }
    }

    /** PUT /api/citas/{id} */
    fun confirmarReprogramacion(ctx: Context, recordar: Boolean, alExito: () -> Unit) {
        intentado = true
        val b = bloque; val c = reprogramando
        if (errBloque != null || b == null || c == null) return
        if (guardando) return
        val ms = fechaBloque(b)
        viewModelScope.launch {
            guardando = true
            error = null
            try {
                repo.actualizar(c.id, c.copy(bloque = b.label, fechaMs = ms, estado = "Reprogramada"))
                _citas.value = repo.listar(correo)
                guardando = false
                avisoPrevio(ctx, ms, recordar)
                alExito()
            } catch (e: Exception) {
                guardando = false
                error = Errores.mensaje(e, "reprogramar la cita")
            }
        }
    }

    /** PUT /api/citas/{id}/estado (cancelar, confirmar, marcar como realizada). */
    fun cambiarEstado(c: Cita, estado: String) {
        viewModelScope.launch {
            error = null
            try {
                repo.cambiarEstado(c.id, estado)
                if (correo.isNotBlank()) _citas.value = repo.listar(correo)
                if (vistaProfesionalActiva) _citasProfesional.value = repo.vistaProfesional()
            } catch (e: Exception) {
                error = Errores.mensaje(e, "cambiar el estado de la cita")
            }
        }
    }
}
