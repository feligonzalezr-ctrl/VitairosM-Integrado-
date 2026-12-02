package cl.duoc.vitairos.util

import java.security.MessageDigest
import java.text.Normalizer

/** Detección simple (demo) de expresiones críticas para activar el protocolo de ayuda urgente. */
object Seguridad {
    /** Hash SHA-256 en hexadecimal (se usa para el PIN local; el PIN nunca se guarda en texto plano). */
    fun hash(texto: String): String =
        MessageDigest.getInstance("SHA-256").digest(texto.toByteArray()).joinToString("") { "%02x".format(it) }

    private val CLAVES = listOf(
        "suicid", "quitarme la vida", "no quiero vivir", "quiero morir", "matarme",
        "acabar con todo", "hacerme dano", "autolesion", "no vale la pena vivir"
    )

    private fun normalizar(t: String): String =
        Normalizer.normalize(t.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    fun esCritico(texto: String?): Boolean {
        if (texto.isNullOrBlank()) return false
        val n = normalizar(texto)
        return CLAVES.any { n.contains(it) }
    }
}
