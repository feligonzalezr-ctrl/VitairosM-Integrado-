package cl.duoc.vitairos

import cl.duoc.vitairos.data.CheckIn
import cl.duoc.vitairos.data.CheckInRepository
import cl.duoc.vitairos.data.Cita
import cl.duoc.vitairos.data.CitaRepository
import cl.duoc.vitairos.data.ClimaActual
import cl.duoc.vitairos.data.ClimaRepository
import cl.duoc.vitairos.data.ClimaResponse
import cl.duoc.vitairos.data.EstadoRequest
import cl.duoc.vitairos.data.PerfilRequest
import cl.duoc.vitairos.data.PingDto
import cl.duoc.vitairos.data.RegistroRequest
import cl.duoc.vitairos.data.ResultadoAuth
import cl.duoc.vitairos.data.UsuarioDto
import cl.duoc.vitairos.data.UsuarioRepository
import cl.duoc.vitairos.data.remote.CheckInsApi
import cl.duoc.vitairos.data.remote.CitasApi
import cl.duoc.vitairos.data.remote.ClimaApi
import cl.duoc.vitairos.data.remote.UsuariosApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class RepositoriosTest {
    private val dto = UsuarioDto("ana@correo.cl", "Ana")
    private val reg = RegistroRequest("Ana", "ana@correo.cl", "abc123", "PERSONA", "+56 9 1234 5678")

    private fun usuarios(r: Response<UsuarioDto>): UsuarioRepository {
        val api = mockk<UsuariosApi>()
        coEvery { api.registrar(any()) } returns r
        coEvery { api.login(any()) } returns r
        coEvery { api.obtener(any()) } returns r
        coEvery { api.actualizar(any(), any()) } returns r
        return UsuarioRepository(api)
    }

    private fun error(codigo: Int, cuerpo: String = "") = Response.error<UsuarioDto>(codigo, cuerpo.toResponseBody(null))

    @Test fun exito() = runBlocking {
        val r = usuarios(Response.success(dto))
        assertEquals(ResultadoAuth.Exito(dto), r.registrar(reg))
        assertEquals(ResultadoAuth.Exito(dto), r.login("ana@correo.cl", "abc123"))
        assertEquals(ResultadoAuth.Exito(dto), r.obtener("ana@correo.cl"))
        assertEquals(ResultadoAuth.Exito(dto), r.actualizar("ana@correo.cl", PerfilRequest("Ana", "12345678", true, 20, 0, true)))
    }

    @Test fun codigosHttp() = runBlocking {
        assertEquals(ResultadoAuth.CorreoDuplicado, usuarios(error(409)).registrar(reg))
        assertEquals(ResultadoAuth.CredencialesInvalidas, usuarios(error(401)).login("a@b.cl", "x"))
        assertEquals(ResultadoAuth.NoEncontrado, usuarios(error(404)).obtener("a@b.cl"))
        assertTrue(usuarios(error(400)).registrar(reg) is ResultadoAuth.Falla)
        val f = usuarios(error(500, "boom")).registrar(reg) as ResultadoAuth.Falla
        assertTrue(f.mensaje.contains("500") && f.mensaje.contains("boom"))
        val f2 = usuarios(error(503)).registrar(reg) as ResultadoAuth.Falla
        assertTrue(f2.mensaje.contains("503"))
    }

    @Test fun cuerpoVacioEsFalla() = runBlocking {
        assertTrue(usuarios(Response.success<UsuarioDto>(null)).login("a@b.cl", "x") is ResultadoAuth.Falla)
    }

    @Test fun sinConexionYErrorInesperado() = runBlocking {
        val api = mockk<UsuariosApi>()
        coEvery { api.login(any()) } throws IOException("sin red")
        coEvery { api.obtener(any()) } throws IllegalStateException("raro")
        val r = UsuarioRepository(api)
        assertTrue((r.login("a@b.cl", "x") as ResultadoAuth.Falla).mensaje.contains("No se pudo conectar"))
        assertTrue((r.obtener("a@b.cl") as ResultadoAuth.Falla).mensaje.contains("inesperada"))
    }

    @Test fun ping() = runBlocking {
        val api = mockk<UsuariosApi>()
        coEvery { api.ping() } returns PingDto("ok")
        assertTrue(UsuarioRepository(api).ping().contains("OK"))
        coEvery { api.ping() } throws IOException("x")
        assertTrue(UsuarioRepository(api).ping().contains("Sin respuesta"))
    }

    @Test fun checkIns() = runBlocking {
        val api = mockk<CheckInsApi>()
        val c = CheckIn(1, "a@b.cl", 3, fecha = 1L)
        coEvery { api.listar("a@b.cl") } returns listOf(c)
        coEvery { api.crear(c) } returns c
        coEvery { api.actualizar(1, c) } returns c
        coEvery { api.eliminar(1, "a@b.cl") } returns Unit
        val repo = CheckInRepository(api)
        assertEquals(listOf(c), repo.listar("a@b.cl"))
        assertEquals(c, repo.crear(c))
        assertEquals(c, repo.actualizar(1, c))
        repo.eliminar(1, "a@b.cl")
        coVerify { api.eliminar(1, "a@b.cl") }
    }

    @Test fun citas() = runBlocking {
        val api = mockk<CitasApi>()
        val c = Cita(1, "a@b.cl", 1, "Tarde 16:00", 1L, "Motivo de prueba", false, "Solicitada")
        coEvery { api.profesionales() } returns emptyList()
        coEvery { api.listar("a@b.cl") } returns listOf(c)
        coEvery { api.vistaProfesional() } returns emptyList()
        coEvery { api.crear(c) } returns c
        coEvery { api.actualizar(1, c) } returns c
        coEvery { api.cambiarEstado(1, EstadoRequest("Cancelada")) } returns c.copy(estado = "Cancelada")
        val repo = CitaRepository(api)
        assertTrue(repo.profesionales().isEmpty())
        assertEquals(listOf(c), repo.listar("a@b.cl"))
        assertTrue(repo.vistaProfesional().isEmpty())
        assertEquals(c, repo.crear(c))
        assertEquals(c, repo.actualizar(1, c))
        assertEquals("Cancelada", repo.cambiarEstado(1, "Cancelada").estado)
    }

    @Test fun clima() = runBlocking {
        val api = mockk<ClimaApi>()
        coEvery { api.actual(any(), any(), any(), any()) } returns ClimaResponse(ClimaActual(17.4, 0))
        val c = ClimaRepository(api).actual()
        assertEquals(17.4, c.temperatura, 0.001)
        assertEquals("Despejado", c.descripcion)
        coEvery { api.actual(any(), any(), any(), any()) } returns ClimaResponse(null)
        try {
            ClimaRepository(api).actual()
            throw AssertionError("debía fallar")
        } catch (e: IllegalStateException) {
            assertTrue(e.message!!.contains("clima"))
        }
    }
}
