package cu.ashlydev.clientes.ui.finanzas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda

@Composable
fun FinanzasScreen(
    navController: NavHostController,
    onBack: () -> Unit,
    viewModel: FinanzasViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda by viewModel.moneda.collectAsState()
    var tabIndex by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Finanzas", onBack = onBack)

        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("hoy" to "Hoy", "semana" to "Semana", "mes" to "Mes", "ano" to "Año").forEach { (k, l) ->
                    ChipEtiqueta(
                        texto = l,
                        onClick = { viewModel.cargar(k) },
                        colorFondo = if (state.periodo == k) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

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
            listOf("Resumen", "Gastos", "Top").forEachIndexed { i, t ->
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
            0 -> ResumenTab(state, moneda)
            1 -> GastosTab(state, moneda, onNuevoGasto = { navController.navigate("gasto_form") }, onEliminar = { viewModel.eliminarGasto(it) })
            2 -> TopTab(state, moneda)
        }
    }
}

@Composable
private fun ResumenTab(state: FinanzasUiState, moneda: String) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ingresos", color = TikTokTextSecondary, fontSize = 12.sp)
                    Text(
                        text = Moneda.formatear(state.ingresos, moneda),
                        color = TikTokCyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gastos", color = TikTokTextSecondary, fontSize = 12.sp)
                    Text(
                        text = Moneda.formatear(state.gastos, moneda),
                        color = TikTokPink,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ganancia neta", color = TikTokTextSecondary, fontSize = 12.sp)
                    Text(
                        text = Moneda.formatear(state.gananciaNeta, moneda),
                        color = if (state.gananciaNeta >= 0) TikTokCyan else TikTokPink,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilaResumen("Cantidad de cobros", state.cantidadPagos.toString())
                    FilaResumen("Ticket promedio", Moneda.formatear(state.ticketPromedio, moneda))
                }
            }
        }
    }
}

@Composable
private fun GastosTab(
    state: FinanzasUiState,
    moneda: String,
    onNuevoGasto: () -> Unit,
    onEliminar: (cu.ashlydev.clientes.data.local.entity.Gasto) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(16.dp)) {
            ChipEtiqueta(texto = "+ Nuevo gasto", onClick = onNuevoGasto)
        }
        if (state.listaGastos.isEmpty()) {
            EstadoVacio("Sin gastos", "Registra tus gastos para ver tu ganancia neta real")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.listaGastos, key = { it.id }) { g ->
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(g.concepto, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(Formatos.fecha(g.fecha), color = TikTokTextSecondary, fontSize = 12.sp)
                                if (g.notas.isNotBlank()) {
                                    Text(g.notas, color = TikTokTextSecondary, fontSize = 11.sp)
                                }
                            }
                            Text(
                                text = Moneda.formatear(g.monto, moneda),
                                color = TikTokPink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            IconButton(onClick = { onEliminar(g) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopTab(state: FinanzasUiState, moneda: String) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Servicios más rentables",
                color = TikTokTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        if (state.serviciosRentables.isEmpty()) {
            item { Text("Aún no hay datos", color = TikTokTextSecondary, fontSize = 13.sp) }
        } else {
            items(state.serviciosRentables) { s ->
                TarjetaTikTok(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${s.cantidad} veces", color = TikTokTextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = Moneda.formatear(s.ingresos, moneda),
                            color = TikTokCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Clientas que más gastan",
                color = TikTokTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        if (state.clientasTop.isEmpty()) {
            item { Text("Aún no hay datos", color = TikTokTextSecondary, fontSize = 13.sp) }
        } else {
            items(state.clientasTop) { c ->
                TarjetaTikTok(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(c.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("${c.cantidadPagos} pagos", color = TikTokTextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = Moneda.formatear(c.gastado, moneda),
                            color = TikTokPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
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