package cu.ashlydev.clientes.ui.caja

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CierreViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    private val gastoRepo: GastoRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val periodo = MutableStateFlow("hoy")

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    private val pagosFlow: StateFlow<List<Pago>> = periodo
        .flatMapLatest { p ->
            val ahora = System.currentTimeMillis()
            val (desde, hasta) = when (p) {
                "semana" -> Formatos.inicioDeSemana(ahora) to Long.MAX_VALUE
                "mes" -> Formatos.inicioDeMes(ahora) to Long.MAX_VALUE
                else -> Formatos.inicioDelDia(ahora) to Formatos.finDelDia(ahora)
            }
            pagoRepo.getEntre(desde, hasta)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val gastosFlow = periodo.flatMapLatest { p ->
        val ahora = System.currentTimeMillis()
        val (desde, hasta) = when (p) {
            "semana" -> Formatos.inicioDeSemana(ahora) to Long.MAX_VALUE
            "mes" -> Formatos.inicioDeMes(ahora) to Long.MAX_VALUE
            else -> Formatos.inicioDelDia(ahora) to Formatos.finDelDia(ahora)
        }
        gastoRepo.getEntre(desde, hasta)
    }

    val state: StateFlow<CierreUiState> = combine(pagosFlow, gastosFlow, periodo) { pagos, gastos, p ->
        val ingresos = pagos.sumOf { it.total }
        val propinas = pagos.sumOf { it.propina }
        val deudas = pagos.sumOf { it.montoDeuda }
        val totalGastos = gastos.sumOf { it.monto }
        val count = pagos.size
        CierreUiState(
            periodo = p,
            pagos = pagos,
            totalIngresos = ingresos,
            totalPropinas = propinas,
            totalDeudas = deudas,
            totalGastos = totalGastos,
            cantidadPagos = count,
            ticketPromedio = if (count > 0) ingresos / count else 0.0
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CierreUiState())

    fun cargar(p: String) { periodo.value = p }
}