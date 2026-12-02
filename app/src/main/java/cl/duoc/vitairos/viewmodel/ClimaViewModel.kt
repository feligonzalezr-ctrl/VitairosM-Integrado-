package cl.duoc.vitairos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vitairos.data.Clima
import cl.duoc.vitairos.data.ClimaRepository
import kotlinx.coroutines.launch

/** Consume la API EXTERNA (Open-Meteo). Si falla, la app sigue funcionando con sus datos propios. */
class ClimaViewModel(private val repo: ClimaRepository) : ViewModel() {

    var clima by mutableStateOf<Clima?>(null)
    var cargando by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun cargar() {
        viewModelScope.launch {
            cargando = true
            try {
                clima = repo.actual()
                error = null
            } catch (e: Exception) {
                error = "Clima no disponible"
            }
            cargando = false
        }
    }
}
