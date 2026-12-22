package cu.ashlydev.clientes.ui.rellenos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RellenosUiState(
    val atrasados: List<Cliente> = emptyList(),
    val estaSemana: List<Cliente> = emptyList(),
    val proximos: List<Cliente> = emptyList(),
    val mensajePlantilla: String = "",
    val nombreNegocio: String = "Clientes"
)

@HiltViewModel
class RellenosViewModel @Inject constructor(
    private val clienteRepo: ClienteRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _plantilla = MutableStateFlow("")
    private val _nombreNegocio = MutableStateFlow("Clientes")

    val uiState: StateFlow<RellenosUiState> = combine(
        clienteRepo.getAll(),
        _plantilla,
        _nombreNegocio
    ) { todos, plantilla, negocio ->
        val ahora = System.currentTimeMillis()
        val conRelleno = todos.filter { it.fechaProximoRelleno != null }
        val atrasados = conRelleno.filter { it.fechaProximoRelleno!! < ahora }
            .sortedBy { it.fechaProximoRelleno }
        val semana = conRelleno.filter {
            val f = it.fechaProximoRelleno!!
            f >= ahora && f <= Formatos.sumarDias(ahora, 7)
        }.sortedBy { it.fechaProximoRelleno }
        val proximos = conRelleno.filter {
            it.fechaProximoRelleno!! > Formatos.sumarDias(ahora, 7)
        }.sortedBy { it.fechaProximoRelleno }

        RellenosUiState(
            atrasados = atrasados,
            estaSemana = semana,
            proximos = proximos,
            mensajePlantilla = plantilla,
            nombreNegocio = negocio
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RellenosUiState())

    init {
        viewModelScope.launch {
            _plantilla.value = ajustes.plantillaWhatsApp.first()
            _nombreNegocio.value = ajustes.nombreNegocio.first()
        }
    }

    fun generarMensajeRelleno(cliente: Cliente): String {
        val plantilla = _plantilla.value.ifBlank {
            "Hola {nombre} , ya es hora de tu relleno. Tu última cita fue el {fecha}. ¿Te agendo? — {negocio}"
        }
        return plantilla
            .replace("{nombre}", cliente.nombre)
            .replace("{fecha}", Formatos.fecha(cliente.fechaUltimoServicio))
            .replace("{negocio}", _nombreNegocio.value)
    }
}