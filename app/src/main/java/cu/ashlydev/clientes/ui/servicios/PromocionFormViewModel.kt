package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PromocionFormState(
    val id: Long? = null,
    val nombre: String = "",
    val porcentaje: String = "",
    val montoFijo: String = "",
    val activa: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PromocionFormViewModel @Inject constructor(
    private val repo: ServicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val promoId: Long = savedStateHandle.get<String>("promoId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(PromocionFormState())
    val state: StateFlow<PromocionFormState> = _state.asStateFlow()

    init {
        if (promoId > 0L) {
            viewModelScope.launch {
                repo.getAllPromociones().collect { lista ->
                    val p = lista.firstOrNull { it.id == promoId }
                    if (p != null) {
                        _state.value = PromocionFormState(
                            id = p.id,
                            nombre = p.nombre,
                            porcentaje = if (p.porcentajeDescuento > 0) p.porcentajeDescuento.toString() else "",
                            montoFijo = if (p.montoFijoDescuento > 0) p.montoFijoDescuento.toString() else "",
                            activa = p.activa
                        )
                    }
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }

    fun setPorcentaje(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(porcentaje = v)
        }
    }

    fun setMontoFijo(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(montoFijo = v)
        }
    }

    fun setActiva(v: Boolean) { _state.value = _state.value.copy(activa = v) }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val pct = s.porcentaje.toDoubleOrNull() ?: 0.0
        val fijo = s.montoFijo.toDoubleOrNull() ?: 0.0
        if (pct <= 0.0 && fijo <= 0.0) {
            _state.value = s.copy(error = "Indica un % de descuento o un monto fijo")
            return
        }
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val promo = Promocion(
                id = s.id ?: 0L,
                nombre = s.nombre.trim(),
                porcentajeDescuento = pct.coerceIn(0.0, 100.0),
                montoFijoDescuento = fijo,
                activa = s.activa
            )
            if (s.id != null && s.id > 0) repo.updatePromocion(promo) else repo.insertPromocion(promo)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}