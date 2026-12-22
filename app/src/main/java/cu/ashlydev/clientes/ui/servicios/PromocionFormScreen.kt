package cu.ashlydev.clientes.ui.servicios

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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokGrayLight
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokWhite

@Composable
fun PromocionFormScreen(
    onBack: () -> Unit,
    viewModel: PromocionFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) {
        if (state.guardado) onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = if (state.id != null) "Editar promoción" else "Nueva promoción",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto(
                valor = state.nombre,
                onValorChange = viewModel::setNombre,
                etiqueta = "Nombre *"
            )
            CampoTexto(
                valor = state.porcentaje,
                onValorChange = viewModel::setPorcentaje,
                etiqueta = "Porcentaje de descuento (%)",
                teclado = KeyboardType.Decimal
            )
            CampoTexto(
                valor = state.montoFijo,
                onValorChange = viewModel::setMontoFijo,
                etiqueta = "O monto fijo de descuento",
                teclado = KeyboardType.Decimal
            )
            Text(
                text = "Usa porcentaje o monto fijo (si llenas los dos, se aplicará el porcentaje)",
                color = TikTokGray,
                fontSize = 12.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Activa",
                    color = TikTokTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = state.activa,
                    onCheckedChange = { viewModel.setActiva(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TikTokWhite,
                        checkedTrackColor = TikTokPink,
                        uncheckedThumbColor = TikTokGray,
                        uncheckedTrackColor = TikTokGrayLight
                    )
                )
            }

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