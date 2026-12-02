package cl.duoc.vitairos

import cl.duoc.vitairos.data.PerfilRequest
import cl.duoc.vitairos.data.ResultadoAuth
import cl.duoc.vitairos.data.UsuarioDto
import cl.duoc.vitairos.data.UsuarioRepository
import cl.duoc.vitairos.util.Seguridad
import cl.duoc.vitairos.viewmodel.AuthViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val dto = UsuarioDto("ana@correo.cl", "Ana", contacto = "+56 9 1234 5678")
    private val repo = mockk<UsuarioRepository>()

    private fun vm(sesion: FakeSesion = FakeSesion()) = AuthViewModel(repo, sesion)

    private fun AuthViewModel.llenarRegistro() {
        alias = "Ana"; email = "Ana@Correo.cl"; clave = "abc123"; contacto = "+56 9 1234 5678"
    }

    @Test fun sinSesionGuardadaTerminaDeCargar() {
        val v = vm()
        assertFalse(v.cargando)
        assertNull(v.usuario)
    }

    @Test fun restauraSesionDesdeElServidorConPinLocal() {
        coEvery { repo.obtener("ana@correo.cl") } returns ResultadoAuth.Exito(dto)
        val v = vm(FakeSesion("ana@correo.cl", mutableMapOf("ana@correo.cl" to "hash")))
        assertEquals("Ana", v.usuario?.alias)
        assertEquals("hash", v.usuario?.pinHash)
        assertFalse(v.pinDesbloqueado)
        assertFalse(v.cargando)
    }

    @Test fun sesionGuardadaPeroServidorCaido() {
        coEvery { repo.obtener(any()) } returns ResultadoAuth.Falla("sin red")
        val v = vm(FakeSesion("ana@correo.cl"))
        assertNull(v.usuario)
        assertFalse(v.cargando)
    }

    @Test fun registroInvalidoNoLlamaAlServidor() {
        val v = vm()
        var ok = false
        v.registrar { ok = true }
        assertFalse(ok)
        assertNotNull(v.errAlias)
        assertNotNull(v.errEmail)
        assertNotNull(v.errClave)
        assertNotNull(v.errContacto)
        coVerify(exactly = 0) { repo.registrar(any()) }
    }

    @Test fun registroExitoso() {
        coEvery { repo.registrar(any()) } returns ResultadoAuth.Exito(dto)
        val sesion = FakeSesion()
        val v = vm(sesion)
        v.llenarRegistro()
        var ok = false
        v.registrar { ok = true }
        assertTrue(ok)
        assertEquals("ana@correo.cl", v.usuario?.email)
        assertEquals("ana@correo.cl", sesion.email)
        assertEquals("", v.alias)
        assertFalse(v.trabajando)
        coVerify { repo.registrar(match { it.email == "ana@correo.cl" && it.rol == "PERSONA" }) }
    }

    @Test fun correoDuplicado() {
        coEvery { repo.registrar(any()) } returns ResultadoAuth.CorreoDuplicado
        val v = vm()
        v.llenarRegistro()
        var ok = false
        v.registrar { ok = true }
        assertFalse(ok)
        assertEquals("Ese correo ya está registrado", v.error)
        assertNull(v.usuario)
    }

    @Test fun loginValidacionYCredenciales() {
        val v = vm()
        v.login { }
        assertNotNull(v.errEmail)
        assertNotNull(v.errClaveLogin)
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.CredencialesInvalidas
        v.email = "ana@correo.cl"; v.clave = "mala1"
        var ok = false
        v.login { ok = true }
        assertFalse(ok)
        assertEquals("Correo o contraseña incorrectos", v.error)
    }

    @Test fun loginExitoso() {
        coEvery { repo.login("ana@correo.cl", "abc123") } returns ResultadoAuth.Exito(dto)
        val v = vm()
        v.email = " ANA@correo.cl "; v.clave = "abc123"
        var ok = false
        v.login { ok = true }
        assertTrue(ok)
        assertEquals("Ana", v.usuario?.alias)
        assertTrue(v.pinDesbloqueado)
    }

    @Test fun otrosResultadosMuestranMensaje() {
        val v = vm()
        v.email = "ana@correo.cl"; v.clave = "abc123"
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.NoEncontrado
        v.login { }
        assertEquals("No encontramos esa cuenta", v.error)
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Falla("caído")
        v.login { }
        assertEquals("caído", v.error)
    }

    @Test fun demoIngresaConLaCuentaDelServidor() {
        coEvery { repo.login(AuthViewModel.DEMO_EMAIL, AuthViewModel.DEMO_CLAVE) } returns ResultadoAuth.Exito(dto.copy(email = AuthViewModel.DEMO_EMAIL))
        val v = vm()
        var ok = false
        v.demo { ok = true }
        assertTrue(ok)
        assertEquals(AuthViewModel.DEMO_EMAIL, v.usuario?.email)
    }

    @Test fun demoCreaLaCuentaSiNoExiste() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.CredencialesInvalidas
        coEvery { repo.registrar(any()) } returns ResultadoAuth.Exito(dto.copy(email = AuthViewModel.DEMO_EMAIL))
        val v = vm()
        var ok = false
        v.demo { ok = true }
        assertTrue(ok)
        coVerify { repo.registrar(match { it.email == AuthViewModel.DEMO_EMAIL }) }
    }

    @Test fun demoConServidorCaidoMuestraError() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Falla("sin conexión")
        val v = vm()
        var ok = false
        v.demo { ok = true }
        assertFalse(ok)
        assertEquals("sin conexión", v.error)
        assertFalse(v.trabajando)
    }

    @Test fun probarConexion() {
        coEvery { repo.ping() } returns "Servidor de usuarios OK"
        val v = vm()
        v.probarConexion()
        assertEquals("Servidor de usuarios OK", v.info)
    }

    @Test fun cerrarSesionLimpiaTodo() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Exito(dto)
        val sesion = FakeSesion()
        val v = vm(sesion)
        v.email = "ana@correo.cl"; v.clave = "abc123"
        v.login { }
        v.cerrarSesion()
        assertNull(v.usuario)
        assertNull(sesion.email)
    }

    @Test fun pinLocalNuncaViajaAlServidor() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Exito(dto)
        val sesion = FakeSesion()
        val v = vm(sesion)
        v.email = "ana@correo.cl"; v.clave = "abc123"
        v.login { }
        assertFalse(v.activarPin("12"))
        assertNotNull(v.errPin)
        assertTrue(v.activarPin("1234"))
        assertEquals(Seguridad.hash("1234"), sesion.pines["ana@correo.cl"])
        assertTrue(v.desbloquear("1234"))
        assertFalse(v.desbloquear("0000"))
        v.quitarPin()
        assertNull(v.usuario?.pinHash)
        assertNull(sesion.pines["ana@correo.cl"])
        coVerify(exactly = 0) { repo.actualizar(any(), any()) }
    }

    @Test fun guardarPerfil() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Exito(dto)
        coEvery { repo.actualizar(any(), any()) } returns ResultadoAuth.Exito(dto.copy(alias = "Ani"))
        val v = vm()
        v.email = "ana@correo.cl"; v.clave = "abc123"
        v.login { }
        assertFalse(v.guardarPerfil("", "123"))
        assertNotNull(v.errAliasPerfil)
        assertNotNull(v.errContactoPerfil)
        assertTrue(v.guardarPerfil(" Ani ", "+56 9 8765 4321"))
        assertEquals("Ani", v.usuario?.alias)
        assertNull(v.info)
        coVerify { repo.actualizar("ana@correo.cl", match<PerfilRequest> { it.alias == "Ani" }) }
    }

    @Test fun actualizarConServidorCaidoAvisa() {
        coEvery { repo.login(any(), any()) } returns ResultadoAuth.Exito(dto)
        coEvery { repo.actualizar(any(), any()) } returns ResultadoAuth.Falla("caído")
        val v = vm()
        v.email = "ana@correo.cl"; v.clave = "abc123"
        v.login { }
        v.actualizar(v.usuario!!.copy(recCheckinOn = false))
        assertTrue(v.info!!.contains("No se pudo guardar"))
        coEvery { repo.actualizar(any(), any()) } returns ResultadoAuth.NoEncontrado
        v.actualizar(v.usuario!!)
        assertEquals("No se pudo guardar en el servidor", v.info)
    }
}
