package cu.ashlydev.clientes.ui.inventario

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cu.ashlydev.clientes.data.local.entity.Material
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.PantallaHeader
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

@Composable
fun InventarioScreen(
    navController: NavHostController,
    onBack: () -> Unit,
    viewModel: InventarioViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = TikTokBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("material_form") },
                containerColor = TikTokPink,
                contentColor = TikTokWhite
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo material")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokBackground)
                .padding(padding)
        ) {
            PantallaHeader(titulo = "Inventario", onBack = onBack)

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Resumen
                item {
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Valor del inventario", color = TikTokTextSecondary, fontSize = 12.sp)
                            Text(
                                text = Moneda.formatear(state.valorTotal, "USD"),
                                color = TikTokCyan,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.stockBajo.isNotEmpty()) {
                                Text(
                                    text = "⚠️ ${state.stockBajo.size} material(es) con stock bajo",
                                    color = TikTokPink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Lista de compras sugerida
                if (state.stockBajo.isNotEmpty()) {
                    item {
                        Text(
                            text = "Lista de compras sugerida",
                            color = TikTokTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    item {
                        TarjetaTikTok(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                state.stockBajo.forEach { m ->
                                    val faltante = (m.cantidadMinima - m.cantidadActual).coerceAtLeast(0.0)
                                    Row {
                                        Text(
                                            text = "• ${m.nombre}",
                                            color = TikTokTextPrimary,
                                            fontSize = 13.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "comprar ${faltante} ${m.unidad}",
                                            color = TikTokPink,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Materiales
                if (state.materiales.isEmpty()) {
                    item {
                        EstadoVacio("Sin materiales", "Toca + para agregar tu primer material")
                    }
                } else {
                    item {
                        Text(
                            text = "Materiales (${state.materiales.size})",
                            color = TikTokTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    items(state.materiales, key = { it.id }) { m ->
                        TarjetaMaterial(
                            material = m,
                            onEdit = { navController.navigate("material_form?materialId=${m.id}") },
                            onMenos = { viewModel.ajustarCantidad(m, -1.0) },
                            onMas = { viewModel.ajustarCantidad(m, 1.0) },
                            onEliminar = { viewModel.eliminar(m) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaMaterial(
    material: Material,
    onEdit: () -> Unit,
    onMenos: () -> Unit,
    onMas: () -> Unit,
    onEliminar: () -> Unit
) {
    val bajo = material.cantidadActual <= material.cantidadMinima
    TarjetaTikTok(Modifier.fillMaxWidth(), onClick = onEdit) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = material.nombre,
                        color = TikTokTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${formatCantidad(material.cantidadActual)} ${material.unidad} · mín ${formatCantidad(material.cantidadMinima)}",
                        color = if (bajo) TikTokPink else TikTokTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (bajo) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (material.notas.isNotBlank()) {
                        Text(material.notas, color = TikTokTextSecondary, fontSize = 11.sp)
                    }
                }
                if (bajo) {
                    ChipEtiqueta("Stock bajo", colorFondo = TikTokPink.copy(alpha = 0.15f), colorTexto = TikTokPink)
                    Spacer(Modifier.width(6.dp))
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onMenos) {
                    Icon(Icons.Filled.Remove, contentDescription = "Menos", tint = TikTokTextPrimary)
                }
                Text(
                    text = formatCantidad(material.cantidadActual),
                    color = TikTokTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                IconButton(onClick = onMas) {
                    Icon(Icons.Filled.Add, contentDescription = "Más", tint = TikTokTextPrimary)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${Moneda.formatear(material.precioUnitario, "USD")} / ${material.unidad}",
                    color = TikTokTextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

private fun formatCantidad(c: Double): String {
    return if (c == c.toLong().toDouble()) c.toLong().toString() else String.format("%.1f", c)
}