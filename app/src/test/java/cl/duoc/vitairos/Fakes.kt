package cl.duoc.vitairos

import cl.duoc.vitairos.data.SesionLocal

/** Sesión local en memoria (reemplaza a SharedPreferences en las pruebas). */
class FakeSesion(var email: String? = null, val pines: MutableMap<String, String> = mutableMapOf()) : SesionLocal {
    override fun emailGuardado() = email
    override fun guardarEmail(email: String?) { this.email = email }
    override fun pinHash(email: String) = pines[email]
    override fun guardarPinHash(email: String, hash: String?) {
        if (hash == null) pines.remove(email) else pines[email] = hash
    }
}
