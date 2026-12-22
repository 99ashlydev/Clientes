package cu.ashlydev.clientes.ui.clientes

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.AvatarInicial
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda
import java.util.Calendar

@Composable
fun ClienteDetalleScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onCobrar: () -> Unit,
    onNuevaCita: (Long) -> Unit,
    onEditarPago: (Long) -> Unit,
    viewModel: ClienteDetalleViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda = rememberMoneda()
    val c = state.cliente

    var mostrarDialogoRelleno by remember { mutableStateOf(false) }
    var fechaRellenoInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = c?.nombre ?: "Clienta",
            onBack = onBack,
            accion = {
                if (c != null) {
                    IconButton(onClick = { onEdit(c.id) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = TikTokTextPrimary)
                    }
                }
            }
        )

        if (c == null) return@Column

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Acciones rápidas
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipEtiqueta(
                        texto = "💅 Cobrar",
                        onClick = onCobrar,
                        colorFondo = TikTokPink.copy(alpha = 0.2f),
                        colorTexto = TikTokPink
                    )
                    ChipEtiqueta(
                        texto = "📅 Agendar",
                        onClick = { onNuevaCita(c.id) },
                        colorFondo = TikTokCyan.copy(alpha = 0.2f),
                        colorTexto = TikTokCyan
                    )
                    ChipEtiqueta(
                        texto = "⏳ A espera",
                        onClick = { viewModel.agregarAEspera("") }
                    )
                }
            }

            // Info cliente
            item {
                TarjetaTikTok(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarInicial(nombre = c.nombre)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(
                                text = c.nombre,
                                color = TikTokTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            if (c.telefono.isNotBlank()) {
                                Text(
                                    text = c.telefono,
                                    color = TikTokTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    val etiq = c.etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    if (etiq.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            etiq.forEach { ChipEtiqueta(texto = it) }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        text = "Último servicio: ${Formatos.fecha(c.fechaUltimoServicio)}",
                        color = TikTokTextSecondary,
                        fontSize = 13.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Próximo relleno: ${Formatos.fecha(c.fechaProximoRelleno)}",
                            color = TikTokCyan,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        ChipEtiqueta(
                            texto = "Cambiar",
                            onClick = {
                                fechaRellenoInput = if (c.fechaProximoRelleno != null) {
                                    val cal = Calendar.getInstance().apply { timeInMillis = c.fechaProximoRelleno!! }
                                    String.format(
                                        "%02d/%02d/%04d",
                                        cal.get(Calendar.DAY_OF_MONTH),
                                        cal.get(Calendar.MONTH) + 1,
                                        cal.get(Calendar.YEAR)
                                    )
                                } else ""
                                mostrarDialogoRelleno = true
                            },
                            colorFondo = TikTokCyan.copy(alpha = 0.2f),
                            colorTexto = TikTokCyan
                        )
                    }
                    if (c.notas.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Notas: ${c.notas}",
                            color = TikTokTextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Stats
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TarjetaTikTok(Modifier.weight(1f)) {
                        Text(
                            text = Moneda.formatear(state.totalGastado, moneda),
                            color = TikTokTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text("Total gastado", color = TikTokTextSecondary, fontSize = 12.sp)
                    }
                    TarjetaTikTok(Modifier.weight(1f)) {
                        Text(
                            text = state.cantidadServicios.toString(),
                            color = TikTokTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text("Servicios", color = TikTokTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            if (state.deudaTotal > 0) {
                item {
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Text(
                            text = Moneda.formatear(state.deudaTotal, moneda),
                            color = TikTokPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text("Deuda pendiente", color = TikTokTextSecondary, fontSize = 12.sp)
                    }
                }
            }

            // Historial
            item {
                Text(
                    text = "Historial de pagos",
                    color = TikTokTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            if (state.pagos.isEmpty()) {
                item {
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Text(
                            text = "Sin pagos registrados todavía",
                            color = TikTokTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(state.pagos, key = { it.id }) { pago ->
                    TarjetaTikTok(
                        Modifier.fillMaxWidth(),
                        onClick = { onEditarPago(pago.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = Formatos.fechaHora(pago.fechaHora),
                                    color = TikTokTextSecondary,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Método: ${pago.metodoPago}",
                                    color = TikTokTextPrimary,
                                    fontSize = 13.sp
                                )
                                if (pago.montoDeuda > 0) {
                                    Text(
                                        text = "Deuda: ${Moneda.formatear(pago.montoDeuda, moneda)}",
                                        color = TikTokPink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Text(
                                text = Moneda.formatear(pago.total, moneda),
                                color = TikTokTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (mostrarDialogoRelleno) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRelleno = false },
            title = { Text("Cambiar fecha de relleno", color = TikTokTextPrimary) },
            text = {
                Column {
                    Text("Escribe la fecha en formato DD/MM/AAAA", color = TikTokTextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fechaRellenoInput,
                        onValueChange = { fechaRellenoInput = it },
                        label = { Text("Fecha") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val partes = fechaRellenoInput.split("/")
                    if (partes.size == 3) {
                        val d = partes[0].toIntOrNull()
                        val m = partes[1].toIntOrNull()
                        val y = partes[2].toIntOrNull()
                        if (d != null && m != null && y != null) {
                            val cal = Calendar.getInstance().apply {
                                set(Calendar.DAY_OF_MONTH, d)
                                set(Calendar.MONTH, m - 1)
                                set(Calendar.YEAR, y)
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            viewModel.actualizarFechaRelleno(cal.timeInMillis)
                        }
                    }
                    mostrarDialogoRelleno = false
                }) {
                    Text("Guardar", color = TikTokPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRelleno = false }) {
                    Text("Cancelar", color = TikTokTextSecondary)
                }
            },
            containerColor = TikTokSurface
        )
    }
}