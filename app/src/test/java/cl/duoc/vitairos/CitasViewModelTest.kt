package cl.duoc.vitairos

import android.content.Context
import cl.duoc.vitairos.data.Bloque
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.CitaAlias
import cl.duoc.vitairos.data.CitaRepository
import cl.duoc.vitairos.data.Profesional
import cl.duoc.vitairos.viewmodel.CitasViewModel
import cl.duoc.vitairos.viewmodel.ProgramadorAvisos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CitasViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<CitaRepository>()
    private val avisos = mockk<ProgramadorAvisos>(relaxed = true)
    private val ctx = mockk<Context>()
    private val bloque = Bloque(2, "Tarde 16:00", 2, 16)
    private val prof = Profesional(1, "Dra. Demo", "Psicóloga", listOf("Sueño"), "Perfil ficticio", listOf(bloque))
    private val cita = Cita(5, "a@b.cl", 1, "Tarde 16:00", 1L, "Quiero conversar", true, "Solicitada")

    private fun vm(): CitasViewModel {
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.listar("a@b.cl") } returns listOf(cita)
        return CitasViewModel(repo, avisos).also { it.setUsuario("a@b.cl") }
    }

    @Test fun cargaCitasYProfesionalesAlElegirUsuario() {
        val v = vm()
        assertEquals(listOf(cita), v.citas.value)
        assertEquals("Dra. Demo", v.nombreProfesional(1))
        assertEquals("Profesional (demo)", v.nombreProfesional(99))
    }

    @Test fun usuarioVacioLimpia() {
        val v = vm()
        v.setUsuario("")
        assertTrue(v.citas.value.isEmpty())
    }

    @Test fun cargarProfesionalesYError() {
        val v = vm()
        v.cargarProfesionales()
        assertEquals(1, v.profesionales.value.size)
        coEvery { repo.profesionales() } throws IOException("x")
        v.cargarProfesionales()
        assertNotNull(v.error)
        assertFalse(v.cargando)
    }

    @Test fun errorAlCargarCitas() {
        coEvery { repo.profesionales() } returns listOf(prof)
        coEvery { repo.listar(any()) } throws IOException("x")
        val v = CitasViewModel(repo, avisos)
        v.setUsuario("a@b.cl")
        assertTrue(v.error!!.contains("tus citas"))
    }

    @Test fun vistaProfesional() {
        val v = vm()
        coEvery { repo.vistaProfesional() } returns listOf(CitaAlias(cita, "Ana", 3))
        v.cargarVistaProfesional()
        assertEquals(3, v.citasProfesional.value.first().checkins7)
        coEvery { repo.vistaProfesional() } throws IOException("x")
        v.cargarVistaProfesional()
        assertNotNull(v.error)
    }

    @Test fun confirmarSinDatosNoLlamaAlServidor() {
        val v = vm()
        v.elegir(prof)
        var ok = false
        v.confirmar(ctx, true) { ok = true }
        assertFalse(ok)
        assertNotNull(v.errBloque)
        assertNotNull(v.errMotivo)
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    @Test fun confirmarCreaLaCitaYProgramaAviso() {
        val v = vm()
        v.elegir(prof)
        v.bloque = bloque; v.motivo = "  Necesito orientación  "; v.autoriza = true
        coEvery { repo.crear(any()) } returns cita
        var ok = false
        v.confirmar(ctx, true) { ok = true }
        assertTrue(ok)
        coVerify { repo.crear(match { it.motivo == "Necesito orientación" && it.autorizaGuia && it.estado == "Solicitada" && it.profesionalId == 1L }) }
        verify { avisos.avisoCita(ctx, any()) }
        assertFalse(v.guardando)
    }

    @Test fun confirmarSinRecordatorioNoProgramaAviso() {
        val v = vm()
        v.elegir(prof)
        v.bloque = bloque; v.motivo = "Necesito orientación"
        coEvery { repo.crear(any()) } returns cita
        v.confirmar(ctx, false) { }
        verify(exactly = 0) { avisos.avisoCita(any(), any()) }
    }

    @Test fun errorAlConfirmar() {
        val v = vm()
        v.elegir(prof)
        v.bloque = bloque; v.motivo = "Necesito orientación"
        coEvery { repo.crear(any()) } throws IOException("x")
        var ok = false
        v.confirmar(ctx, true) { ok = true }
        assertFalse(ok)
        assertTrue(v.error!!.contains("agendar"))
        assertFalse(v.guardando)
    }

    @Test fun reprogramar() {
        val v = vm()
        v.reprogramar(cita)
        assertEquals(cita, v.reprogramando)
        assertNull(v.errMotivo)
        v.bloque = bloque
        coEvery { repo.actualizar(5, any()) } returns cita
        var ok = false
        v.confirmarReprogramacion(ctx, true) { ok = true }
        assertTrue(ok)
        coVerify { repo.actualizar(5, match { it.estado == "Reprogramada" && it.bloque == "Tarde 16:00" }) }
    }

    @Test fun reprogramarSinHorarioONoExisteProfesional() {
        val v = vm()
        v.reprogramar(cita.copy(profesionalId = 99))
        assertNull(v.reprogramando)
        v.reprogramar(cita)
        var ok = false
        v.confirmarReprogramacion(ctx, true) { ok = true }
        assertFalse(ok)
        assertNotNull(v.errBloque)
    }

    @Test fun errorAlReprogramar() {
        val v = vm()
        v.reprogramar(cita)
        v.bloque = bloque
        coEvery { repo.actualizar(any(), any()) } throws IOException("x")
        v.confirmarReprogramacion(ctx, false) { }
        assertTrue(v.error!!.contains("reprogramar"))
    }

    @Test fun cambiarEstadoRecargaLasListas() {
        val v = vm()
        coEvery { repo.cambiarEstado(5, "Cancelada") } returns cita.copy(estado = "Cancelada")
        coEvery { repo.listar("a@b.cl") } returns listOf(cita.copy(estado = "Cancelada"))
        coEvery { repo.vistaProfesional() } returns emptyList()
        v.cargarVistaProfesional()
        v.cambiarEstado(cita, "Cancelada")
        assertEquals("Cancelada", v.citas.value.first().estado)
        coVerify(atLeast = 2) { repo.vistaProfesional() }
    }

    @Test fun errorAlCambiarEstado() {
        val v = vm()
        coEvery { repo.cambiarEstado(any(), any()) } throws IOException("x")
        v.cambiarEstado(cita, "Cancelada")
        assertTrue(v.error!!.contains("estado"))
    }
}
