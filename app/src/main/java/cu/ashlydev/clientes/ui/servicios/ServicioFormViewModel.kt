package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServicioFormState(
    val id: Long? = null,
    val nombre: String = "",
    val precioBase: String = "",
    val duracionMin: String = "60",
    val diasRelleno: String = "21",
    val notas: String = "",
    val activo: Boolean = true,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ServicioFormViewModel @Inject constructor(
    private val repo: ServicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val servicioId: Long = savedStateHandle.get<String>("servicioId")?.toLongOrNull() ?: 0L

    private val _state = MutableStateFlow(ServicioFormState())
    val state: StateFlow<ServicioFormState> = _state.asStateFlow()

    init {
        if (servicioId > 0L) {
            viewModelScope.launch {
                repo.getServicioById(servicioId)?.let { s ->
                    _state.value = ServicioFormState(
                        id = s.id,
                        nombre = s.nombre,
                        precioBase = s.precioBase.toString(),
                        duracionMin = s.duracionMin.toString(),
                        diasRelleno = s.diasRelleno.toString(),
                        notas = s.notas,
                        activo = s.activo
                    )
                }
            }
        }
    }

    fun setNombre(v: String) { _state.value = _state.value.copy(nombre = v) }
    fun setPrecio(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(precioBase = v)
        }
    }
    fun setDuracion(v: String) { if (v.all { it.isDigit() }) _state.value = _state.value.copy(duracionMin = v) }
    fun setDiasRelleno(v: String) { if (v.all { it.isDigit() }) _state.value = _state.value.copy(diasRelleno = v) }
    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun guardar() {
        val s = _state.value
        if (s.nombre.isBlank()) {
            _state.value = s.copy(error = "El nombre es obligatorio")
            return
        }
        val precio = s.precioBase.toDoubleOrNull() ?: 0.0
        val dur = s.duracionMin.toIntOrNull() ?: 60
        val dias = s.diasRelleno.toIntOrNull() ?: 21
        _state.value = s.copy(guardando = true, error = null)
        viewModelScope.launch {
            val existente = if (s.id != null && s.id > 0) repo.getServicioById(s.id) else null
            val servicio = (existente ?: Servicio(nombre = s.nombre)).copy(
                nombre = s.nombre.trim(),
                precioBase = precio,
                duracionMin = dur,
                diasRelleno = dias,
                notas = s.notas.trim(),
                activo = s.activo
            )
            if (existente == null) repo.insertServicio(servicio) else repo.updateServicio(servicio)
            _state.value = _state.value.copy(guardando = false, guardado = true)
        }
    }
}