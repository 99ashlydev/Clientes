package cu.ashlydev.clientes.ui.caja

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CierreUiState(
    val periodo: String = "hoy",
    val pagos: List<Pago> = emptyList(),
    val totalIngresos: Double = 0.0,
    val totalPropinas: Double = 0.0,
    val totalDeudas: Double = 0.0,
    val totalGastos: Double = 0.0,
    val cantidadPagos: Int = 0,
    val ticketPromedio: Double = 0.0
)

@HiltViewModel
class CierreViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    private val gastoRepo: GastoRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _state = MutableStateFlow(CierreUiState())
    val state: StateFlow<CierreUiState> = _state.asStateFlow()

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    init { cargar("hoy") }

    fun cargar(periodo: String) {
        _state.value = _state.value.copy(periodo = periodo)
        val ahora = System.currentTimeMillis()
        val (desde, hasta) = when (periodo) {
            "semana" -> Formatos.inicioDeSemana(ahora) to ahora
            "mes" -> Formatos.inicioDeMes(ahora) to ahora
            else -> Formatos.inicioDelDia(ahora) to Formatos.finDelDia(ahora)
        }
        viewModelScope.launch {
            val pagos = pagoRepo.getEntreLista(desde, hasta)
            val gastos = gastoRepo.totalEntre(desde, hasta)
            val ingresos = pagos.sumOf { it.total }
            val propinas = pagos.sumOf { it.propina }
            val deudas = pagos.sumOf { it.montoDeuda }
            val count = pagos.size
            _state.value = _state.value.copy(
                pagos = pagos,
                totalIngresos = ingresos,
                totalPropinas = propinas,
                totalDeudas = deudas,
                totalGastos = gastos,
                cantidadPagos = count,
                ticketPromedio = if (count > 0) ingresos / count else 0.0
            )
        }
    }
}