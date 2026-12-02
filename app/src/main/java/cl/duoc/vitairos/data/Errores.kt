package cl.duoc.vitairos.data

import java.io.IOException
import retrofit2.HttpException

/** Traduce las excepciones de Retrofit/OkHttp a un mensaje comprensible para la persona. */
object Errores {
    fun mensaje(e: Exception, accion: String): String = when (e) {
        is HttpException -> "No se pudo $accion (el servidor respondió con error ${e.code()})."
        is IOException -> "No se pudo $accion: no hay conexión con el servidor. ¿Están encendidos los microservicios?"
        else -> "No se pudo $accion (${e.javaClass.simpleName}: ${e.message})."
    }
}
