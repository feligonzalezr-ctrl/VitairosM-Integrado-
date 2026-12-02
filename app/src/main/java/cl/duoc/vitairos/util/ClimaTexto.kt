package cl.duoc.vitairos.util

/** Traduce los códigos WMO de Open-Meteo a texto en español y a una sugerencia amable (no clínica). */
object ClimaTexto {

    fun descripcion(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Con niebla"
        in 51..57 -> "Llovizna"
        in 61..67 -> "Lluvia"
        in 71..77 -> "Nieve"
        in 80..82 -> "Chubascos"
        85, 86 -> "Chubascos de nieve"
        in 95..99 -> "Tormenta"
        else -> "Sin información"
    }

    /** Cielo agradable o no: decide si la idea es salir un rato o hacer una pausa dentro de casa. */
    fun esAgradable(codigo: Int): Boolean = codigo in 0..3

    fun sugerencia(codigo: Int): String =
        if (esAgradable(codigo)) "Si te sirve, una caminata corta al aire libre puede ser una buena pausa."
        else "Si te sirve, es un buen momento para una pausa en casa: una bebida tibia y unas respiraciones lentas."
}
