package cl.duoc.vitairos.util

/** Reglas de validación centralizadas. Devuelven el mensaje de error o null si el dato es válido. */
object Validador {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun alias(v: String): String? = when {
        v.isBlank() -> "Cuéntanos cómo quieres que te llamemos"
        v.trim().length < 2 -> "Mínimo 2 caracteres"
        v.trim().length > 20 -> "Máximo 20 caracteres"
        else -> null
    }

    fun email(v: String): String? = when {
        v.isBlank() -> "El correo es obligatorio"
        !EMAIL.matches(v.trim()) -> "Revisa el formato del correo"
        else -> null
    }

    fun clave(v: String): String? = when {
        v.isBlank() -> "La contraseña es obligatoria"
        v.length < 6 -> "Mínimo 6 caracteres"
        v.none { it.isDigit() } -> "Incluye al menos un número"
        else -> null
    }

    fun telefono(v: String): String? {
        val n = v.count { it.isDigit() }
        return when {
            v.isBlank() -> "Agrega el número de una persona de confianza"
            n < 8 || n > 12 -> "Ingresa un número de 8 a 12 dígitos"
            else -> null
        }
    }

    fun animo(v: Int?): String? = if (v == null) "Elige cómo te sientes para guardar" else null
    fun nota(v: String): String? = if (v.length > 280) "Máximo 280 caracteres" else null

    fun motivo(v: String): String? = when {
        v.isBlank() -> "Cuéntanos brevemente el motivo"
        v.trim().length < 5 -> "Mínimo 5 caracteres"
        v.length > 200 -> "Máximo 200 caracteres"
        else -> null
    }

    fun pin(v: String): String? = if (v.length != 4 || !v.all { it.isDigit() }) "El PIN debe tener 4 dígitos" else null
}
