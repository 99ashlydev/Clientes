package cu.ashlydev.clientes.ui.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.repository.ClienteRepository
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
import javax.inject.Inject

data class ClientesUiState(
    val clientes: List<Cliente> = emptyList(),
    val busqueda: String = "",
    val etiquetaFiltro: String? = null,
    val soloInactivas: Boolean = false,
    val cargando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ClientesViewModel @Inject constructor(
    private val repo: ClienteRepository
) : ViewModel() {

    private val busqueda = MutableStateFlow("")
    private val etiqueta = MutableStateFlow<String?>(null)
    private val soloInactivas = MutableStateFlow(false)

    private val todas: StateFlow<List<Cliente>> = repo.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val filtradas: StateFlow<List<Cliente>> = combine(busqueda, etiqueta, soloInactivas) { q, tag, inact ->
        Triple(q, tag, inact)
    }.flatMapLatest { (q, tag, inact) ->
        when {
            inact -> repo.getInactivas(Formatos.sumarDias(System.currentTimeMillis(), -60))
            tag != null && q.isNotBlank() -> repo.search(q).let { flow ->
                kotlinx.coroutines.flow.flow {
                    flow.collect { lista ->
                        emit(lista.filter { it.etiquetas.contains(tag, ignoreCase = true) })
                    }
                }
            }
            tag != null -> repo.filterByTag(tag)
            q.isNotBlank() -> repo.search(q)
            else -> repo.getAll()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<ClientesUiState> = combine(
        filtradas, busqueda, etiqueta, soloInactivas
    ) { lista, q, tag, inact ->
        ClientesUiState(
            clientes = lista,
            busqueda = q,
            etiquetaFiltro = tag,
            soloInactivas = inact,
            cargando = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClientesUiState())

    fun setBusqueda(q: String) { busqueda.value = q }
    fun setEtiqueta(tag: String?) { etiqueta.value = tag }
    fun toggleInactivas() { soloInactivas.value = !soloInactivas.value }

    fun eliminar(cliente: Cliente) {
        viewModelScope.launch { repo.delete(cliente) }
    }

    fun etiquetasDisponibles(): List<String> {
        val set = mutableSetOf<String>()
        todas.value.forEach { c ->
            c.etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { set.add(it) }
        }
        return set.toList().sorted()
    }
}