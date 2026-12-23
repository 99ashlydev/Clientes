package cu.ashlydev.clientes.ui.servicios

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda

@Composable
fun ComboFormScreen(
    onBack: () -> Unit,
    viewModel: ComboFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda = rememberMoneda()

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

            Text("Servicios incluidos (opcional)", color = TikTokTextSecondary, fontSize = 12.sp)
            if (state.serviciosDisponibles.isEmpty()) {
                Text("No hay servicios activos", color = TikTokTextSecondary, fontSize = 13.sp)
            } else {
                state.serviciosDisponibles.forEach { s ->
                    val seleccionado = state.seleccionados.contains(s.id)
                    TarjetaTikTok(
                        Modifier.fillMaxWidth(),
                        onClick = { viewModel.toggleServicio(s.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (seleccionado) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (seleccionado) TikTokCyan else TikTokTextSecondary
                            )
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(s.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${Moneda.formatear(s.precioBase, moneda)} · ${s.duracionMin} min", color = TikTokTextSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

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