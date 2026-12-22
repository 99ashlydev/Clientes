package cu.ashlydev.clientes.ui.deudas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeudaItem(
    val pago: Pago,
    val nombreCliente: String,
    val telefono: String
)

data class DeudasUiState(
    val deudas: List<DeudaItem> = emptyList(),
    val totalDeuda: Double = 0.0
)

@HiltViewModel
class DeudasViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    private val clienteRepo: ClienteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DeudasUiState())
    val state: StateFlow<DeudasUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            pagoRepo.getConDeuda().collect { pagos ->
                val clientes = clienteRepo.getAll().first()
                val mapa = clientes.associateBy { it.id }
                val items = pagos.map { p ->
                    val c = mapa[p.clienteId]
                    DeudaItem(
                        pago = p,
                        nombreCliente = c?.nombre ?: "Cliente #${p.clienteId}",
                        telefono = c?.telefono ?: ""
                    )
                }
                _state.value = DeudasUiState(
                    deudas = items,
                    totalDeuda = pagos.sumOf { it.montoDeuda }
                )
            }
        }
    }

    fun marcarComoPagada(pago: Pago) {
        viewModelScope.launch {
            // Actualiza montoDeuda a 0 (se marca como pagada)
            val nuevo = pago.copy(montoDeuda = 0.0)
            pagoRepo.insert(nuevo)
        }
    }
}