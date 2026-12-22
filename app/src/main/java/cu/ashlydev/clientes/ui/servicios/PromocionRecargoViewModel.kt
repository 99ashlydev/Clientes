package cu.ashlydev.clientes.ui.servicios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.repository.ServicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PromocionRecargoViewModel @Inject constructor(
    private val repo: ServicioRepository
) : ViewModel() {

    fun insertarPromocion(nombre: String, porcentaje: Double, montoFijo: Double) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repo.insertPromocion(
                Promocion(
                    nombre = nombre.trim(),
                    porcentajeDescuento = porcentaje,
                    montoFijoDescuento = montoFijo
                )
            )
        }
    }

    fun eliminarPromocion(p: Promocion) { viewModelScope.launch { repo.deletePromocion(p) } }

    fun insertarRecargo(nombre: String, monto: Double) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            repo.insertRecargo(Recargo(nombre = nombre.trim(), monto = monto))
        }
    }

    fun eliminarRecargo(r: Recargo) { viewModelScope.launch { repo.deleteRecargo(r) } }
}