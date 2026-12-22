package cu.ashlydev.clientes.ui.inicio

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
import cu.ashlydev.clientes.ui.components.AvatarInicial
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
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
fun InicioScreen(
    navController: NavHostController,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda by viewModel.moneda.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text(
                text = state.nombreNegocio,
                color = TikTokTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Resumen",
                    color = TikTokTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                ChipEtiqueta(
                    texto = "Más",
                    onClick = { navController.navigate("mas") }
                )
            }
        }

        // Ingresos del día y del mes
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaTikTok(Modifier.weight(1f)) {
                    Text(
                        text = Moneda.formatear(state.ingresosHoy, moneda),
                        color = TikTokCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text("Hoy", color = TikTokTextSecondary, fontSize = 12.sp)
                }
                TarjetaTikTok(Modifier.weight(1f)) {
                    Text(
                        text = Moneda.formatear(state.ingresosMes, moneda),
                        color = TikTokTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text("Mes", color = TikTokTextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Ganancia neta
        item {
            TarjetaTikTok(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = Moneda.formatear(state.gananciaMes, moneda),
                        color = if (state.gananciaMes >= 0) TikTokCyan else TikTokPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text("Ganancia neta del mes", color = TikTokTextSecondary, fontSize = 12.sp)
                    Text(
                        text = "Ingresos ${Moneda.formatear(state.ingresosMes, moneda)} · Gastos ${Moneda.formatear(state.gastosMes, moneda)}",
                        color = TikTokTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Alertas rápidas
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaAlerta(
                    titulo = "Rellenos",
                    valor = state.rellenosPendientes.toString(),
                    sub = if (state.rellenosAtrasados > 0) "${state.rellenosAtrasados} atrasados" else "esta semana",
                    color = if (state.rellenosAtrasados > 0) TikTokPink else TikTokCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("rellenos") }
                )
                TarjetaAlerta(
                    titulo = "Deudas",
                    valor = Moneda.formatear(state.deudasPendientes, moneda),
                    sub = "pendientes",
                    color = if (state.deudasPendientes > 0) TikTokPink else TikTokCyan,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("deudas") }
                )
            }
        }

        // Clientas activas
        item {
            TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { navController.navigate("clientes") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = state.clientasActivas.toString(),
                            color = TikTokTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text("Clientas activas", color = TikTokTextSecondary, fontSize = 12.sp)
                    }
                    ChipEtiqueta("Ver todas")
                }
            }
        }

        // Citas de hoy
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Citas de hoy (${state.citasHoy.size})",
                color = TikTokTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        if (state.citasHoy.isEmpty()) {
            item {
                TarjetaTikTok(Modifier.fillMaxWidth(), onClick = { navController.navigate("agenda") }) {
                    Text(
                        text = "Sin citas para hoy. Toca para ir a la agenda.",
                        color = TikTokTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(state.citasHoy, key = { it.cita.id }) { item ->
                TarjetaTikTok(
                    Modifier.fillMaxWidth(),
                    onClick = { navController.navigate("cita_form?citaId=${item.cita.id}") }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarInicial(nombre = item.cliente?.nombre ?: "?")
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(
                                text = item.cliente?.nombre ?: "Cliente #${item.cita.clienteId}",
                                color = TikTokTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${Formatos.hora(item.cita.fechaHoraInicio)} · ${item.cita.duracionMin} min",
                                color = TikTokTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        ChipEtiqueta(
                            texto = item.cita.estado.uppercase(),
                            colorFondo = when (item.cita.estado) {
                                "confirmada" -> TikTokCyan.copy(alpha = 0.15f)
                                "completada" -> TikTokPink.copy(alpha = 0.15f)
                                else -> TikTokGray.copy(alpha = 0.15f)
                            },
                            colorTexto = when (item.cita.estado) {
                                "confirmada" -> TikTokCyan
                                "completada" -> TikTokPink
                                else -> TikTokGray
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaAlerta(
    titulo: String,
    valor: String,
    sub: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TarjetaTikTok(modifier, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(valor, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(titulo, color = TikTokTextSecondary, fontSize = 12.sp)
            Text(sub, color = TikTokTextSecondary, fontSize = 11.sp)
        }
    }
}