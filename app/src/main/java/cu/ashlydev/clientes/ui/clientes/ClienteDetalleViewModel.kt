package cu.ashlydev.clientes.ui.clientes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.DeudaRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClienteDetalleState(
    val cliente: Cliente? = null,
    val pagos: List<Pago> = emptyList(),
    val totalGastado: Double = 0.0,
    val cantidadServicios: Int = 0,
    val deudaTotal: Double = 0.0
)

@HiltViewModel
class ClienteDetalleViewModel @Inject constructor(
    private val clienteRepo: ClienteRepository,
    private val pagoRepo: PagoRepository,
    private val citaRepo: CitaRepository,
    private val deudaRepo: DeudaRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clienteId: Long = savedStateHandle.get<String>("clienteId")?.toLongOrNull() ?: 0L

    val state: StateFlow<ClienteDetalleState> = combine(
        clienteRepo.observeById(clienteId),
        pagoRepo.getPorCliente(clienteId),
        deudaRepo.totalPendientePorCliente(clienteId)
    ) { cliente, pagos, deudaTotal ->
        ClienteDetalleState(
            cliente = cliente,
            pagos = pagos,
            totalGastado = pagos.sumOf { it.total },
            cantidadServicios = pagos.size,
            deudaTotal = deudaTotal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClienteDetalleState())

    fun eliminarCliente(onDone: () -> Unit) {
        viewModelScope.launch {
            state.value.cliente?.let { clienteRepo.delete(it) }
            onDone()
        }
    }

    fun agregarAEspera(notas: String) {
        viewModelScope.launch {
            citaRepo.insertEspera(ListaEspera(clienteId = clienteId, notas = notas.trim()))
        }
    }

    fun actualizarFechaRelleno(nuevaFecha: Long) {
        viewModelScope.launch {
            state.value.cliente?.let { c ->
                clienteRepo.update(c.copy(fechaProximoRelleno = nuevaFecha))
            }
        }
    }
}