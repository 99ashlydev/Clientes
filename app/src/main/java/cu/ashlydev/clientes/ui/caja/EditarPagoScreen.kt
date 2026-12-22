package cu.ashlydev.clientes.ui.caja

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Formatos
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda

@Composable
fun EditarPagoScreen(
    onBack: () -> Unit,
    viewModel: EditarPagoViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda = rememberMoneda()

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Editar pago", onBack = onBack)
        val p = state.pago
        if (p == null) return@Column

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(Formatos.fechaHora(p.fechaHora), color = TikTokTextSecondary, fontSize = 12.sp)
            Text("Subtotal: ${Moneda.formatear(p.subtotal, moneda)}", color = TikTokTextPrimary, fontSize = 13.sp)
            Text("Recargos: ${Moneda.formatear(p.recargos, moneda)}", color = TikTokTextPrimary, fontSize = 13.sp)
            Text("Descuento: ${Moneda.formatear(p.descuentos, moneda)}", color = TikTokTextPrimary, fontSize = 13.sp)

            CampoTexto(
                valor = state.propina,
                onValorChange = viewModel::setPropina,
                etiqueta = "Propina",
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = state.montoPagado,
                onValorChange = viewModel::setMontoPagado,
                etiqueta = "Monto pagado",
                teclado = KeyboardType.Decimal
            )

            Text("Método de pago", color = TikTokTextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("efectivo", "transferencia", "tarjeta", "mixto").forEach { m ->
                    ChipEtiqueta(
                        texto = m,
                        onClick = { viewModel.setMetodoPago(m) },
                        colorFondo = if (state.metodoPago == m) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }

            CampoTexto(
                valor = state.notas,
                onValorChange = viewModel::setNotas,
                etiqueta = "Notas",
                multilinea = true
            )

            Spacer(Modifier.height(8.dp))
            BotonPrincipal(
                texto = "Guardar cambios",
                onClick = { viewModel.guardar() }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}