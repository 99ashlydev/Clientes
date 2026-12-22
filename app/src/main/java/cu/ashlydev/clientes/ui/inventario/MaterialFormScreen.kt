package cu.ashlydev.clientes.ui.inventario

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
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary

@Composable
fun MaterialFormScreen(
    onBack: () -> Unit,
    viewModel: MaterialFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = if (state.id != null) "Editar material" else "Nuevo material",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(state.nombre, viewModel::setNombre, "Nombre *")

            Text("Unidad", color = TikTokTextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("unidad", "ml", "g", "par").forEach { u ->
                    ChipEtiqueta(
                        texto = u,
                        onClick = { viewModel.setUnidad(u) },
                        colorFondo = if (state.unidad == u) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }
            CampoTexto(
                valor = state.unidad,
                onValorChange = viewModel::setUnidad,
                etiqueta = "Otra unidad (editable)"
            )

            CampoTexto(
                valor = state.cantidadActual,
                onValorChange = viewModel::setCantidadActual,
                etiqueta = "Cantidad actual",
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = state.cantidadMinima,
                onValorChange = viewModel::setCantidadMinima,
                etiqueta = "Cantidad mínima (alerta de stock bajo)",
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = state.precioUnitario,
                onValorChange = viewModel::setPrecioUnitario,
                etiqueta = "Precio por unidad",
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = state.notas,
                onValorChange = viewModel::setNotas,
                etiqueta = "Notas (opcional)",
                multilinea = true
            )

            if (state.error != null) {
                Text(
                    text = state.error ?: "",
                    color = TikTokPink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(8.dp))
            BotonPrincipal(
                texto = if (state.guardando) "Guardando..." else "Guardar",
                onClick = { viewModel.guardar() },
                habilitado = !state.guardando && state.nombre.isNotBlank()
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}