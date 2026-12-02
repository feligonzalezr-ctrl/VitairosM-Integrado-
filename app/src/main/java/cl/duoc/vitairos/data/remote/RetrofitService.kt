package cl.duoc.vitairos.data.remote

import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.CitaAlias
import cl.duoc.vitairos.data.ClimaResponse
import cl.duoc.vitairos.data.EstadoRequest
import cl.duoc.vitairos.data.LoginRequest
import cl.duoc.vitairos.data.PerfilRequest
import cl.duoc.vitairos.data.PingDto
import cl.duoc.vitairos.data.Profesional
import cl.duoc.vitairos.data.RegistroRequest
import cl.duoc.vitairos.data.UsuarioDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

object ApiConfig {
    // 10.0.2.2 = "localhost" del PC visto desde el emulador de Android.
    // Con celular físico: usa la IP de tu PC en la WiFi, ej: "http://192.168.1.50:8081/"
    const val USUARIOS_URL = "http://10.0.2.2:8081/"
    const val CHECKINS_URL = "http://10.0.2.2:8082/"
    const val CITAS_URL = "http://10.0.2.2:8083/"

    // API externa (pública, sin API key): clima actual en Valparaíso (sede Duoc UC)
    const val CLIMA_URL = "https://api.open-meteo.com/"
    const val CLIMA_LATITUD = -33.05
    const val CLIMA_LONGITUD = -71.62
    const val CLIMA_CAMPOS = "temperature_2m,weather_code"
    const val CLIMA_ZONA = "America/Santiago"
}

// ---- Microservicio propio: usuarios-service (puerto 8081) ----
interface UsuariosApi {
    @GET("api/usuarios/ping")
    suspend fun ping(): PingDto

    @POST("api/usuarios/registro")
    suspend fun registrar(@Body req: RegistroRequest): Response<UsuarioDto>

    @POST("api/usuarios/login")
    suspend fun login(@Body req: LoginRequest): Response<UsuarioDto>

    @GET("api/usuarios/{email}")
    suspend fun obtener(@Path("email") email: String): Response<UsuarioDto>

    @PUT("api/usuarios/{email}")
    suspend fun actualizar(@Path("email") email: String, @Body perfil: PerfilRequest): Response<UsuarioDto>
}

// ---- Microservicio propio: checkins-service (puerto 8082) ----
interface CheckInsApi {
    @GET("api/checkins/ping")
    suspend fun ping(): PingDto

    @GET("api/checkins")
    suspend fun listar(@Query("usuarioEmail") email: String): List<CheckIn>

    @POST("api/checkins")
    suspend fun crear(@Body checkIn: CheckIn): CheckIn

    @PUT("api/checkins/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body checkIn: CheckIn): CheckIn

    @DELETE("api/checkins/{id}")
    suspend fun eliminar(@Path("id") id: Long, @Query("usuarioEmail") email: String)
}

// ---- Microservicio propio: citas-service (puerto 8083): profesionales y citas ----
interface CitasApi {
    @GET("api/citas/ping")
    suspend fun ping(): PingDto

    @GET("api/profesionales")
    suspend fun profesionales(): List<Profesional>

    @GET("api/citas")
    suspend fun listar(@Query("usuarioEmail") email: String): List<Cita>

    @GET("api/citas/profesional")
    suspend fun vistaProfesional(): List<CitaAlias>

    @POST("api/citas")
    suspend fun crear(@Body cita: Cita): Cita

    @PUT("api/citas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body cita: Cita): Cita

    @PUT("api/citas/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body req: EstadoRequest): Cita
}

// ---- API EXTERNA (de un tercero, solo la consumimos) ----
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun actual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") campos: String,
        @Query("timezone") zona: String
    ): ClimaResponse
}

/**
 * Único lugar donde se construye Retrofit. Hay 4 clientes con 4 baseUrl distintas:
 * tres microservicios propios (http local) y una API externa (https).
 */
object RetrofitService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    private fun <T> crear(baseUrl: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)

    val usuariosApi: UsuariosApi by lazy { crear(ApiConfig.USUARIOS_URL, UsuariosApi::class.java) }
    val checkInsApi: CheckInsApi by lazy { crear(ApiConfig.CHECKINS_URL, CheckInsApi::class.java) }
    val citasApi: CitasApi by lazy { crear(ApiConfig.CITAS_URL, CitasApi::class.java) }
    val climaApi: ClimaApi by lazy { crear(ApiConfig.CLIMA_URL, ClimaApi::class.java) }
}
