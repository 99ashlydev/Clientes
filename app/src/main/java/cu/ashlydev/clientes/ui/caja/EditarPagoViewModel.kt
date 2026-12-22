package cu.ashlydev.clientes.ui.caja

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.repository.PagoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditarPagoState(
    val pago: Pago? = null,
    val montoPagado: String = "",
    val propina: String = "",
    val metodoPago: String = "efectivo",
    val notas: String = "",
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EditarPagoViewModel @Inject constructor(
    private val pagoRepo: PagoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val pagoId: Long = savedStateHandle.get<String>("pagoId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(EditarPagoState())
    val state: StateFlow<EditarPagoState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val p = pagoRepo.getAll().first().firstOrNull { it.id == pagoId }
            if (p != null) {
                _state.value = EditarPagoState(
                    pago = p,
                    montoPagado = p.montoPagado.toString(),
                    propina = p.propina.toString(),
                    metodoPago = p.metodoPago,
                    notas = p.notas
                )
            }
        }
    }

    fun setMontoPagado(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) _state.value = _state.value.copy(montoPagado = v)
    }

    fun setPropina(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) _state.value = _state.value.copy(propina = v)
    }

    fun setMetodoPago(m: String) { _state.value = _state.value.copy(metodoPago = m) }
    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun guardar() {
        val s = _state.value
        val p = s.pago ?: return
        val pagado = s.montoPagado.toDoubleOrNull() ?: p.total
        val propina = s.propina.toDoubleOrNull() ?: 0.0
        val nuevaDeuda = (p.total - pagado).coerceAtLeast(0.0)
        val nuevoTotal = (p.subtotal + p.recargos - p.descuentos + propina).coerceAtLeast(0.0)
        viewModelScope.launch {
            pagoRepo.insert(
                p.copy(
                    montoPagado = pagado,
                    propina = propina,
                    total = nuevoTotal,
                    montoDeuda = nuevaDeuda,
                    metodoPago = s.metodoPago,
                    notas = s.notas.trim()
                )
            )
            _state.value = _state.value.copy(guardado = true)
        }
    }
}