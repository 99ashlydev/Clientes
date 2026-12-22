package cu.ashlydev.clientes.ui.deudas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.Deuda
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.DeudaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeudaItem(
    val deuda: Deuda,
    val nombreCliente: String,
    val telefono: String
)

data class DeudasUiState(
    val deudas: List<DeudaItem> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val totalDeuda: Double = 0.0,
    val mostrarFormulario: Boolean = false
)

@HiltViewModel
class DeudasViewModel @Inject constructor(
    private val deudaRepo: DeudaRepository,
    private val clienteRepo: ClienteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DeudasUiState())
    val state: StateFlow<DeudasUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            deudaRepo.getPendientes().collect { deudas ->
                val clientes = clienteRepo.getAll().first()
                val mapa = clientes.associateBy { it.id }
                val items = deudas.map { d ->
                    val c = mapa[d.clienteId]
                    DeudaItem(
                        deuda = d,
                        nombreCliente = c?.nombre ?: "Cliente #${d.clienteId}",
                        telefono = c?.telefono ?: ""
                    )
                }
                _state.value = _state.value.copy(
                    deudas = items,
                    clientes = clientes,
                    totalDeuda = deudas.sumOf { it.monto }
                )
            }
        }
    }

    fun abrirFormulario() { _state.value = _state.value.copy(mostrarFormulario = true) }
    fun cerrarFormulario() { _state.value = _state.value.copy(mostrarFormulario = false) }

    fun agregarDeuda(clienteId: Long, monto: Double, notas: String) {
        if (monto <= 0.0) return
        viewModelScope.launch {
            deudaRepo.insert(Deuda(clienteId = clienteId, monto = monto, notas = notas.trim()))
            _state.value = _state.value.copy(mostrarFormulario = false)
        }
    }

    fun marcarPagada(d: Deuda) {
        viewModelScope.launch { deudaRepo.marcarPagada(d.id) }
    }

    fun eliminar(d: Deuda) {
        viewModelScope.launch { deudaRepo.delete(d) }
    }
}