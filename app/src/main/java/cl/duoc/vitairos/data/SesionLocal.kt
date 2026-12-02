package cl.duoc.vitairos.data

import android.content.SharedPreferences

/**
 * Lo único que queda guardado en el teléfono: quién tenía la sesión abierta y el PIN de bloqueo (cifrado con hash).
 * Es una interfaz para poder reemplazarla por una versión falsa en las pruebas unitarias.
 */
interface SesionLocal {
    fun emailGuardado(): String?
    fun guardarEmail(email: String?)
    fun pinHash(email: String): String?
    fun guardarPinHash(email: String, hash: String?)
}

class SesionPrefs(private val prefs: SharedPreferences) : SesionLocal {
    override fun emailGuardado(): String? = prefs.getString("email", null)

    override fun guardarEmail(email: String?) {
        prefs.edit().apply { if (email == null) remove("email") else putString("email", email) }.apply()
    }

    override fun pinHash(email: String): String? = prefs.getString("pin_$email", null)

    override fun guardarPinHash(email: String, hash: String?) {
        prefs.edit().apply { if (hash == null) remove("pin_$email") else putString("pin_$email", hash) }.apply()
    }
}
