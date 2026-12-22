package cu.ashlydev.clientes.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.GastoRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InicioViewModel @Inject constructor(
    citaRepo: CitaRepository,
    clienteRepo: ClienteRepository,
    pagoRepo: PagoRepository,
    gastoRepo: GastoRepository,
    ajustes: AjustesStore
) : ViewModel() {

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    // Usamos Long.MAX_VALUE como "hasta" para no perder pagos nuevos
    // (Room re-evalúa el Flow cada vez que la tabla cambia)
    private val inicioHoy = Formatos.inicioDelDia(System.currentTimeMillis())
    private val finHoy = Formatos.finDelDia(System.currentTimeMillis())
    private val inicioMes = Formatos.inicioDeMes(System.currentTimeMillis())
    private val finSemanaRelleno = Formatos.sumarDias(System.currentTimeMillis(), 7)

    private val citasFlow = citaRepo.getEntre(inicioHoy, finHoy)
    private val clientesFlow = clienteRepo.getAll()
    private val pagosHoyFlow = pagoRepo.getEntre(inicioHoy, finHoy)
    private val pagosMesFlow = pagoRepo.getEntre(inicioMes, Long.MAX_VALUE)
    private val gastosMesFlow = gastoRepo.getEntre(inicioMes, Long.MAX_VALUE)
    private val deudasFlow = pagoRepo.getConDeuda()
    private val rellenosFlow = clienteRepo.getRellenosEntre(System.currentTimeMillis(), finSemanaRelleno)
    private val atrasadosFlow = clienteRepo.getRellenosAtrasados(System.currentTimeMillis())
    private val nombreFlow = ajustes.nombreNegocio

    private val base1 = combine(citasFlow, clientesFlow, pagosHoyFlow) { citas, clientes, pagosHoy ->
        Triple(citas, clientes, pagosHoy)
    }
    private val base2 = combine(pagosMesFlow, gastosMesFlow, deudasFlow) { pagosMes, gastosMes, deudas ->
        Triple(pagosMes, gastosMes, deudas)
    }
    private val base3 = combine(rellenosFlow, atrasadosFlow, nombreFlow) { rellenos, atrasados, nombre ->
        Triple(rellenos, atrasados, nombre)
    }

    val state: StateFlow<InicioUiState> = combine(base1, base2, base3) { (citas, clientes, pagosHoy), (pagosMes, gastosMes, deudas), (rellenos, atrasados, nombre) ->
        val mapa = clientes.associateBy { it.id }
        val ingresosHoy = pagosHoy.sumOf { it.total }
        val ingresosMes = pagosMes.sumOf { it.total }
        val gastosTotal = gastosMes.sumOf { it.monto }
        val deudaTotal = deudas.sumOf { it.montoDeuda }

        InicioUiState(
            citasHoy = citas.map { CitaHoy(it, mapa[it.clienteId]) },
            ingresosHoy = ingresosHoy,
            ingresosMes = ingresosMes,
            gastosMes = gastosTotal,
            gananciaMes = ingresosMes - gastosTotal,
            rellenosPendientes = rellenos.size,
            rellenosAtrasados = atrasados.size,
            deudasPendientes = deudaTotal,
            clientasActivas = clientes.count { it.activa },
            nombreNegocio = nombre,
            cargando = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InicioUiState())
}