package cl.duoc.vitairos

import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.CheckInRepository
import cl.duoc.vitairos.viewmodel.CheckInViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CheckInViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<CheckInRepository>()
    private val c1 = CheckIn(1, "a@b.cl", 3, "Estudios", "Calma,Gratitud", 4, "ok", 100L)

    private fun vm(lista: List<CheckIn> = listOf(c1)): CheckInViewModel {
        coEvery { repo.listar("a@b.cl") } returns lista
        return CheckInViewModel(repo).also { it.setUsuario("a@b.cl") }
    }

    @Test fun cargaLaBitacoraAlElegirUsuario() {
        val v = vm()
        assertEquals(listOf(c1), v.checkins.value)
        assertFalse(v.cargando)
        assertNull(v.error)
    }

    @Test fun usuarioVacioLimpia() {
        val v = vm()
        v.setUsuario("")
        assertTrue(v.checkins.value.isEmpty())
    }

    @Test fun errorDeConexionAlCargar() {
        coEvery { repo.listar(any()) } throws IOException("sin red")
        val v = CheckInViewModel(repo)
        v.setUsuario("a@b.cl")
        assertTrue(v.error!!.contains("no hay conexión"))
        assertFalse(v.cargando)
    }

    @Test fun guardarSinAnimoNoLlamaAlServidor() {
        val v = vm()
        v.nuevo()
        var llamado = false
        v.guardar { llamado = true }
        assertFalse(llamado)
        assertNotNull(v.errAnimo)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test fun guardarNuevo() {
        val v = vm()
        v.nuevo()
        v.animo = 4; v.categoria = "Sueño"; v.etiquetas = setOf("Calma"); v.energia = 3; v.nota = "  buen día  "
        coEvery { repo.crear(any()) } returns c1
        var critico: Boolean? = null
        v.guardar { critico = it }
        assertEquals(false, critico)
        coVerify { repo.crear(match { it.id == 0L && it.nota == "buen día" && it.etiquetas == "Calma" && it.usuarioEmail == "a@b.cl" }) }
        assertFalse(v.guardando)
    }

    @Test fun notaLargaEsInvalida() {
        val v = vm()
        v.nuevo()
        v.animo = 3; v.nota = "x".repeat(281)
        v.guardar { }
        assertNotNull(v.errNota)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test fun editarActualizaElRegistroExistente() {
        val v = vm()
        v.editar(c1)
        assertEquals(setOf("Calma", "Gratitud"), v.etiquetas)
        assertEquals("ok", v.nota)
        v.animo = 5
        coEvery { repo.actualizar(1, any()) } returns c1
        v.guardar { }
        coVerify { repo.actualizar(1, match { it.id == 1L && it.animo == 5 && it.fecha == 100L && it.actualizadoEn != null }) }
    }

    @Test fun errorAlGuardarMuestraMensajeYNoNavega() {
        val v = vm()
        v.nuevo(); v.animo = 3
        coEvery { repo.crear(any()) } throws IOException("sin red")
        var llamado = false
        v.guardar { llamado = true }
        assertFalse(llamado)
        assertNotNull(v.error)
        assertFalse(v.guardando)
    }

    @Test fun notaCriticaActivaProtocoloAunqueElServidorFalle() {
        val v = vm()
        v.nuevo(); v.animo = 1; v.nota = "no quiero vivir"
        coEvery { repo.crear(any()) } throws IOException("sin red")
        var critico: Boolean? = null
        v.guardar { critico = it }
        assertEquals(true, critico)
    }

    @Test fun notaCriticaConServidorOk() {
        val v = vm()
        v.nuevo(); v.animo = 1; v.nota = "quiero morir"
        coEvery { repo.crear(any()) } returns c1
        var critico: Boolean? = null
        v.guardar { critico = it }
        assertEquals(true, critico)
    }

    @Test fun borrar() {
        val v = vm()
        coEvery { repo.eliminar(1, "a@b.cl") } returns Unit
        coEvery { repo.listar("a@b.cl") } returns emptyList()
        v.borrar(c1)
        assertTrue(v.checkins.value.isEmpty())
        coVerify { repo.eliminar(1, "a@b.cl") }
    }

    @Test fun errorAlBorrar() {
        val v = vm()
        coEvery { repo.eliminar(any(), any()) } throws IOException("x")
        v.borrar(c1)
        assertNotNull(v.error)
        assertEquals(1, v.checkins.value.size)
    }
}
