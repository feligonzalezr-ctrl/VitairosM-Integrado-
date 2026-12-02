package cl.duoc.vitairos

import cl.duoc.vitairos.util.ClimaTexto
import cl.duoc.vitairos.util.Seguridad
import cl.duoc.vitairos.util.Validador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UtilTest {
    @Test fun alias() {
        assertNotNull(Validador.alias(""))
        assertNotNull(Validador.alias("a"))
        assertNotNull(Validador.alias("a".repeat(21)))
        assertNull(Validador.alias("Ana"))
    }

    @Test fun email() {
        assertNotNull(Validador.email(""))
        assertNotNull(Validador.email("sin-arroba"))
        assertNull(Validador.email("ana@correo.cl"))
    }

    @Test fun clave() {
        assertNotNull(Validador.clave(""))
        assertNotNull(Validador.clave("abc"))
        assertNotNull(Validador.clave("abcdefg"))
        assertNull(Validador.clave("abc123"))
    }

    @Test fun telefono() {
        assertNotNull(Validador.telefono(""))
        assertNotNull(Validador.telefono("123"))
        assertNotNull(Validador.telefono("1".repeat(13)))
        assertNull(Validador.telefono("+56 9 1234 5678"))
    }

    @Test fun otrosCampos() {
        assertNotNull(Validador.animo(null))
        assertNull(Validador.animo(3))
        assertNotNull(Validador.nota("x".repeat(281)))
        assertNull(Validador.nota("ok"))
        assertNotNull(Validador.motivo(""))
        assertNotNull(Validador.motivo("hola"))
        assertNotNull(Validador.motivo("x".repeat(201)))
        assertNull(Validador.motivo("Quiero conversar"))
        assertNotNull(Validador.pin("12"))
        assertNotNull(Validador.pin("12ab"))
        assertNull(Validador.pin("1234"))
    }

    @Test fun hashEsDeterministaYNoEsElTexto() {
        assertEquals(Seguridad.hash("1234"), Seguridad.hash("1234"))
        assertNotEquals("1234", Seguridad.hash("1234"))
        assertEquals(64, Seguridad.hash("1234").length)
    }

    @Test fun deteccionCritica() {
        assertTrue(Seguridad.esCritico("A veces pienso en quitarme la vida"))
        assertTrue(Seguridad.esCritico("QUIERO MORIR"))
        assertFalse(Seguridad.esCritico("Hoy fue un día tranquilo"))
        assertFalse(Seguridad.esCritico(null))
        assertFalse(Seguridad.esCritico("   "))
    }

    @Test fun climaTexto() {
        assertEquals("Despejado", ClimaTexto.descripcion(0))
        assertEquals("Parcialmente nublado", ClimaTexto.descripcion(2))
        assertEquals("Nublado", ClimaTexto.descripcion(3))
        assertEquals("Con niebla", ClimaTexto.descripcion(45))
        assertEquals("Llovizna", ClimaTexto.descripcion(53))
        assertEquals("Lluvia", ClimaTexto.descripcion(63))
        assertEquals("Nieve", ClimaTexto.descripcion(73))
        assertEquals("Chubascos", ClimaTexto.descripcion(81))
        assertEquals("Chubascos de nieve", ClimaTexto.descripcion(85))
        assertEquals("Tormenta", ClimaTexto.descripcion(95))
        assertEquals("Sin información", ClimaTexto.descripcion(999))
        assertTrue(ClimaTexto.esAgradable(1))
        assertFalse(ClimaTexto.esAgradable(63))
        assertTrue(ClimaTexto.sugerencia(0).contains("caminata"))
        assertTrue(ClimaTexto.sugerencia(63).contains("en casa"))
    }
}
