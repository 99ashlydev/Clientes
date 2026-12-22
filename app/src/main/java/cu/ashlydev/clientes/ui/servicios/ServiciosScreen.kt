package cu.ashlydev.clientes.ui.servicios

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cu.ashlydev.clientes.data.local.entity.Combo
import cu.ashlydev.clientes.data.local.entity.Promocion
import cu.ashlydev.clientes.data.local.entity.Recargo
import cu.ashlydev.clientes.data.local.entity.Servicio
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokGrayLight
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda

private val tabs = listOf("Servicios", "Combos", "Promos", "Recargos")

@Composable
fun ServiciosScreen(
    navController: NavHostController,
    viewModel: ServiciosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val moneda = rememberMoneda()
    var tabIndex by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Servicios",
                    color = TikTokTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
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
                tabs.forEachIndexed { i, t ->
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

            when (tabIndex) {
                0 -> ListaServicios(
                    servicios = state.servicios,
                    moneda = moneda,
                    onEdit = { navController.navigate("servicio_form?servicioId=${it.id}") },
                    onVariantes = { navController.navigate("variantes/${it.id}") },
                    onToggle = { s, a -> viewModel.setServicioActivo(s, a) },
                    onDelete = { viewModel.eliminarServicio(it) }
                )
                1 -> ListaCombos(
                    combos = state.combos,
                    moneda = moneda,
                    onEdit = { navController.navigate("combo_form?comboId=${it.id}") },
                    onToggle = { viewModel.toggleComboActivo(it) },
                    onDelete = { viewModel.eliminarCombo(it) }
                )
                2 -> ListaPromos(
                    promos = state.promociones,
                    moneda = moneda,
                    onEdit = { navController.navigate("promocion_form?promoId=${it.id}") },
                    onToggle = { viewModel.togglePromocionActiva(it) },
                    onDelete = { viewModel.eliminarPromocion(it) }
                )
                3 -> ListaRecargos(
                    recargos = state.recargos,
                    moneda = moneda,
                    onEdit = { navController.navigate("recargo_form?recargoId=${it.id}") },
                    onToggle = { viewModel.toggleRecargoActivo(it) },
                    onDelete = { viewModel.eliminarRecargo(it) }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                when (tabIndex) {
                    0 -> navController.navigate("servicio_form")
                    1 -> navController.navigate("combo_form")
                    2 -> navController.navigate("promocion_form")
                    3 -> navController.navigate("recargo_form")
                }
            },
            containerColor = TikTokPink,
            contentColor = TikTokWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 96.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Nuevo")
        }
    }
}

@Composable
private fun ListaServicios(
    servicios: List<Servicio>,
    moneda: String,
    onEdit: (Servicio) -> Unit,
    onVariantes: (Servicio) -> Unit,
    onToggle: (Servicio, Boolean) -> Unit,
    onDelete: (Servicio) -> Unit
) {
    if (servicios.isEmpty()) {
        EstadoVacio("Sin servicios", "Toca + para crear tu primer servicio")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(servicios, key = { it.id }) { s ->
            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { onEdit(s) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(
                            text = "${Moneda.formatear(s.precioBase, moneda)} · ${s.duracionMin} min · relleno cada ${s.diasRelleno} días",
                            color = TikTokTextSecondary, fontSize = 12.sp
                        )
                        if (!s.activo) {
                            Spacer(Modifier.height(4.dp))
                            ChipEtiqueta("Inactivo", colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                        }
                    }
                    IconButton(onClick = { onVariantes(s) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Variantes", tint = TikTokCyan)
                    }
                    Switch(
                        checked = s.activo,
                        onCheckedChange = { onToggle(s, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TikTokWhite,
                            checkedTrackColor = TikTokPink,
                            uncheckedThumbColor = TikTokGray,
                            uncheckedTrackColor = TikTokGrayLight
                        )
                    )
                    IconButton(onClick = { onDelete(s) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaCombos(
    combos: List<Combo>,
    moneda: String,
    onEdit: (Combo) -> Unit,
    onToggle: (Combo) -> Unit,
    onDelete: (Combo) -> Unit
) {
    if (combos.isEmpty()) {
        EstadoVacio("Sin combos", "Toca + para crear tu primer combo")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(combos, key = { it.id }) { c ->
            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { onEdit(c) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(c.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(
                            text = "${Moneda.formatear(c.precio, moneda)} · ${c.duracionMin} min",
                            color = TikTokTextSecondary, fontSize = 12.sp
                        )
                        if (!c.activo) {
                            Spacer(Modifier.height(4.dp))
                            ChipEtiqueta("Inactivo", colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                        }
                    }
                    Switch(
                        checked = c.activo,
                        onCheckedChange = { onToggle(c) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TikTokWhite,
                            checkedTrackColor = TikTokPink,
                            uncheckedThumbColor = TikTokGray,
                            uncheckedTrackColor = TikTokGrayLight
                        )
                    )
                    IconButton(onClick = { onDelete(c) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaPromos(
    promos: List<Promocion>,
    moneda: String,
    onEdit: (Promocion) -> Unit,
    onToggle: (Promocion) -> Unit,
    onDelete: (Promocion) -> Unit
) {
    if (promos.isEmpty()) {
        EstadoVacio("Sin promociones", "Toca + para crear tu primera promoción")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(promos, key = { it.id }) { p ->
            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { onEdit(p) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        val desc = when {
                            p.porcentajeDescuento > 0 -> "${p.porcentajeDescuento.toInt()}% de descuento"
                            p.montoFijoDescuento > 0 -> "${Moneda.formatear(p.montoFijoDescuento, moneda)} de descuento"
                            else -> "Sin descuento configurado"
                        }
                        Text(desc, color = TikTokTextSecondary, fontSize = 12.sp)
                        if (!p.activa) {
                            Spacer(Modifier.height(4.dp))
                            ChipEtiqueta("Inactiva", colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                        }
                    }
                    Switch(
                        checked = p.activa,
                        onCheckedChange = { onToggle(p) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TikTokWhite,
                            checkedTrackColor = TikTokPink,
                            uncheckedThumbColor = TikTokGray,
                            uncheckedTrackColor = TikTokGrayLight
                        )
                    )
                    IconButton(onClick = { onDelete(p) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaRecargos(
    recargos: List<Recargo>,
    moneda: String,
    onEdit: (Recargo) -> Unit,
    onToggle: (Recargo) -> Unit,
    onDelete: (Recargo) -> Unit
) {
    if (recargos.isEmpty()) {
        EstadoVacio("Sin recargos", "Toca + para crear tu primer recargo")
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(recargos, key = { it.id }) { r ->
            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { onEdit(r) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(r.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(Moneda.formatear(r.monto, moneda), color = TikTokTextSecondary, fontSize = 12.sp)
                        if (!r.activo) {
                            Spacer(Modifier.height(4.dp))
                            ChipEtiqueta("Inactivo", colorFondo = TikTokGrayLight, colorTexto = TikTokGray)
                        }
                    }
                    Switch(
                        checked = r.activo,
                        onCheckedChange = { onToggle(r) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TikTokWhite,
                            checkedTrackColor = TikTokPink,
                            uncheckedThumbColor = TikTokGray,
                            uncheckedTrackColor = TikTokGrayLight
                        )
                    )
                    IconButton(onClick = { onDelete(r) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                    }
                }
            }
        }
    }
}