package cl.duoc.vitairos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.vitairos.data.CheckInRepository
import cl.duoc.vitairos.data.CitaRepository
import cl.duoc.vitairos.data.ClimaRepository
import cl.duoc.vitairos.data.SesionLocal
import cl.duoc.vitairos.data.UsuarioRepository
import cl.duoc.vitairos.data.remote.RetrofitService

/** Arma cada ViewModel con su repositorio (inyección de dependencias manual). */
class FabricaVM(private val sesion: SesionLocal) : ViewModelProvider.Factory {

    private val usuarios = UsuarioRepository(RetrofitService.usuariosApi)
    private val checkins = CheckInRepository(RetrofitService.checkInsApi)
    private val citas = CitaRepository(RetrofitService.citasApi)
    private val clima = ClimaRepository(RetrofitService.climaApi)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(usuarios, sesion) as T
        modelClass.isAssignableFrom(CheckInViewModel::class.java) -> CheckInViewModel(checkins) as T
        modelClass.isAssignableFrom(CitasViewModel::class.java) -> CitasViewModel(citas) as T
        modelClass.isAssignableFrom(ClimaViewModel::class.java) -> ClimaViewModel(clima) as T
        modelClass.isAssignableFrom(ChatViewModel::class.java) -> ChatViewModel() as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
