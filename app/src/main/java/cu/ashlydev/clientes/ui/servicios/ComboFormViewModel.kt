package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ComboFormState(
    val id: Long? = null,
    val nombre: String = "",
    val precio: String = "",
    val duracionMin: String = "90",
    val serviciosIds: String = "",
    val activo: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ComboFormViewModel @Inject constructor(
    private val repo: ServicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val comboId: Long = savedStateHandle.get<String>("comboId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(ComboFormState())
    val state: StateFlow<ComboFormState> = _state.asStateFlow()

    init {
        if (comboId > 0L) {
            viewModelScope.launch {
                repo.getComboById(comboId)?.let { c ->
                    _state.value = ComboFormState(
                        id = c.id,
                        nombre = c.nombre,
                        precio = c.precio.toString(),
                        duracionMin = c.duracionMin.toString(),
                        serviciosIds = c.serviciosIds,
                        activo = c.activo
                    )
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }
    fun setPrecio(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) _state.value = _state.value.copy(precio = v)
    }
    fun setDuracion(v: String) { if (v.all { it.isDigit() }) _state.value = _state.value.copy(duracionMin = v) }
    fun setServiciosIds(v: String) { _state.value = _state.value.copy(serviciosIds = v) }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val precio = s.precio.toDoubleOrNull() ?: 0.0
        val dur = s.duracionMin.toIntOrNull() ?: 90
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val existente = if (s.id != null && s.id > 0) repo.getComboById(s.id) else null
            val combo = (existente ?: Combo(nombre = s.nombre, precio = precio)).copy(
                nombre = s.nombre.trim(),
                precio = precio,
                duracionMin = dur,
                serviciosIds = s.serviciosIds.trim(),
                activo = s.activo
            )
            if (existente == null) repo.insertCombo(combo) else repo.updateCombo(combo)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}