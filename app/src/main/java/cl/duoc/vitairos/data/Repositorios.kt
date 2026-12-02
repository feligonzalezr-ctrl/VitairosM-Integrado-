package cl.duoc.vitairos.data

import cl.duoc.vitairos.data.remote.ApiConfig
import cl.duoc.vitairos.data.remote.CheckInsApi
import cl.duoc.vitairos.data.remote.CitasApi
import cl.duoc.vitairos.data.remote.ClimaApi
import cl.duoc.vitairos.data.remote.UsuariosApi
import cl.duoc.vitairos.util.ClimaTexto
import java.io.IOException
import retrofit2.Response

// Los repositorios aíslan al ViewModel de Retrofit (así se pueden mockear en las pruebas).

/** Resultado de registrar, iniciar sesión u obtener un usuario, ya traducido del código HTTP. */
sealed interface ResultadoAuth {
    data class Exito(val usuario: UsuarioDto) : ResultadoAuth
    object CorreoDuplicado : ResultadoAuth
    object CredencialesInvalidas : ResultadoAuth
    object NoEncontrado : ResultadoAuth
    data class Falla(val mensaje: String) : ResultadoAuth
}

class UsuarioRepository(private val api: UsuariosApi) {

    suspend fun registrar(req: RegistroRequest): ResultadoAuth = llamar { api.registrar(req) }

    suspend fun login(email: String, clave: String): ResultadoAuth = llamar { api.login(LoginRequest(email, clave)) }

    suspend fun obtener(email: String): ResultadoAuth = llamar { api.obtener(email) }

    suspend fun actualizar(email: String, perfil: PerfilRequest): ResultadoAuth = llamar { api.actualizar(email, perfil) }

    /** Prueba si usuarios-service responde y devuelve un texto legible para mostrar en pantalla. */
    suspend fun ping(): String =
        try {
            api.ping()
            "Servidor de usuarios OK (${ApiConfig.USUARIOS_URL})"
        } catch (e: Exception) {
            "Sin respuesta de ${ApiConfig.USUARIOS_URL} -> ${e.javaClass.simpleName}: ${e.message}"
        }

    private suspend fun llamar(bloque: suspend () -> Response<UsuarioDto>): ResultadoAuth =
        try {
            val r = bloque()
            val cuerpo = r.body()
            when {
                r.isSuccessful && cuerpo != null -> ResultadoAuth.Exito(cuerpo)
                r.code() == 409 -> ResultadoAuth.CorreoDuplicado
                r.code() == 401 -> ResultadoAuth.CredencialesInvalidas
                r.code() == 404 -> ResultadoAuth.NoEncontrado
                r.code() == 400 -> ResultadoAuth.Falla("El servidor rechazó los datos. Revisa el formulario.")
                else -> {
                    val detalle = runCatching { r.errorBody()?.string() }.getOrNull().orEmpty().take(200)
                    ResultadoAuth.Falla(
                        "El servidor respondió con error ${r.code()}" + if (detalle.isBlank()) "" else ": $detalle"
                    )
                }
            }
        } catch (e: IOException) {
            ResultadoAuth.Falla("No se pudo conectar con el servidor (${ApiConfig.USUARIOS_URL}): ${e.message}")
        } catch (e: Exception) {
            ResultadoAuth.Falla("Respuesta inesperada del servidor: ${e.javaClass.simpleName} ${e.message}")
        }
}

class CheckInRepository(private val api: CheckInsApi) {
    suspend fun listar(email: String): List<CheckIn> = api.listar(email)
    suspend fun crear(checkIn: CheckIn): CheckIn = api.crear(checkIn)
    suspend fun actualizar(id: Long, checkIn: CheckIn): CheckIn = api.actualizar(id, checkIn)
    suspend fun eliminar(id: Long, email: String) = api.eliminar(id, email)
}

class CitaRepository(private val api: CitasApi) {
    suspend fun profesionales(): List<Profesional> = api.profesionales()
    suspend fun listar(email: String): List<Cita> = api.listar(email)
    suspend fun vistaProfesional(): List<CitaAlias> = api.vistaProfesional()
    suspend fun crear(cita: Cita): Cita = api.crear(cita)
    suspend fun actualizar(id: Long, cita: Cita): Cita = api.actualizar(id, cita)
    suspend fun cambiarEstado(id: Long, estado: String): Cita = api.cambiarEstado(id, EstadoRequest(estado))
}

class ClimaRepository(private val api: ClimaApi) {
    /** Open-Meteo entrega el clima "actual" de las coordenadas pedidas; aquí se traduce a texto para la tarjeta del Home. */
    suspend fun actual(): Clima {
        val c = api.actual(ApiConfig.CLIMA_LATITUD, ApiConfig.CLIMA_LONGITUD, ApiConfig.CLIMA_CAMPOS, ApiConfig.CLIMA_ZONA).current
            ?: throw IllegalStateException("La API externa no entregó datos del clima")
        return Clima(c.temperatura, ClimaTexto.descripcion(c.codigo), ClimaTexto.sugerencia(c.codigo))
    }
}
