package cu.ashlydev.clientes.ui.deudas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Deudas", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                TarjetaTikTok(Modifier.fillMaxWidth()) {
                    Text("Total pendiente", color = TikTokTextSecondary, fontSize = 12.sp)
                    Text(
                        text = Moneda.formatear(state.totalDeuda, moneda),
                        color = TikTokPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }
            }

            if (state.deudas.isEmpty()) {
                item { EstadoVacio("Sin deudas", "¡Todo al día!") }
            } else {
                items(state.deudas, key = { it.pago.id }) { d ->
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(d.nombreCliente, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(Formatos.fechaHora(d.pago.fechaHora), color = TikTokTextSecondary, fontSize = 12.sp)
                                Text("Total: ${Moneda.formatear(d.pago.total, moneda)}", color = TikTokTextSecondary, fontSize = 12.sp)
                                Text(
                                    text = "Deuda: ${Moneda.formatear(d.pago.montoDeuda, moneda)}",
                                    color = TikTokPink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            ChipEtiqueta(
                                texto = "Marcar pagada",
                                onClick = { viewModel.marcarComoPagada(d.pago) },
                                colorFondo = TikTokCyan.copy(alpha = 0.2f),
                                colorTexto = TikTokCyan
                            )
                        }
                    }
                }
            }
        }
    }
}