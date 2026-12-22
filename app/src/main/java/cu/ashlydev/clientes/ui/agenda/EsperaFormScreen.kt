package cu.ashlydev.clientes.ui.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary

@Composable
fun EsperaFormScreen(
    onBack: () -> Unit,
    viewModel: EsperaFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var mostrar by remember { mutableStateOf(false) }

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Agregar a espera", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Clienta *", color = TikTokTextSecondary, fontSize = 12.sp)
            TarjetaTikTok(
                Modifier.fillMaxWidth(),
                onClick = { mostrar = !mostrar }
            ) {
                val sel = state.clientes.firstOrNull { it.id == state.clienteId }
                Text(
                    text = sel?.nombre ?: "Toca para seleccionar",
                    color = if (sel != null) TikTokTextPrimary else TikTokGray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (mostrar) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.clientes.forEach { c ->
                        TarjetaTikTok(
                            Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.setCliente(c.id)
                                mostrar = false
                            }
                        ) {
                            Text(c.nombre, color = TikTokTextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            }

            CampoTexto(
                valor = state.notas,
                onValorChange = viewModel::setNotas,
                etiqueta = "Notas (opcional)",
                multilinea = true
            )

            if (state.error != null) {
                Text(state.error ?: "", color = TikTokPink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.dp))
            BotonPrincipal(
                texto = "Agregar a la lista",
                onClick = { viewModel.guardar() },
                habilitado = state.clienteId != null
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}