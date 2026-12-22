package cu.ashlydev.clientes.ui.finanzas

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
fun GastoFormScreen(
    onBack: () -> Unit,
    viewModel: GastoFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = if (state.id != null) "Editar gasto" else "Nuevo gasto",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(state.concepto, viewModel::setConcepto, "Concepto *")
            CampoTexto(state.monto, viewModel::setMonto, "Monto", teclado = KeyboardType.Decimal)
            CampoTexto(state.notas, viewModel::setNotas, "Notas (opcional)", multilinea = true)

            if (state.error != null) {
                Text(state.error ?: "", color = TikTokPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.dp))
            BotonPrincipal(
                texto = if (state.guardando) "Guardando..." else "Guardar",
                onClick = { viewModel.guardar() },
                habilitado = !state.guardando && state.concepto.isNotBlank()
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}