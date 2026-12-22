package cu.ashlydev.clientes.ui.ajustes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary

@Composable
fun AjustesScreen(
    onBack: () -> Unit,
    viewModel: AjustesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Ajustes", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Nombre del negocio
            Text("Nombre del negocio", color = TikTokTextSecondary, fontSize = 12.sp)
            CampoTexto(
                valor = state.nombreNegocio,
                onValorChange = viewModel::setNombreNegocio,
                etiqueta = "Nombre del negocio"
            )

            // Moneda
            Text("Moneda", color = TikTokTextSecondary, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("USD" to "USD $", "CUP" to "CUP").forEach { (k, l) ->
                    ChipEtiqueta(
                        texto = l,
                        onClick = { viewModel.setMoneda(k) },
                        colorFondo = if (state.moneda == k) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }

            // Días de relleno por defecto
            Text("Días de relleno por defecto", color = TikTokTextSecondary, fontSize = 12.sp)
            CampoTexto(
                valor = state.diasRellenoDefecto,
                onValorChange = viewModel::setDiasRellenoDefecto,
                etiqueta = "Días (ej: 21)",
                teclado = KeyboardType.Number
            )
            Text(
                text = "Se usa para clientas nuevas. Cada clienta puede tener sus propios días configurados.",
                color = TikTokTextSecondary,
                fontSize = 11.sp
            )

            // Plantilla WhatsApp
            Text("Plantilla de mensaje de WhatsApp", color = TikTokTextSecondary, fontSize = 12.sp)
            CampoTexto(
                valor = state.plantillaWhatsApp,
                onValorChange = viewModel::setPlantillaWhatsApp,
                etiqueta = "Mensaje de relleno",
                multilinea = true,
                maxLineas = 5
            )
            Text(
                text = "Variables disponibles: {nombre}, {fecha}, {negocio}",
                color = TikTokCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(4.dp))
            BotonPrincipal(
                texto = if (state.guardando) "Guardando..." else "Guardar ajustes",
                onClick = { viewModel.guardar() },
                habilitado = !state.guardando
            )

            if (state.guardado) {
                Text(
                    text = "✓ Ajustes guardados",
                    color = TikTokCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            // Permiso de notificaciones
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val tienePermiso = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                Text("Notificaciones", color = TikTokTextSecondary, fontSize = 12.sp)
                if (tienePermiso) {
                    Text("✓ Permiso concedido", color = TikTokCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    BotonPrincipal(
                        texto = "Conceder permiso de notificaciones",
                        onClick = {
                            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        color = TikTokPink
                    )
                }
                Text(
                    text = "Necesario para recibir recordatorios de citas (24h antes) y alertas de rellenos.",
                    color = TikTokTextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}