package cu.ashlydev.clientes.ui.caja

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.data.local.entity.Deuda
import cu.ashlydev.clientes.data.local.entity.Pago
import cu.ashlydev.clientes.data.local.entity.PagoDetalle
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.data.local.entity.Variante
import cu.ashlydev.clientes.data.prefs.AjustesStore
import cu.ashlydev.clientes.data.repository.ClienteRepository
import cu.ashlydev.clientes.data.repository.DeudaRepository
import cu.ashlydev.clientes.data.repository.MaterialRepository
import cu.ashlydev.clientes.data.repository.PagoRepository
import cu.ashlydev.clientes.data.repository.ServicioRepository
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LineaCobro(
    val servicioId: Long? = null,
    val comboId: Long? = null,
    val varianteId: Long? = null,
    val nombre: String,
    val precio: Double,
    val cantidad: Int = 1
)

data class CajaUiState(
    val clienteId: Long? = null,
    val clientes: List<Cliente> = emptyList(),
    val servicios: List<Servicio> = emptyList(),
    val combos: List<Combo> = emptyList(),
    val promociones: List<Promocion> = emptyList(),
    val recargos: List<Recargo> = emptyList(),
    val lineas: List<LineaCobro> = emptyList(),
    val recargosSeleccionados: List<Recargo> = emptyList(),
    val promocionSeleccionada: Promocion? = null,
    val propina: Double = 0.0,
    val metodoPago: String = "efectivo",
    val montoPagado: String = "",
    val notas: String = "",
    val subtotal: Double = 0.0,
    val totalRecargos: Double = 0.0,
    val descuento: Double = 0.0,
    val total: Double = 0.0,
    val montoDeuda: Double = 0.0,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val pagoGuardadoId: Long? = null,
    val error: String? = null,
    val variantesParaServicio: List<Variante> = emptyList(),
    val servicioParaVariante: Servicio? = null
)

@HiltViewModel
class CajaViewModel @Inject constructor(
    private val clienteRepo: ClienteRepository,
    private val servicioRepo: ServicioRepository,
    private val pagoRepo: PagoRepository,
    private val materialRepo: MaterialRepository,
    private val deudaRepo: DeudaRepository,
    private val ajustes: AjustesStore,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val clienteIdPre: Long? = savedStateHandle.get<String>("clienteId")?.toLongOrNull()?.takeIf { it > 0 }
    private val servicioIdPre: Long? = savedStateHandle.get<String>("servicioId")?.toLongOrNull()?.takeIf { it > 0 }

    private val _state = MutableStateFlow(CajaUiState())
    val state: StateFlow<CajaUiState> = _state.asStateFlow()

    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")

    init {
        viewModelScope.launch {
            clienteRepo.getAll().collect { lista ->
                _state.value = _state.value.copy(clientes = lista)
                if (clienteIdPre != null && _state.value.clienteId == null) {
                    _state.value = _state.value.copy(clienteId = clienteIdPre)
                }
            }
        }
        viewModelScope.launch {
            servicioRepo.getServiciosActivos().collect { lista ->
                _state.value = _state.value.copy(servicios = lista)
                if (servicioIdPre != null && _state.value.lineas.isEmpty()) {
                    val s = lista.firstOrNull { it.id == servicioIdPre }
                    if (s != null) solicitarServicio(s)
                }
            }
        }
        viewModelScope.launch {
            servicioRepo.getCombosActivos().collect { lista -> _state.value = _state.value.copy(combos = lista) }
        }
        viewModelScope.launch {
            servicioRepo.getPromocionesActivas().collect { lista -> _state.value = _state.value.copy(promociones = lista) }
        }
        viewModelScope.launch {
            servicioRepo.getRecargosActivos().collect { lista -> _state.value = _state.value.copy(recargos = lista) }
        }
    }

    fun setCliente(id: Long) { _state.value = _state.value.copy(clienteId = id) }

    fun solicitarServicio(s: Servicio) {
        viewModelScope.launch {
            val variantes = servicioRepo.getVariantesDeServicioList(s.id).filter { it.activa }
            if (variantes.isEmpty()) {
                agregarServicioDirecto(s, null)
            } else {
                _state.value = _state.value.copy(
                    variantesParaServicio = variantes,
                    servicioParaVariante = s
                )
            }
        }
    }

    fun confirmarVariante(v: Variante?) {
        val s = _state.value.servicioParaVariante ?: return
        agregarServicioDirecto(s, v)
        _state.value = _state.value.copy(
            variantesParaServicio = emptyList(),
            servicioParaVariante = null
        )
    }

    fun cancelarVariante() {
        _state.value = _state.value.copy(
            variantesParaServicio = emptyList(),
            servicioParaVariante = null
        )
    }

    private fun agregarServicioDirecto(s: Servicio, v: Variante?) {
        val nombre = if (v != null) "${s.nombre} · ${v.nombre}" else s.nombre
        val precio = s.precioBase + (v?.precioExtra ?: 0.0)
        val lineas = _state.value.lineas + LineaCobro(
            servicioId = s.id,
            varianteId = v?.id,
            nombre = nombre,
            precio = precio
        )
        recalcular(_state.value.copy(lineas = lineas))
    }

    fun agregarCombo(c: Combo) {
        val lineas = _state.value.lineas + LineaCobro(comboId = c.id, nombre = c.nombre, precio = c.precio)
        recalcular(_state.value.copy(lineas = lineas))
    }

    fun quitarLinea(index: Int) {
        val lineas = _state.value.lineas.toMutableList()
        if (index in lineas.indices) {
            lineas.removeAt(index)
            recalcular(_state.value.copy(lineas = lineas))
        }
    }

    fun toggleRecargo(r: Recargo) {
        val actuales = _state.value.recargosSeleccionados.toMutableList()
        if (actuales.any { it.id == r.id }) actuales.removeAll { it.id == r.id }
        else actuales.add(r)
        recalcular(_state.value.copy(recargosSeleccionados = actuales))
    }

    fun setPromocion(p: Promocion?) { recalcular(_state.value.copy(promocionSeleccionada = p)) }

    fun setPropina(v: String) {
        val d = v.toDoubleOrNull() ?: 0.0
        recalcular(_state.value.copy(propina = d))
    }

    fun setMetodoPago(m: String) { _state.value = _state.value.copy(metodoPago = m) }

    fun setMontoPagado(v: String) {
        if (v.isEmpty() || v.matches(Regex("\\d*\\.?\\d*"))) {
            _state.value = _state.value.copy(montoPagado = v)
            recalcular(_state.value)
        }
    }

    fun setNotas(v: String) { _state.value = _state.value.copy(notas = v) }

    fun resetFormulario() {
        _state.value = CajaUiState(
            clientes = _state.value.clientes,
            servicios = _state.value.servicios,
            combos = _state.value.combos,
            promociones = _state.value.promociones,
            recargos = _state.value.recargos
        )
    }

    private fun recalcular(s: CajaUiState) {
        val subtotal = s.lineas.sumOf { it.precio * it.cantidad }
        val totalRecargos = s.recargosSeleccionados.sumOf { it.monto }
        val baseConRecargos = subtotal + totalRecargos
        val descuento = when {
            s.promocionSeleccionada == null -> 0.0
            s.promocionSeleccionada.porcentajeDescuento > 0 ->
                baseConRecargos * (s.promocionSeleccionada.porcentajeDescuento / 100.0)
            s.promocionSeleccionada.montoFijoDescuento > 0 ->
                s.promocionSeleccionada.montoFijoDescuento.coerceAtMost(baseConRecargos)
            else -> 0.0
        }
        val total = (baseConRecargos - descuento + s.propina).coerceAtLeast(0.0)
        val pagado = if (s.montoPagado.isBlank()) total else (s.montoPagado.toDoubleOrNull() ?: total)
        val deuda = (total - pagado).coerceAtLeast(0.0)

        _state.value = s.copy(
            subtotal = subtotal,
            totalRecargos = totalRecargos,
            descuento = descuento,
            total = total,
            montoDeuda = deuda
        )
    }

    fun guardar() {
        val s = _state.value
        if (s.clienteId == null) {
            _state.value = s.copy(error = "Selecciona una clienta")
            return
        }
        if (s.lineas.isEmpty()) {
            _state.value = s.copy(error = "Agrega al menos un servicio")
            return
        }
        val pagado = if (s.montoPagado.isBlank()) s.total else (s.montoPagado.toDoubleOrNull() ?: s.total)
        _state.value = s.copy(guardando = true, error = null)

        viewModelScope.launch {
            val pago = Pago(
                clienteId = s.clienteId!!,
                subtotal = s.subtotal,
                recargos = s.totalRecargos,
                descuentos = s.descuento,
                propina = s.propina,
                total = s.total,
                metodoPago = s.metodoPago,
                montoPagado = pagado,
                montoDeuda = s.montoDeuda,
                notas = s.notas.trim()
            )
            val pagoId = pagoRepo.insert(pago)

            s.lineas.forEach { l ->
                pagoRepo.insertDetalle(
                    PagoDetalle(
                        pagoId = pagoId,
                        servicioId = l.servicioId,
                        comboId = l.comboId,
                        varianteId = l.varianteId,
                        nombre = l.nombre,
                        precio = l.precio,
                        cantidad = l.cantidad
                    )
                )
                if (l.servicioId != null) consumirMaterialesDeServicio(l.servicioId)
            }

            // 🔑 Si hay deuda, crear automáticamente un registro en la tabla `deudas`
            if (s.montoDeuda > 0.0) {
                deudaRepo.insert(
                    Deuda(
                        clienteId = s.clienteId!!,
                        monto = s.montoDeuda,
                        notas = "Deuda de cobro #$pagoId"
                    )
                )
            }

            val cliente = clienteRepo.getById(s.clienteId!!)
            if (cliente != null) {
                val diasRelleno = calcularDiasRelleno(s, cliente.diasRelleno)
                val ahora = System.currentTimeMillis()
                val proximo = Formatos.sumarDias(ahora, diasRelleno)
                clienteRepo.actualizarFechas(cliente.id, ahora, proximo)
            }

            _state.value = _state.value.copy(
                guardando = false,
                guardado = true,
                pagoGuardadoId = pagoId
            )
        }
    }

    private suspend fun consumirMaterialesDeServicio(servicioId: Long) {
        val servicio = servicioRepo.getServicioById(servicioId) ?: return
        val notas = servicio.notas.trim()
        if (!notas.contains(":")) return
        val partes = notas.split(",")
        for (p in partes) {
            val kv = p.split(":")
            if (kv.size == 2) {
                val matId = kv[0].trim().toLongOrNull() ?: continue
                val cant = kv[1].trim().toDoubleOrNull() ?: continue
                val material = materialRepo.getById(matId) ?: continue
                val nuevaCant = (material.cantidadActual - cant).coerceAtLeast(0.0)
                materialRepo.setCantidad(matId, nuevaCant)
            }
        }
    }

    private fun calcularDiasRelleno(s: CajaUiState, fallback: Int): Int {
        val primero = s.servicios.firstOrNull { serv -> s.lineas.any { it.servicioId == serv.id } }
        return primero?.diasRelleno ?: fallback
    }

    fun generarMensajeRecibo(pagoId: Long, onMensaje: (String) -> Unit) {
        viewModelScope.launch {
            val pago = pagoRepo.getAll().first().firstOrNull { it.id == pagoId } ?: return@launch
            val detalle = pagoRepo.getDetalle(pagoId)
            val cliente = clienteRepo.getById(pago.clienteId)
            val nombreNegocio = ajustes.nombreNegocio.first()
            val m = moneda.value

            val sb = StringBuilder()
            sb.appendLine("*Recibo - $nombreNegocio*")
            sb.appendLine("Clienta: ${cliente?.nombre ?: "—"}")
            sb.appendLine("Fecha: ${Formatos.fechaHora(pago.fechaHora)}")
            sb.appendLine()
            detalle.forEach { d ->
                sb.appendLine("• ${d.nombre} — ${Moneda.formatear(d.precio, m)}")
            }
            if (pago.recargos > 0) sb.appendLine("Recargos: +${Moneda.formatear(pago.recargos, m)}")
            if (pago.descuentos > 0) sb.appendLine("Descuento: -${Moneda.formatear(pago.descuentos, m)}")
            if (pago.propina > 0) sb.appendLine("Propina: +${Moneda.formatear(pago.propina, m)}")
            sb.appendLine("*Total: ${Moneda.formatear(pago.total, m)}*")
            sb.appendLine("Pagado: ${Moneda.formatear(pago.montoPagado, m)}")
            if (pago.montoDeuda > 0) sb.appendLine("Deuda: ${Moneda.formatear(pago.montoDeuda, m)}")
            sb.appendLine("Método: ${pago.metodoPago}")

            onMensaje(sb.toString())
        }
    }
}