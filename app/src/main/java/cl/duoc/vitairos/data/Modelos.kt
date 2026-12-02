package cl.duoc.vitairos.data

import com.google.gson.annotations.SerializedName

// ---- Modelos que viajan entre la app y los microservicios (JSON <-> data class) ----

// usuarios-service
/** Lo que entrega el servidor (nunca incluye la contraseña). */
data class UsuarioDto(
    val email: String,
    val alias: String,
    val rol: String = "PERSONA",
    val contacto: String = "",
    val recCheckinOn: Boolean = true,
    val recHora: Int = 20,
    val recMinuto: Int = 0,
    val recCitaOn: Boolean = true
)

/** Usuario que usa la interfaz. El PIN de bloqueo es LOCAL: se guarda solo en el teléfono y nunca viaja al servidor. */
data class Usuario(
    val email: String,
    val alias: String,
    val rol: String = "PERSONA",
    val contacto: String = "",
    val pinHash: String? = null,
    val recCheckinOn: Boolean = true,
    val recHora: Int = 20,
    val recMinuto: Int = 0,
    val recCitaOn: Boolean = true
) {
    fun aPerfil() = PerfilRequest(alias, contacto, recCheckinOn, recHora, recMinuto, recCitaOn)
}

fun UsuarioDto.aUsuario(pinHash: String? = null) =
    Usuario(email, alias, rol, contacto, pinHash, recCheckinOn, recHora, recMinuto, recCitaOn)

data class RegistroRequest(val alias: String, val email: String, val clave: String, val rol: String, val contacto: String)
data class LoginRequest(val email: String, val clave: String)
data class PerfilRequest(
    val alias: String,
    val contacto: String,
    val recCheckinOn: Boolean,
    val recHora: Int,
    val recMinuto: Int,
    val recCitaOn: Boolean
)
data class PingDto(val estado: String)

// checkins-service
data class CheckIn(
    val id: Long = 0,                // 0 = aún no existe en el servidor
    val usuarioEmail: String,
    val animo: Int,
    val categoria: String? = null,
    val etiquetas: String = "",
    val energia: Int? = null,
    val nota: String? = null,
    val fecha: Long,
    val actualizadoEn: Long? = null
)

// citas-service
data class Bloque(val id: Int, val label: String, val dias: Int, val hora: Int)
data class Profesional(
    val id: Long,
    val nombre: String,
    val rol: String,
    val areas: List<String>,
    val descripcion: String,
    val bloques: List<Bloque>
)

data class Cita(
    val id: Long = 0,
    val usuarioEmail: String,
    val profesionalId: Long,
    val bloque: String,
    val fechaMs: Long,
    val motivo: String,
    val autorizaGuia: Boolean,
    val estado: String
)

/** Vista del profesional de prueba: la cita + alias de la persona + check-ins de los últimos 7 días (si autorizó). */
data class CitaAlias(val cita: Cita, val alias: String, val checkins7: Int)
data class EstadoRequest(val estado: String)

// API EXTERNA: Open-Meteo https://api.open-meteo.com/v1/forecast?current=temperature_2m,weather_code
data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("weather_code") val codigo: Int
)
data class ClimaResponse(val current: ClimaActual? = null)

/** Lo que muestra la tarjeta del Home. */
data class Clima(val temperatura: Double, val descripcion: String, val sugerencia: String)
