package cu.ashlydev.clientes.ui.inventario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Material
import cu.ashlydev.clientes.data.repository.MaterialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaterialFormState(
    val id: Long? = null,
    val nombre: String = "",
    val cantidadActual: String = "",
    val cantidadMinima: String = "",
    val unidad: String = "unidad",
    val precioUnitario: String = "",
    val notas: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MaterialFormViewModel @Inject constructor(
    private val repo: MaterialRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val materialId: Long = savedStateHandle.get<String>("materialId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(MaterialFormState())
    val state: StateFlow<MaterialFormState> = _state.asStateFlow()

    init {
        if (materialId > 0L) {
            viewModelScope.launch {
                repo.getById(materialId)?.let { m ->
                    _state.value = MaterialFormState(
                        id = m.id,
                        nombre = m.nombre,
                        cantidadActual = m.cantidadActual.toString(),
                        cantidadMinima = m.cantidadMinima.toString(),
                        unidad = m.unidad,
                        precioUnitario = m.precioUnitario.toString(),
                        notas = m.notas
                    )
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }

    fun setCantidadActual(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(cantidadActual = v)
        }
    }

    fun setCantidadMinima(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(cantidadMinima = v)
        }
    }

    fun setUnidad(v: String) { _state.value = _state.value.copy(unidad = v) }

    fun setPrecioUnitario(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(precioUnitario = v)
        }
    }

    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val actual = s.cantidadActual.toDoubleOrNull() ?: 0.0
        val minima = s.cantidadMinima.toDoubleOrNull() ?: 0.0
        val precio = s.precioUnitario.toDoubleOrNull() ?: 0.0
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val material = Material(
                id = s.id ?: 0L,
                nombre = s.nombre.trim(),
                cantidadActual = actual.coerceAtLeast(0.0),
                cantidadMinima = minima.coerceAtLeast(0.0),
                unidad = s.unidad.trim().ifBlank { "unidad" },
                precioUnitario = precio.coerceAtLeast(0.0),
                notas = s.notas.trim()
            )
            if (s.id != null && s.id > 0) repo.update(material) else repo.insert(material)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}