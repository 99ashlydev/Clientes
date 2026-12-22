package cu.ashlydev.clientes.ui.inventario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Material
import cu.ashlydev.clientes.data.repository.MaterialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventarioUiState(
    val materiales: List<Material> = emptyList(),
    val stockBajo: List<Material> = emptyList(),
    val valorTotal: Double = 0.0
)

@HiltViewModel
class InventarioViewModel @Inject constructor(
    private val repo: MaterialRepository
) : ViewModel() {

    private val _state = MutableStateFlow(InventarioUiState())
    val state: StateFlow<InventarioUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAll().collect { lista ->
                val bajo = lista.filter { it.cantidadActual <= it.cantidadMinima }
                val valor = lista.sumOf { it.cantidadActual * it.precioUnitario }
                _state.value = InventarioUiState(
                    materiales = lista,
                    stockBajo = bajo,
                    valorTotal = valor
                )
            }
        }
    }

    fun ajustarCantidad(m: Material, delta: Double) {
        viewModelScope.launch {
            val nueva = (m.cantidadActual + delta).coerceAtLeast(0.0)
            repo.setCantidad(m.id, nueva)
        }
    }

    fun eliminar(m: Material) {
        viewModelScope.launch { repo.delete(m) }
    }

    fun setCantidadExacta(m: Material, cantidad: Double) {
        viewModelScope.launch { repo.setCantidad(m.id, cantidad.coerceAtLeast(0.0)) }
    }
}