package cl.duoc.vitairos.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.RegistroRequest
import cl.duoc.vitairos.data.ResultadoAuth
import cl.duoc.vitairos.data.SesionLocal
import cl.duoc.vitairos.data.Usuario
import cl.duoc.vitairos.data.UsuarioRepository
import cl.duoc.vitairos.data.aUsuario
import cl.duoc.vitairos.util.Notificaciones
import cl.duoc.vitairos.util.Seguridad
import cl.duoc.vitairos.util.Validador
import kotlinx.coroutines.launch

/**
 * Registro, inicio de sesión y perfil: las cuentas viven en el microservicio usuarios-service.
 * En el teléfono solo queda la sesión (correo) y el PIN de bloqueo local, a través de [SesionLocal].
 */
class AuthViewModel(private val repo: UsuarioRepository, private val sesion: SesionLocal) : ViewModel() {

    companion object {
        const val DEMO_EMAIL = "demo@vitairos.cl"
        const val DEMO_CLAVE = "demo123"
        const val DEMO_CONTACTO = "+56 9 1234 5678"
    }

    var alias by mutableStateOf("")
    var email by mutableStateOf("")
    var clave by mutableStateOf("")
    var contacto by mutableStateOf("")
    var rol by mutableStateOf("PERSONA")
    var intentado by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var acepto by mutableStateOf(false)
    var faltaAceptar by mutableStateOf(false)
    var usuario by mutableStateOf<Usuario?>(null)
    var pinDesbloqueado by mutableStateOf(true)

    /** true solo mientras se restaura la sesión al abrir la app. */
    var cargando by mutableStateOf(true)

    /** true mientras se espera la respuesta de un microservicio (registro, login, guardar perfil). */
    var trabajando by mutableStateOf(false)
    var info by mutableStateOf<String?>(null)
    var errPin by mutableStateOf<String?>(null)
    var errAliasPerfil by mutableStateOf<String?>(null)
    var errContactoPerfil by mutableStateOf<String?>(null)

    val errAlias get() = if (intentado) Validador.alias(alias) else null
    val errEmail get() = if (intentado) Validador.email(email) else null
    val errClave get() = if (intentado) Validador.clave(clave) else null
    val errClaveLogin get() = if (intentado && clave.isBlank()) "Ingresa tu contraseña" else null
    val errContacto get() = if (intentado) Validador.telefono(contacto) else null

    init {
        restaurarSesion()
    }

    /** GET /api/usuarios/{email}: si había una sesión guardada, se vuelve a cargar desde el servidor. */
    private fun restaurarSesion() {
        viewModelScope.launch {
            val guardado = sesion.emailGuardado()
            if (guardado != null) {
                val r = repo.obtener(guardado)
                if (r is ResultadoAuth.Exito) usuario = r.usuario.aUsuario(sesion.pinHash(guardado))
            }
            pinDesbloqueado = usuario?.pinHash == null
            cargando = false
        }
    }

    fun limpiar() {
        alias = ""; email = ""; clave = ""; contacto = ""; rol = "PERSONA"; intentado = false; error = null
    }

    private fun iniciar(u: Usuario) {
        usuario = u
        pinDesbloqueado = true
        sesion.guardarEmail(u.email)
        limpiar()
    }

    /** POST /api/usuarios/registro */
    fun registrar(alExito: () -> Unit) {
        intentado = true
        if (errAlias != null || errEmail != null || errClave != null || errContacto != null) return
        if (trabajando) return
        viewModelScope.launch {
            trabajando = true
            val r = repo.registrar(RegistroRequest(alias.trim(), email.trim().lowercase(), clave, rol, contacto.trim()))
            trabajando = false
            procesar(r, alExito)
        }
    }

    /** POST /api/usuarios/login */
    fun login(alExito: () -> Unit) {
        intentado = true
        if (errEmail != null || errClaveLogin != null) return
        if (trabajando) return
        viewModelScope.launch {
            trabajando = true
            val r = repo.login(email.trim().lowercase(), clave)
            trabajando = false
            procesar(r, alExito)
        }
    }

    /** Botón "Ingresar como Usuario Demo": entra con la cuenta ficticia (la crea si el servidor aún no la tiene). */
    fun demo(alExito: () -> Unit) {
        if (trabajando) return
        viewModelScope.launch {
            trabajando = true
            error = null
            var r = repo.login(DEMO_EMAIL, DEMO_CLAVE)
            if (r == ResultadoAuth.CredencialesInvalidas) {
                r = repo.registrar(RegistroRequest("Demo", DEMO_EMAIL, DEMO_CLAVE, "PERSONA", DEMO_CONTACTO))
            }
            trabajando = false
            procesar(r, alExito)
        }
    }

    private fun procesar(resultado: ResultadoAuth, alExito: () -> Unit) {
        when (resultado) {
            is ResultadoAuth.Exito -> {
                iniciar(resultado.usuario.aUsuario(sesion.pinHash(resultado.usuario.email)))
                alExito()
            }
            ResultadoAuth.CorreoDuplicado -> error = "Ese correo ya está registrado"
            ResultadoAuth.CredencialesInvalidas -> error = "Correo o contraseña incorrectos"
            ResultadoAuth.NoEncontrado -> error = "No encontramos esa cuenta"
            is ResultadoAuth.Falla -> error = resultado.mensaje
        }
    }

    /** Botón de diagnóstico de la pantalla inicial. */
    fun probarConexion() {
        viewModelScope.launch {
            info = "Probando conexión..."
            info = repo.ping()
        }
    }

    fun cerrarSesion() {
        usuario = null
        pinDesbloqueado = true
        sesion.guardarEmail(null)
        limpiar()
    }

    /** PUT /api/usuarios/{email}: guarda perfil y preferencias de recordatorios (se muestra el cambio de inmediato). */
    fun actualizar(u: Usuario) {
        usuario = u
        viewModelScope.launch {
            val r = repo.actualizar(u.email, u.aPerfil())
            info = when (r) {
                is ResultadoAuth.Exito -> null
                is ResultadoAuth.Falla -> "No se pudo guardar en el servidor: ${r.mensaje}"
                else -> "No se pudo guardar en el servidor"
            }
        }
    }

    fun guardarPerfil(nuevoAlias: String, nuevoContacto: String): Boolean {
        errAliasPerfil = Validador.alias(nuevoAlias)
        errContactoPerfil = Validador.telefono(nuevoContacto)
        if (errAliasPerfil != null || errContactoPerfil != null) return false
        usuario?.let { actualizar(it.copy(alias = nuevoAlias.trim(), contacto = nuevoContacto.trim())) }
        return true
    }

    // ---- Bloqueo con PIN: es LOCAL, solo se guarda en el teléfono ----

    fun activarPin(pin: String): Boolean {
        errPin = Validador.pin(pin)
        if (errPin != null) return false
        usuario?.let {
            val hash = Seguridad.hash(pin)
            sesion.guardarPinHash(it.email, hash)
            usuario = it.copy(pinHash = hash)
        }
        return true
    }

    fun quitarPin() {
        usuario?.let {
            sesion.guardarPinHash(it.email, null)
            usuario = it.copy(pinHash = null)
        }
    }

    fun desbloquear(pin: String): Boolean {
        val ok = usuario?.pinHash == Seguridad.hash(pin)
        if (ok) pinDesbloqueado = true
        return ok
    }

    fun reprogramar(ctx: Context) {
        val u = usuario ?: return
        if (u.recCheckinOn) {
            Notificaciones.programar(ctx, 1001, Notificaciones.proximaHora(u.recHora, u.recMinuto),
                "Check-in de bienestar", "¿Te gustaría registrar cómo estás hoy? Cuando quieras.", u.recHora, u.recMinuto)
        } else {
            Notificaciones.cancelar(ctx, 1001)
        }
    }
}
