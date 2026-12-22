package cu.ashlydev.clientes.ui.servicios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokPink

@Composable
fun ComboFormScreen(
    onBack: () -> Unit,
    viewModel: ComboFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = if (state.id != null) "Editar combo" else "Nuevo combo",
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
            CampoTexto(state.precio, viewModel::setPrecio, "Precio del combo", teclado = KeyboardType.Decimal)
            CampoTexto(state.duracionMin, viewModel::setDuracion, "Duración (min)", teclado = KeyboardType.Number)
            CampoTexto(state.serviciosIds, viewModel::setServiciosIds, "IDs de servicios (coma-separados, opcional)")

            if (state.error != null) {
                Text(state.error ?: "", color = TikTokPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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