package cu.ashlydev.clientes.ui.finanzas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Gasto
import cu.ashlydev.clientes.data.repository.GastoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GastoFormState(
    val concepto: String = "",
    val monto: String = "",
    val notas: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GastoFormViewModel @Inject constructor(
    private val repo: GastoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GastoFormState())
    val state: StateFlow<GastoFormState> = _state.asStateFlow()

    fun setConcepto(v: String) { _state.value = _state.value.copy(concepto = v) }

    fun setMonto(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(monto = v)
        }
    }

    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun guardar() {
        val s = _state.value
        if (s.concepto.isBlank()) {
            _state.value = s.copy(error = "El concepto es obligatorio")
            return
        }
        val monto = s.monto.toDoubleOrNull() ?: 0.0
        if (monto <= 0.0) {
            _state.value = s.copy(error = "El monto debe ser mayor a 0")
            return
        }
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            repo.insert(Gasto(concepto = s.concepto.trim(), monto = monto, notas = s.notas.trim()))
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}