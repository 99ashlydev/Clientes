package cu.ashlydev.clientes.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.ListaEspera
import cu.ashlydev.clientes.data.repository.CitaRepository
import cu.ashlydev.clientes.data.repository.ClienteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EsperaFormState(
    val clienteId: Long? = null,
    val notas: String = "",
    val clientes: List<Cliente> = emptyList(),
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EsperaFormViewModel @Inject constructor(
    private val citaRepo: CitaRepository,
    private val clienteRepo: ClienteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EsperaFormState())
    val state: StateFlow<EsperaFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            clienteRepo.getAll().collect { lista ->
                _state.value = _state.value.copy(clientes = lista)
            }
        }
    }

    fun setCliente(id: Long) { _state.value = _state.value.copy(clienteId = id) }
    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun guardar() {
        val s = _state.value
        if (s.clienteId == null) {
            _state.value = s.copy(error = "Selecciona una clienta")
            return
        }
        viewModelScope.launch {
            citaRepo.insertEspera(
                ListaEspera(clienteId = s.clienteId!!, notas = s.notas.trim())
            )
            _state.value = _state.value.copy(guardado = true)
        }
    }
}