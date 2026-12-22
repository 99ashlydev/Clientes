package cu.ashlydev.clientes.ui.agenda

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.ServicioRepository
import cu.ashlydev.clientes.notifications.ProgramadorRecordatorios
import cu.ashlydev.clientes.util.Formatos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class CitaFormState(
    val id: Long? = null,
    val clienteId: Long? = null,
    val servicioId: Long? = null,
    val fechaInicio: Long = Formatos.inicioDelDia(System.currentTimeMillis()) + 10 * 60 * 60 * 1000L,
    val duracionMin: Int = 60,
    val notas: String = "",
    val estado: String = "pendiente",
    val clientes: List<Cliente> = emptyList(),
    val servicios: List<Servicio> = emptyList(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CitaFormViewModel @Inject constructor(
    private val citaRepo: CitaRepository,
    private val clienteRepo: ClienteRepository,
    private val servicioRepo: ServicioRepository,
    private val programador: ProgramadorRecordatorios,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val citaId: Long = savedStateHandle.get<String>("citaId")?.toLongOrNull() ?: 0L
    private val clientePre: Long? = savedStateHandle.get<String>("clienteId")?.toLongOrNull()?.takeIf { it > 0 }
    private val fechaPre: Long? = savedStateHandle.get<String>("fecha")?.toLongOrNull()

    private val _state = MutableStateFlow(CitaFormState())
    val state: StateFlow<CitaFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            clienteRepo.getAll().collect { lista ->
                _state.value = _state.value.copy(clientes = lista)
            }
        }
        viewModelScope.launch {
            servicioRepo.getServiciosActivos().collect { lista ->
                _state.value = _state.value.copy(servicios = lista)
            }
        }
        if (citaId > 0L) {
            viewModelScope.launch {
                citaRepo.getById(citaId)?.let { c ->
                    _state.value = _state.value.copy(
                        id = c.id,
                        clienteId = c.clienteId,
                        servicioId = c.servicioId,
                        fechaInicio = c.fechaHoraInicio,
                        duracionMin = c.duracionMin,
                        notas = c.notas,
                        estado = c.estado
                    )
                }
            }
        } else {
            if (clientePre != null) _state.value = _state.value.copy(clienteId = clientePre)
            if (fechaPre != null) _state.value = _state.value.copy(fechaInicio = fechaPre)
        }
    }

    fun setCliente(id: Long) { _state.value = _state.value.copy(clienteId = id) }

    fun setServicio(id: Long) {
        val s = _state.value.servicios.firstOrNull { it.id == id }
        _state.value = _state.value.copy(
            servicioId = id,
            duracionMin = s?.duracionMin ?: _state.value.duracionMin
        )
    }

    fun setFecha(ts: Long) { _state.value = _state.value.copy(fechaInicio = ts) }

    fun setHora(h: Int, m: Int) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = _state.value.fechaInicio
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        _state.value = _state.value.copy(fechaInicio = cal.timeInMillis)
    }

    fun setDuracion(min: Int) { _state.value = _state.value.copy(duracionMin = min.coerceIn(15, 480)) }
    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }
    fun setEstado(v: String) { _state.value = _state.value.copy(estado = v) }

    fun guardar() {
        val s = _state.value
        if (s.clienteId == null) {
            _state.value = s.copy(error = "Selecciona una clienta")
            return
        }
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val inicio = s.fechaInicio
            val fin = inicio + s.duracionMin * 60_000L
            val existentes = citaRepo.getEntreLista(inicio - 8 * 3600_000L, fin + 8 * 3600_000L)
                .filter { it.id != s.id && it.estado != "cancelada" }
            val solapa = existentes.any { c ->
                val cInicio = c.fechaHoraInicio
                val cFin = cInicio + c.duracionMin * 60_000L
                inicio < cFin && fin > cInicio
            }
            if (solapa) {
                _state.value = _state.value.copy(guardando = false, error = "Se solapa con otra cita. Cambia la hora o duración.")
                return@launch
            }
            val cita = Cita(
                id = s.id ?: 0L,
                clienteId = s.clienteId!!,
                fechaHoraInicio = s.fechaInicio,
                duracionMin = s.duracionMin,
                servicioId = s.servicioId,
                notas = s.notas.trim(),
                estado = s.estado
            )
            val idFinal = if (s.id != null && s.id > 0) {
                citaRepo.update(cita)
                s.id!!
            } else {
                citaRepo.insert(cita)
            }
            programador.programarCita(cita.copy(id = idFinal))
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}