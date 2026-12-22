package cu.ashlydev.clientes.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.notifications.ProgramadorRecordatorios
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class CitaConCliente(
    val cita: Cita,
    val cliente: Cliente?
)

data class AgendaUiState(
    val citasHoy: List<CitaConCliente> = emptyList(),
    val citasMes: List<Cita> = emptyList(),
    val espera: List<ListaEspera> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val diaSeleccionado: Long = Formatos.inicioDelDia(System.currentTimeMillis()),
    val mesActual: Long = Formatos.inicioDeMes(System.currentTimeMillis())
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AgendaViewModel @Inject constructor(
    private val citaRepo: CitaRepository,
    private val clienteRepo: ClienteRepository,
    private val programador: ProgramadorRecordatorios
) : ViewModel() {

    private val diaSeleccionado = MutableStateFlow(Formatos.inicioDelDia(System.currentTimeMillis()))
    private val mesActual = MutableStateFlow(Formatos.inicioDeMes(System.currentTimeMillis()))

    private val citasDelDia: StateFlow<List<Cita>> = diaSeleccionado
        .flatMapLatest { d -> citaRepo.getEntre(Formatos.inicioDelDia(d), Formatos.finDelDia(d)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val citasDelMes: StateFlow<List<Cita>> = mesActual
        .flatMapLatest { m -> citaRepo.getEntre(Formatos.inicioDeMes(m), Formatos.finDeMes(m)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val clientesFlow: StateFlow<List<Cliente>> = clienteRepo.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val esperaFlow: StateFlow<List<ListaEspera>> = citaRepo.getAllEspera()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val base = combine(citasDelDia, citasDelMes, clientesFlow) { citasDia, citasMes, clientes ->
        Triple(citasDia, citasMes, clientes)
    }

    val uiState: StateFlow<AgendaUiState> = combine(base, esperaFlow, diaSeleccionado, mesActual) { (citasDia, citasMes, clientes), espera, dia, mes ->
        val mapa = clientes.associateBy { it.id }
        AgendaUiState(
            citasHoy = citasDia.map { CitaConCliente(it, mapa[it.clienteId]) },
            citasMes = citasMes,
            espera = espera,
            clientes = clientes,
            diaSeleccionado = dia,
            mesActual = mes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AgendaUiState())

    fun seleccionarDia(ts: Long) { diaSeleccionado.value = Formatos.inicioDelDia(ts) }

    fun irMesAnterior() {
        val cal = Calendar.getInstance().apply { timeInMillis = mesActual.value; add(Calendar.MONTH, -1) }
        mesActual.value = Formatos.inicioDeMes(cal.timeInMillis)
    }

    fun irMesSiguiente() {
        val cal = Calendar.getInstance().apply { timeInMillis = mesActual.value; add(Calendar.MONTH, 1) }
        mesActual.value = Formatos.inicioDeMes(cal.timeInMillis)
    }

    fun irHoy() {
        val hoy = System.currentTimeMillis()
        diaSeleccionado.value = Formatos.inicioDelDia(hoy)
        mesActual.value = Formatos.inicioDeMes(hoy)
    }

    fun actualizarEstado(cita: Cita, estado: String) {
        viewModelScope.launch {
            citaRepo.actualizarEstado(cita.id, estado)
            if (estado == "cancelada" || estado == "completada") {
                programador.cancelarCita(cita.id)
            }
        }
    }

    fun eliminarCita(cita: Cita) {
        viewModelScope.launch {
            programador.cancelarCita(cita.id)
            citaRepo.delete(cita)
        }
    }

    fun pasarDeEsperaAFormulario(item: ListaEspera, onNavegar: (Long) -> Unit) {
        viewModelScope.launch {
            citaRepo.deleteEspera(item)
            onNavegar(item.clienteId)
        }
    }

    fun eliminarEspera(item: ListaEspera) {
        viewModelScope.launch { citaRepo.deleteEspera(item) }
    }
}