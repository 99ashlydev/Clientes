package cu.ashlydev.clientes.ui.finanzas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Gasto
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServicioRentable(
    val nombre: String,
    val cantidad: Int,
    val ingresos: Double
)

data class ClientaTop(
    val clienteId: Long,
    val nombre: String,
    val gastado: Double,
    val cantidadPagos: Int
)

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

@HiltViewModel
class FinanzasViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    private val gastoRepo: GastoRepository,
    private val clienteRepo: ClienteRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _state = MutableStateFlow(FinanzasUiState())
    val state: StateFlow<FinanzasUiState> = _state.asStateFlow()

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    init { cargar("mes") }

    fun cargar(periodo: String) {
        val ahora = System.currentTimeMillis()
        val (desde, hasta) = when (periodo) {
            "hoy" -> Formatos.inicioDelDia(ahora) to Formatos.finDelDia(ahora)
            "semana" -> Formatos.inicioDeSemana(ahora) to ahora
            "mes" -> Formatos.inicioDeMes(ahora) to ahora
            "ano" -> Formatos.inicioDeMes(Formatos.sumarDias(ahora, -365)) to ahora
            else -> Formatos.inicioDeMes(ahora) to ahora
        }

        _state.value = _state.value.copy(periodo = periodo, cargando = true)

        viewModelScope.launch {
            val pagos = pagoRepo.getEntreLista(desde, hasta)
            val totalGastos = gastoRepo.totalEntre(desde, hasta)
            val gastosLista = gastoRepo.getEntre(desde, hasta)
                .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

            val ingresos = pagos.sumOf { it.total }
            val cantidad = pagos.size

            // Servicios más rentables
            val detalles = mutableListOf<PagoDetalle>()
            pagos.forEach { p -> detalles.addAll(pagoRepo.getDetalle(p.id)) }
            val agrupado = detalles.groupBy { it.nombre }
            val rentables = agrupado.map { (nombre, lista) ->
                ServicioRentable(
                    nombre = nombre,
                    cantidad = lista.sumOf { it.cantidad },
                    ingresos = lista.sumOf { it.precio * it.cantidad }
                )
            }.sortedByDescending { it.ingresos }.take(10)

            // Clientas que más gastan
            val clientes = clienteRepo.getAll().let {
                var lista = emptyList<cu.ashlydev.clientes.data.local.entity.Cliente>()
                it.collect { l -> lista = l }
                lista
            }
            val porCliente = pagos.groupBy { it.clienteId }
            val top = porCliente.map { (cid, lista) ->
                ClientaTop(
                    clienteId = cid,
                    nombre = clientes.firstOrNull { it.id == cid }?.nombre ?: "Cliente #$cid",
                    gastado = lista.sumOf { it.total },
                    cantidadPagos = lista.size
                )
            }.sortedByDescending { it.gastado }.take(10)

            // Gastos (lista del periodo)
            val gastos = mutableListOf<Gasto>()
            gastoRepo.getEntre(desde, hasta).collect { gastos.clear(); gastos.addAll(it) }

            _state.value = FinanzasUiState(
                periodo = periodo,
                ingresos = ingresos,
                gastos = totalGastos,
                gananciaNeta = ingresos - totalGastos,
                cantidadPagos = cantidad,
                ticketPromedio = if (cantidad > 0) ingresos / cantidad else 0.0,
                serviciosRentables = rentables,
                clientasTop = top,
                listaGastos = gastos,
                cargando = false
            )
        }
    }

    fun eliminarGasto(g: Gasto) {
        viewModelScope.launch {
            gastoRepo.delete(g)
            cargar(_state.value.periodo)
        }
    }
}