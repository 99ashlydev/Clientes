package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Variante
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VariantesState(
    val variantes: List<Variante> = emptyList()
)

@HiltViewModel
class VariantesViewModel @Inject constructor(
    private val repo: ServicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val servicioId: Long = savedStateHandle.get<String>("servicioId")?.toLongOrNull() ?: 0L

    val state: StateFlow<VariantesState> = repo.getVariantesDeServicio(servicioId)
        .let { flow ->
            flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
                .let { listaFlow ->
                    kotlinx.coroutines.flow.flow { listaFlow.collect { emit(VariantesState(it)) } }
                        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VariantesState())
                }
        }

    fun agregar(nombre: String, precioExtra: Double) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repo.insertVariante(Variante(servicioId = servicioId, nombre = nombre.trim(), precioExtra = precioExtra))
        }
    }

    fun eliminar(v: Variante) {
        viewModelScope.launch { repo.deleteVariante(v) }
    }
}