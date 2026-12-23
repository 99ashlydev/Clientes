package cu.ashlydev.clientes.ui.finanzas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Gasto
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServicioRentable(val nombre: String, val cantidad: Int, val ingresos: Double)
data class ClientaTop(val clienteId: Long, val nombre: String, val gastado: Double, val cantidadPagos: Int)

data class FinanzasUiState(
    val periodo: String = "mes",
    val ingresos: Double = 0.0,
    val gastos: Double = 0.0,
    val gananciaNeta: Double = 0.0,
    val cantidadPagos: Int = 0,
    val ticketPromedio: Double = 0.0,
    val serviciosRentables: List<ServicioRentable> = emptyList(),
    val clientasTop: List<ClientaTop> = emptyList(),
    val listaGastos: List<Gasto> = emptyList(),
    val cargando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FinanzasViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    private val gastoRepo: GastoRepository,
    private val clienteRepo: ClienteRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _periodo = MutableStateFlow("mes")
    private val _state = MutableStateFlow(FinanzasUiState())
    val state: StateFlow<FinanzasUiState> = _state.asStateFlow()

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    private val pagosFlow = _periodo.flatMapLatest { p ->
        val (desde, hasta) = rango(p)
        pagoRepo.getEntre(desde, hasta)
    }

    private val gastosFlow = _periodo.flatMapLatest { p ->
        val (desde, hasta) = rango(p)
        gastoRepo.getEntre(desde, hasta)
    }

    init {
        viewModelScope.launch {
            combine(pagosFlow, gastosFlow, _periodo) { pagos, gastos, p ->
                val ingresos = pagos.sumOf { it.total }
                val cantidad = pagos.size
                val totalGastos = gastos.sumOf { it.monto }

                val detalles = mutableListOf<PagoDetalle>()
                pagos.forEach { pg -> detalles.addAll(pagoRepo.getDetalle(pg.id)) }
                val rentables = detalles.groupBy { it.nombre }.map { (nombre, lista) ->
                    ServicioRentable(
                        nombre = nombre,
                        cantidad = lista.sumOf { it.cantidad },
                        ingresos = lista.sumOf { it.precio * it.cantidad }
                    )
                }.sortedByDescending { it.ingresos }.take(10)

                val clientes = clienteRepo.getAll().first()
                val top = pagos.groupBy { it.clienteId }.map { (cid, lista) ->
                    ClientaTop(
                        clienteId = cid,
                        nombre = clientes.firstOrNull { it.id == cid }?.nombre ?: "Cliente #$cid",
                        gastado = lista.sumOf { it.total },
                        cantidadPagos = lista.size
                    )
                }.sortedByDescending { it.gastado }.take(10)

                Triple(
                    FinanzasUiState(
                        periodo = p,
                        ingresos = ingresos,
                        gastos = totalGastos,
                        gananciaNeta = ingresos - totalGastos,
                        cantidadPagos = cantidad,
                        ticketPromedio = if (cantidad > 0) ingresos / cantidad else 0.0,
                        serviciosRentables = rentables,
                        clientasTop = top,
                        listaGastos = gastos,
                        cargando = false
                    ),
                    p,
                    totalGastos
                )
            }.collect { (estado, _, _) ->
                _state.value = estado
            }
        }
    }

    private fun rango(p: String): Pair<Long, Long> {
        val ahora = System.currentTimeMillis()
        return when (p) {
            "hoy" -> Formatos.inicioDelDia(ahora) to Formatos.finDelDia(ahora)
            "semana" -> Formatos.inicioDeSemana(ahora) to Long.MAX_VALUE
            "mes" -> Formatos.inicioDeMes(ahora) to Long.MAX_VALUE
            "ano" -> Formatos.inicioDeMes(Formatos.sumarDias(ahora, -365)) to Long.MAX_VALUE
            else -> Formatos.inicioDeMes(ahora) to Long.MAX_VALUE
        }
    }

    fun cargar(periodo: String) {
        _periodo.value = periodo
    }

    fun eliminarGasto(g: Gasto) {
        viewModelScope.launch { gastoRepo.delete(g) }
    }
}