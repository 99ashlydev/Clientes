package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.local.entity.Variante
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiciosUiState(
    val servicios: List<Servicio> = emptyList(),
    val combos: List<Combo> = emptyList(),
    val promociones: List<Promocion> = emptyList(),
    val recargos: List<Recargo> = emptyList()
)

@HiltViewModel
class ServiciosViewModel @Inject constructor(
    private val repo: ServicioRepository
) : ViewModel() {

    val uiState: StateFlow<ServiciosUiState> = combine(
        repo.getAllServicios(),
        repo.getAllCombos(),
        repo.getAllPromociones(),
        repo.getAllRecargos()
    ) { servicios, combos, promos, recargos ->
        ServiciosUiState(servicios, combos, promos, recargos)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ServiciosUiState())

    fun setServicioActivo(servicio: Servicio, activo: Boolean) {
        viewModelScope.launch { repo.setServicioActivo(servicio.id, activo) }
    }

    fun eliminarServicio(s: Servicio) { viewModelScope.launch { repo.deleteServicio(s) } }
    fun eliminarCombo(c: Combo) { viewModelScope.launch { repo.deleteCombo(c) } }
    fun eliminarPromocion(p: Promocion) { viewModelScope.launch { repo.deletePromocion(p) } }
    fun eliminarRecargo(r: Recargo) { viewModelScope.launch { repo.deleteRecargo(r) } }

    fun togglePromocionActiva(p: Promocion) {
        viewModelScope.launch { repo.updatePromocion(p.copy(activa = !p.activa)) }
    }

    fun toggleRecargoActivo(r: Recargo) {
        viewModelScope.launch { repo.updateRecargo(r.copy(activo = !r.activo)) }
    }

    fun toggleComboActivo(c: Combo) {
        viewModelScope.launch { repo.updateCombo(c.copy(activo = !c.activo)) }
    }
}