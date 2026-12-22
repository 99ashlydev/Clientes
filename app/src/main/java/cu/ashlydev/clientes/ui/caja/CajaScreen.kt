package cu.ashlydev.clientes.ui.caja

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Variante
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokGrayLight
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda

@Composable
fun CajaScreen(
    cajaViewModel: CajaViewModel = hiltViewModel(),
    cierreViewModel: CierreViewModel = hiltViewModel()
) {
    var tabIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Caja", color = TikTokTextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = TikTokBackground,
            contentColor = TikTokPink,
            indicator = { positions ->
                if (tabIndex < positions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[tabIndex]),
                        color = TikTokPink
                    )
                }
            },
            divider = {}
        ) {
            listOf("Cobrar", "Cierre").forEachIndexed { i, t ->
                Tab(
                    selected = tabIndex == i,
                    onClick = { tabIndex = i },
                    text = {
                        Text(
                            text = t,
                            color = if (tabIndex == i) TikTokTextPrimary else TikTokTextSecondary,
                            fontWeight = if (tabIndex == i) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        if (tabIndex == 0) CobrarTab(cajaViewModel)
        else CierreTab(cierreViewModel)
    }
}

@Composable
private fun CobrarTab(viewModel: CajaViewModel) {
    val state by viewModel.state.collectAsState()
    val moneda by viewModel.moneda.collectAsState()
    val context = LocalContext.current
    var mostrarClientes by remember { mutableStateOf(false) }
    var mostrarServicios by remember { mutableStateOf(false) }
    var mostrarCombos by remember { mutableStateOf(false) }
    var mostrarRecargos by remember { mutableStateOf(false) }
    var mostrarPromos by remember { mutableStateOf(false) }
    var mostrarRecibo by remember { mutableStateOf(false) }
    var mensajeRecibo by remember { mutableStateOf("") }

    // Modal de variantes
    if (state.servicioParaVariante != null && state.variantesParaServicio.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelarVariante() },
            title = { Text("Elige variante", color = TikTokTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.servicioParaVariante?.nombre ?: "", color = TikTokTextSecondary, fontSize = 13.sp)
                    // Opción sin variante
                    TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { viewModel.confirmarVariante(null) }) {
                        Text(
                            text = "Sin variante — ${Moneda.formatear(state.servicioParaVariante?.precioBase ?: 0.0, moneda)}",
                            color = TikTokTextPrimary,
                            fontSize = 14.sp
                        )
                    }
                    state.variantesParaServicio.forEach { v ->
                        TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { viewModel.confirmarVariante(v) }) {
                            Row {
                                Text(
                                    text = v.nombre,
                                    color = TikTokTextPrimary,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "+${Moneda.formatear(v.precioExtra, moneda)}",
                                    color = TikTokPink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelarVariante() }) {
                    Text("Cancelar", color = TikTokTextSecondary)
                }
            },
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
    }

    if (state.guardado && state.pagoGuardadoId != null && !mostrarRecibo) {
        Box(
            modifier = Modifier.fillMaxSize().background(TikTokBackground).padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("¡Pago registrado!", color = TikTokTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Total: ${Moneda.formatear(state.total, moneda)}", color = TikTokCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (state.montoDeuda > 0) {
                    Text("Deuda pendiente: ${Moneda.formatear(state.montoDeuda, moneda)}", color = TikTokPink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BotonPrincipal(
                        texto = "Vista previa recibo",
                        onClick = {
                            viewModel.generarMensajeRecibo(state.pagoGuardadoId!!) { msg ->
                                mensajeRecibo = msg
                                mostrarRecibo = true
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BotonPrincipal(
                        texto = "Nuevo cobro",
                        onClick = { viewModel.resetFormulario() },
                        modifier = Modifier.weight(1f),
                        color = TikTokGray
                    )
                }
            }
        }
    } else if (mostrarRecibo) {
        // Vista previa del recibo
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Vista previa del recibo", color = TikTokTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            TarjetaTikTok(Modifier.fillMaxWidth().weight(1f)) {
                androidx.compose.foundation.rememberScrollState().let { scroll ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .androidx.compose.foundation.verticalScroll(scroll)
                    ) {
                        Text(mensajeRecibo, color = TikTokTextPrimary, fontSize = 13.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonPrincipal(
                    texto = "Enviar por WhatsApp",
                    onClick = {
                        val cliente = state.clientes.firstOrNull { it.id == state.clienteId }
                        val telefono = cliente?.telefono?.replace(Regex("[^0-9+]"), "") ?: ""
                        val url = if (telefono.isNotEmpty()) {
                            "https://wa.me/$telefono?text=${Uri.encode(mensajeRecibo)}"
                        } else {
                            "https://wa.me/?text=${Uri.encode(mensajeRecibo)}"
                        }
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                    modifier = Modifier.weight(1f)
                )
                BotonPrincipal(
                    texto = "Cerrar",
                    onClick = {
                        mostrarRecibo = false
                        viewModel.resetFormulario()
                    },
                    modifier = Modifier.weight(1f),
                    color = TikTokGray
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text("Clienta *", color = TikTokTextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { mostrarClientes = !mostrarClientes }) {
                    val sel = state.clientes.firstOrNull { it.id == state.clienteId }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = sel?.nombre ?: "Toca para seleccionar",
                            color = if (sel != null) TikTokTextPrimary else TikTokGray,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Filled.Add, contentDescription = null, tint = TikTokPink)
                    }
                }
                if (mostrarClientes) {
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.clientes.forEach { c ->
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                                viewModel.setCliente(c.id)
                                mostrarClientes = false
                            }) {
                                Text(c.nombre, color = TikTokTextPrimary, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipEtiqueta("+ Servicio", onClick = { mostrarServicios = !mostrarServicios })
                    ChipEtiqueta("+ Combo", onClick = { mostrarCombos = !mostrarCombos }, colorFondo = TikTokCyan.copy(alpha = 0.2f), colorTexto = TikTokCyan)
                    ChipEtiqueta("+ Recargo", onClick = { mostrarRecargos = !mostrarRecargos }, colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                    ChipEtiqueta("Promo", onClick = { mostrarPromos = !mostrarPromos }, colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                }
            }

            if (mostrarServicios) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.servicios.forEach { s ->
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                                viewModel.solicitarServicio(s)
                                mostrarServicios = false
                            }) {
                                Text("${s.nombre} — ${Moneda.formatear(s.precioBase, moneda)}", color = TikTokTextPrimary, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            if (mostrarCombos) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.combos.forEach { c ->
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                                viewModel.agregarCombo(c)
                                mostrarCombos = false
                            }) {
                                Text("${c.nombre} — ${Moneda.formatear(c.precio, moneda)}", color = TikTokTextPrimary, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            if (mostrarRecargos) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.recargos.forEach { r ->
                            val seleccionado = state.recargosSeleccionados.any { it.id == r.id }
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { viewModel.toggleRecargo(r) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (seleccionado) "✓ ${r.nombre}" else r.nombre,
                                        color = if (seleccionado) TikTokPink else TikTokTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("+${Moneda.formatear(r.monto, moneda)}", color = TikTokTextSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (mostrarPromos) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                            viewModel.setPromocion(null)
                            mostrarPromos = false
                        }) {
                            Text("Sin promoción", color = TikTokTextPrimary, fontSize = 14.sp)
                        }
                        state.promociones.forEach { p ->
                            val sel = state.promocionSeleccionada?.id == p.id
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                                viewModel.setPromocion(p)
                                mostrarPromos = false
                            }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = if (sel) "✓ ${p.nombre}" else p.nombre,
                                        color = if (sel) TikTokPink else TikTokTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    val desc = if (p.porcentajeDescuento > 0) "${p.porcentajeDescuento.toInt()}%" else "-${Moneda.formatear(p.montoFijoDescuento, moneda)}"
                                    Text(desc, color = TikTokTextSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (state.lineas.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Servicios seleccionados", color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                items(state.lineas.size) { idx ->
                    val l = state.lineas[idx]
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(l.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(Moneda.formatear(l.precio, moneda), color = TikTokTextSecondary, fontSize = 12.sp)
                            }
                            IconButton(onClick = { viewModel.quitarLinea(idx) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Quitar", tint = TikTokGray)
                            }
                        }
                    }
                }
            }

            if (state.lineas.isNotEmpty()) {
                item {
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilaResumen("Subtotal", Moneda.formatear(state.subtotal, moneda))
                            if (state.totalRecargos > 0) FilaResumen("Recargos", "+${Moneda.formatear(state.totalRecargos, moneda)}")
                            if (state.descuento > 0) FilaResumen("Descuento", "-${Moneda.formatear(state.descuento, moneda)}")
                            CampoTexto(
                                valor = if (state.propina == 0.0) "" else state.propina.toString(),
                                onValorChange = viewModel::setPropina,
                                etiqueta = "Propina (opcional)",
                                teclado = androidx.compose.ui.text.input.KeyboardType.Decimal
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("TOTAL", color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                                Text(Moneda.formatear(state.total, moneda), color = TikTokPink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }

            if (state.lineas.isNotEmpty()) {
                item {
                    Text("Método de pago", color = TikTokTextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("efectivo", "transferencia", "tarjeta", "mixto").forEach { m ->
                            ChipEtiqueta(
                                texto = m,
                                onClick = { viewModel.setMetodoPago(m) },
                                colorFondo = if (state.metodoPago == m) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                            )
                        }
                    }
                }
                item {
                    CampoTexto(
                        valor = state.montoPagado,
                        onValorChange = viewModel::setMontoPagado,
                        etiqueta = "Monto pagado (deja vacío si pagó todo)",
                        teclado = androidx.compose.ui.text.input.KeyboardType.Decimal
                    )
                    if (state.montoDeuda > 0) {
                        Text(
                            text = "Deuda: ${Moneda.formatear(state.montoDeuda, moneda)}",
                            color = TikTokPink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                item {
                    CampoTexto(
                        valor = state.notas,
                        onValorChange = viewModel::setNotas,
                        etiqueta = "Notas (opcional)",
                        multilinea = true
                    )
                }
            }

            if (state.error != null) {
                item {
                    Text(state.error ?: "", color = TikTokPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            item {
                BotonPrincipal(
                    texto = if (state.guardando) "Guardando..." else "Registrar cobro",
                    onClick = { viewModel.guardar() },
                    habilitado = !state.guardando && state.clienteId != null && state.lineas.isNotEmpty()
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FilaResumen(label: String, valor: String) {
    Row {
        Text(label, color = TikTokTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(valor, color = TikTokTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CierreTab(viewModel: CierreViewModel) {
    val state by viewModel.state.collectAsState()
    val moneda by viewModel.moneda.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("hoy" to "Hoy", "semana" to "Semana", "mes" to "Mes").forEach { (k, label) ->
                    ChipEtiqueta(
                        texto = label,
                        onClick = { viewModel.cargar(k) },
                        colorFondo = if (state.periodo == k) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }
        }
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Resumen", color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    FilaResumen("Ingresos", Moneda.formatear(state.totalIngresos, moneda))
                    FilaResumen("Propinas", Moneda.formatear(state.totalPropinas, moneda))
                    FilaResumen("Gastos", Moneda.formatear(state.totalGastos, moneda))
                    FilaResumen("Ganancia neta", Moneda.formatear(state.totalIngresos - state.totalGastos, moneda))
                    FilaResumen("Deudas pendientes", Moneda.formatear(state.totalDeudas, moneda))
                    FilaResumen("Cantidad de cobros", state.cantidadPagos.toString())
                    FilaResumen("Ticket promedio", Moneda.formatear(state.ticketPromedio, moneda))
                }
            }
        }
        if (state.pagos.isEmpty()) {
            item { EstadoVacio("Sin cobros", "En este periodo no hay pagos registrados") }
        } else {
            item { Text("Cobros del periodo", color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            items(state.pagos, key = { it.id }) { p ->
                TarjetaTikTok(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(Formatos.fechaHora(p.fechaHora), color = TikTokTextSecondary, fontSize = 12.sp)
                            Text("Método: ${p.metodoPago}", color = TikTokTextPrimary, fontSize = 13.sp)
                            if (p.montoDeuda > 0) {
                                Text("Deuda: ${Moneda.formatear(p.montoDeuda, moneda)}", color = TikTokPink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text(Moneda.formatear(p.total, moneda), color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}