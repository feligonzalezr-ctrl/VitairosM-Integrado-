package cl.duoc.vitairos

import cl.duoc.vitairos.data.Clima
import cl.duoc.vitairos.data.ClimaRepository
import cl.duoc.vitairos.viewmodel.ChatViewModel
import cl.duoc.vitairos.viewmodel.ClimaViewModel
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ClimaYChatViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    @Test fun climaOk() {
        val repo = mockk<ClimaRepository>()
        coEvery { repo.actual() } returns Clima(17.0, "Despejado", "Camina")
        val v = ClimaViewModel(repo)
        v.cargar()
        assertEquals("Despejado", v.clima?.descripcion)
        assertNull(v.error)
        assertFalse(v.cargando)
    }

    @Test fun climaConErrorNoRompeLaApp() {
        val repo = mockk<ClimaRepository>()
        coEvery { repo.actual() } throws IOException("sin red")
        val v = ClimaViewModel(repo)
        v.cargar()
        assertNull(v.clima)
        assertEquals("Clima no disponible", v.error)
        assertFalse(v.cargando)
    }

    @Test fun chatGuiado() {
        val v = ChatViewModel()
        v.iniciar(); v.iniciar()
        assertEquals(1, v.mensajes.size)
        v.elegir("Me cuesta dormir", "sueno")
        assertEquals("sueno", v.nodo)
        assertEquals(3, v.mensajes.size)
        v.reiniciar()
        assertEquals(1, v.mensajes.size)
        assertEquals("raiz", v.nodo)
    }

    @Test fun chatTextoLibre() {
        val v = ChatViewModel()
        v.texto = "   "
        assertFalse(v.enviar())
        v.texto = "Estoy cansado"
        assertFalse(v.enviar())
        assertEquals("", v.texto)
        assertTrue(v.mensajes.size >= 2)
        v.texto = "quiero morir"
        assertTrue(v.enviar())
    }
}
