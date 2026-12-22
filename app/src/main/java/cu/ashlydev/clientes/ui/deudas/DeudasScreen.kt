package cu.ashlydev.clientes.ui.deudas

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda

@Composable
fun DeudasScreen(
    onBack: () -> Unit,
    viewModel: DeudasViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda = rememberMoneda()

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
            PantallaHeader(titulo = "Deudas", onBack = onBack)

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Text(
                            text = Moneda.formatear(state.totalDeuda, moneda),
                            color = TikTokPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                        Text("Total pendiente", color = TikTokTextSecondary, fontSize = 12.sp)
                    }
                }

                if (state.deudas.isEmpty()) {
                    item { EstadoVacio("Sin deudas", "Toca + para agregar una deuda") }
                } else {
                    items(state.deudas, key = { it.deuda.id }) { d ->
                        TarjetaTikTok(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(d.nombreCliente, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    Text(Formatos.fechaHora(d.deuda.fechaCreacion), color = TikTokTextSecondary, fontSize = 12.sp)
                                    if (d.deuda.notas.isNotBlank()) {
                                        Text(d.deuda.notas, color = TikTokTextSecondary, fontSize = 12.sp)
                                    }
                                    Text(
                                        text = Moneda.formatear(d.deuda.monto, moneda),
                                        color = TikTokPink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                ChipEtiqueta(
                                    texto = "Pagada",
                                    onClick = { viewModel.marcarPagada(d.deuda) },
                                    colorFondo = TikTokCyan.copy(alpha = 0.2f),
                                    colorTexto = TikTokCyan
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { viewModel.abrirFormulario() },
            containerColor = TikTokPink,
            contentColor = TikTokWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 96.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Nueva deuda")
        }
    }

    if (state.mostrarFormulario) {
        FormularioDeudaDialog(
            clientes = state.clientes,
            onDismiss = { viewModel.cerrarFormulario() },
            onGuardar = { clienteId, monto, notas ->
                viewModel.agregarDeuda(clienteId, monto, notas)
            }
        )
    }
}

@Composable
private fun FormularioDeudaDialog(
    clientes: List<cu.ashlydev.clientes.data.local.entity.Cliente>,
    onDismiss: () -> Unit,
    onGuardar: (Long, Double, String) -> Unit
) {
    var clienteId by remember { mutableStateOf<Long?>(null) }
    var mostrarClientes by remember { mutableStateOf(false) }
    var monto by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva deuda", color = TikTokTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Clienta *", color = TikTokTextSecondary, fontSize = 12.sp)
                TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { mostrarClientes = !mostrarClientes }) {
                    val sel = clientes.firstOrNull { it.id == clienteId }
                    Text(
                        text = sel?.nombre ?: "Toca para seleccionar",
                        color = if (sel != null) TikTokTextPrimary else TikTokGray,
                        fontSize = 14.sp
                    )
                }
                if (mostrarClientes) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        clientes.forEach { c ->
                            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = {
                                clienteId = c.id
                                mostrarClientes = false
                            }) {
                                Text(c.nombre, color = TikTokTextPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }

                CampoTexto(
                    valor = monto,
                    onValorChange = {
                        if (it.isEmpty() || it.matches(Regex("\\d*\\.?\\d*"))) monto = it
                    },
                    etiqueta = "Monto *",
                    teclado = KeyboardType.Decimal
                )

                CampoTexto(
                    valor = notas,
                    onValorChange = { notas = it },
                    etiqueta = "Notas (opcional)",
                    multilinea = true
                )

                if (error != null) {
                    Text(error!!, color = TikTokPink, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val m = monto.toDoubleOrNull() ?: 0.0
                if (clienteId == null) {
                    error = "Selecciona una clienta"
                    return@TextButton
                }
                if (m <= 0.0) {
                    error = "El monto debe ser mayor a 0"
                    return@TextButton
                }
                onGuardar(clienteId!!, m, notas)
            }) {
                Text("Guardar", color = TikTokPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TikTokTextSecondary)
            }
        },
        containerColor = TikTokSurface
    )
}