package cu.ashlydev.clientes.ui.ajustes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.prefs.AjustesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AjustesUiState(
    val moneda: String = "USD",
    val nombreNegocio: String = "Clientes",
    val diasRellenoDefecto: String = "21",
    val plantillaWhatsApp: String = "",
    val guardando: Boolean = false,
    val guardado: Boolean = false
)

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val ajustes: AjustesStore
) : ViewModel() {

    private val _state = MutableStateFlow(AjustesUiState())
    val state: StateFlow<AjustesUiState> = _state.asStateFlow()

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            _state.value = AjustesUiState(
                moneda = ajustes.moneda.first(),
                nombreNegocio = ajustes.nombreNegocio.first(),
                diasRellenoDefecto = ajustes.diasRellenoDefecto.first().toString(),
                plantillaWhatsApp = ajustes.plantillaWhatsApp.first()
            )
        }
    }

    fun setMoneda(m: String) { _state.value = _state.value.copy(moneda = m) }
    fun setNombreNegocio(v: String) { _state.value = _state.value.copy(nombreNegocio = v) }

    fun setDiasRellenoDefecto(v: String) {
        if (v.all { it.isDigit() }) {
            _state.value = _state.value.copy(diasRellenoDefecto = v)
        }
    }

    fun setPlantillaWhatsApp(v: String) { _state.value = _state.value.copy(plantillaWhatsApp = v) }

    fun guardar() {
        val s = _state.value
        _state.value = s.copy(guardando = true, guardado = false)
        viewModelScope.launch {
            ajustes.setMoneda(s.moneda)
            ajustes.setNombreNegocio(s.nombreNegocio.trim().ifBlank { "Clientes" })
            ajustes.setDiasRellenoDefecto(s.diasRellenoDefecto.toIntOrNull()?.coerceIn(1, 90) ?: 21)
            ajustes.setPlantillaWhatsApp(s.plantillaWhatsApp.trim())
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}