package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecargoFormState(
    val id: Long? = null,
    val nombre: String = "",
    val monto: String = "",
    val activo: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class RecargoFormViewModel @Inject constructor(
    private val repo: ServicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recargoId: Long = savedStateHandle.get<String>("recargoId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(RecargoFormState())
    val state: StateFlow<RecargoFormState> = _state.asStateFlow()

    init {
        if (recargoId > 0L) {
            viewModelScope.launch {
                repo.getAllRecargos().collect { lista ->
                    val r = lista.firstOrNull { it.id == recargoId }
                    if (r != null) {
                        _state.value = RecargoFormState(
                            id = r.id,
                            nombre = r.nombre,
                            monto = r.monto.toString(),
                            activo = r.activo
                        )
                    }
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }

    fun setMonto(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(monto = v)
        }
    }

    fun setActivo(v: Boolean) { _state.value = _state.value.copy(activo = v) }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val monto = s.monto.toDoubleOrNull() ?: 0.0
        if (monto <= 0.0) {
            _state.value = s.copy(error = "El monto debe ser mayor a 0")
            return
        }
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val recargo = Recargo(
                id = s.id ?: 0L,
                nombre = s.nombre.trim(),
                monto = monto,
                activo = s.activo
            )
            if (s.id != null && s.id > 0) repo.updateRecargo(recargo) else repo.insertRecargo(recargo)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}