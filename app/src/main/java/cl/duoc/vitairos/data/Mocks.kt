package cl.duoc.vitairos.data

data class Paso(val accion: String, val porque: String, val destino: String)
data class Nodo(val texto: String, val opciones: List<Pair<String, String>> = emptyList(), val paso: Paso? = null)

/**
 * Contenido ficticio de demostración que vive dentro de la app (funciona sin conexión):
 * textos de seguridad, listas fijas del formulario y el árbol de la conversación guiada.
 * Los profesionales y las citas ya NO son mocks: vienen del microservicio citas-service.
 */
object Mocks {
    const val DISCLAIMER = "VITAIROS-M es una herramienta de orientación y acompañamiento general. No realiza diagnósticos, no prescribe tratamientos, no entrega terapia y no reemplaza la atención de profesionales de salud. Si existe riesgo inmediato o una emergencia, busca ayuda presencial y utiliza los canales oficiales de emergencia disponibles en Chile."

    val animos = listOf("Muy bajo", "Bajo", "Neutro", "Bien", "Muy bien")
    val categorias = listOf("Estudios", "Trabajo", "Relaciones", "Familia", "Sueño", "Bienestar", "Otro")
    val etiquetas = listOf("Ansiedad", "Frustración", "Cansancio", "Calma", "Gratitud")
    val areas = listOf("Estrés", "Sueño", "Relaciones", "Organización")

    val arbol = mapOf(
        "raiz" to Nodo(
            "Hola, soy VITAIROS-M. Oriento y acompaño de forma general; no hago diagnósticos ni reemplazo a un profesional. ¿Cómo te gustaría que te acompañe ahora?",
            listOf("Me siento sobrecargado/a" to "sobrecarga", "Me cuesta dormir" to "sueno",
                "Quiero ordenar mis ideas" to "ideas", "Quiero ver profesionales" to "prof")),
        "sobrecarga" to Nodo("Gracias por contarlo. Cuando todo se junta, una pausa pequeña puede ayudar. ¿Qué te gustaría probar?",
            listOf("Respiración guiada" to "resp", "Elegir una tarea pequeña" to "tarea")),
        "sueno" to Nodo("Si te sirve, puedes considerar una rutina corta para desconectar antes de dormir. ¿Qué prefieres?",
            listOf("Respiración guiada" to "resp", "Ver profesionales" to "prof")),
        "ideas" to Nodo("Escribir puede ayudar a ver las cosas con más claridad. ¿Te gustaría registrar cómo te sientes?",
            listOf("Sí, hacer un check-in" to "checkin")),
        "tarea" to Nodo("Puedes considerar elegir una sola tarea de cinco minutos y dejar el resto para después.",
            paso = Paso("Guardar para después", "Dividir la carga en pasos pequeños puede hacerla más manejable.", "guardar")),
        "resp" to Nodo("Probemos una respiración guiada de un minuto.",
            paso = Paso("Hacer actividad", "Una pausa breve puede ayudarte a bajar el ritmo.", "respiracion")),
        "checkin" to Nodo("Vamos a tu check-in.",
            paso = Paso("Registrar cómo me siento", "Ponerlo en palabras ayuda a tener contexto.", "checkin")),
        "prof" to Nodo("Puedes explorar profesionales ficticios de esta demo y pedir una cita.",
            paso = Paso("Explorar profesionales", "Un profesional puede acompañarte más allá de la orientación general.", "profesionales"))
    )
}
