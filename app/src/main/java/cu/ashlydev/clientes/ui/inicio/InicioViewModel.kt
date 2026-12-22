package cu.ashlydev.clientes.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CitaHoy(
    val cita: Cita,
    val cliente: Cliente?
)

data class InicioUiState(
    val citasHoy: List<CitaHoy> = emptyList(),
    val ingresosHoy: Double = 0.0,
    val ingresosMes: Double = 0.0,
    val gastosMes: Double = 0.0,
    val gananciaMes: Double = 0.0,
    val rellenosPendientes: Int = 0,
    val rellenosAtrasados: Int = 0,
    val deudasPendientes: Double = 0.0,
    val clientasActivas: Int = 0,
    val nombreNegocio: String = "Clientes",
    val cargando: Boolean = true
)

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val citaRepo: CitaRepository,
    private val clienteRepo: ClienteRepository,
    private val pagoRepo: PagoRepository,
    private val gastoRepo: GastoRepository,
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _state = MutableStateFlow(InicioUiState())
    val state: StateFlow<InicioUiState> = _state.asStateFlow()

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val inicioHoy = Formatos.inicioDelDia(ahora)
            val finHoy = Formatos.finDelDia(ahora)
            val inicioMes = Formatos.inicioDeMes(ahora)

            val citas = citaRepo.getEntreLista(inicioHoy, finHoy)
            val clientes = clienteRepo.getAll().first()
            val mapa = clientes.associateBy { it.id }

            val ingresosHoy = pagoRepo.totalEntre(inicioHoy, finHoy)
            val ingresosMes = pagoRepo.totalEntre(inicioMes, ahora)
            val gastosMes = gastoRepo.totalEntre(inicioMes, ahora)

            val rellenosSemana = clienteRepo.getRellenosEntre(ahora, Formatos.sumarDias(ahora, 7)).first()
            val rellenosAtrasados = clienteRepo.getRellenosAtrasados(ahora).first()

            val deudas = pagoRepo.getConDeuda().first().sumOf { it.montoDeuda }
            val activas = clientes.count { it.activa }

            val nombre = ajustes.nombreNegocio.first()

            _state.value = InicioUiState(
                citasHoy = citas.map { CitaHoy(it, mapa[it.clienteId]) },
                ingresosHoy = ingresosHoy,
                ingresosMes = ingresosMes,
                gastosMes = gastosMes,
                gananciaMes = ingresosMes - gastosMes,
                rellenosPendientes = rellenosSemana.size,
                rellenosAtrasados = rellenosAtrasados.size,
                deudasPendientes = deudas,
                clientasActivas = activas,
                nombreNegocio = nombre,
                cargando = false
            )
        }
    }
}