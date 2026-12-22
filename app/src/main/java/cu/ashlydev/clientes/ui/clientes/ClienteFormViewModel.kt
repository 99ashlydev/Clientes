package cu.ashlydev.clientes.ui.clientes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.repository.ClienteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ClienteFormState(
    val id: Long? = null,
    val nombre: String = "",
    val telefono: String = "",
    val notas: String = "",
    val etiquetas: String = "",
    val diasRelleno: String = "21",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ClienteFormViewModel @Inject constructor(
    private val repo: ClienteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clienteId: Long = savedStateHandle.get<String>("clienteId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(ClienteFormState())
    val state: StateFlow<ClienteFormState> = _state.asStateFlow()

    init {
        if (clienteId > 0L) {
            viewModelScope.launch {
                repo.getById(clienteId)?.let { c ->
                    _state.value = ClienteFormState(
                        id = c.id,
                        nombre = c.nombre,
                        telefono = c.telefono,
                        notas = c.notas,
                        etiquetas = c.etiquetas,
                        diasRelleno = c.diasRelleno.toString()
                    )
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }
    fun setTelefono(v: String) { _state.value = _state.value.copy(telefono = v) }
    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }
    fun setEtiquetas(v: String) { _state.value = _state.value.copy(etiquetas = v) }
    fun setDiasRelleno(v: String) {
        if (v.isEmpty() || v.all { it.isDigit() }) {
            _state.value = _state.value.copy(diasRelleno = v)
        }
    }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val dias = s.diasRelleno.toIntOrNull()?.coerceIn(1, 90) ?: 21
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val existente = if (s.id != null && s.id > 0) repo.getById(s.id) else null
            val cliente = (existente ?: Cliente(nombre = s.nombre)).copy(
                nombre = s.nombre.trim(),
                telefono = s.telefono.trim(),
                notas = s.notas.trim(),
                etiquetas = s.etiquetas.trim(),
                diasRelleno = dias
            )
            if (existente == null) repo.insert(cliente) else repo.update(cliente)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}