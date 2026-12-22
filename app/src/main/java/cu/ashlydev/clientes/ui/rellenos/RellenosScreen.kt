package cu.ashlydev.clientes.ui.rellenos

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.data.local.entity.Cliente
import cu.ashlydev.clientes.ui.components.AvatarInicial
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

@Composable
fun RellenosScreen(
    onBack: () -> Unit,
    viewModel: RellenosViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Rellenos", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.atrasados.isNotEmpty()) {
                item {
                    Text(
                        text = "Atrasados (${state.atrasados.size})",
                        color = TikTokPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                items(state.atrasados, key = { "atras_${it.id}" }) { c ->
                    TarjetaRelleno(
                        cliente = c,
                        onWhatsApp = {
                            val mensaje = viewModel.generarMensajeRelleno(c)
                            val tel = c.telefono.replace(Regex("[^0-9+]"), "")
                            val url = if (tel.isNotEmpty())
                                "https://wa.me/$tel?text=${Uri.encode(mensaje)}"
                            else
                                "https://wa.me/?text=${Uri.encode(mensaje)}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    )
                }
            }

            if (state.estaSemana.isNotEmpty()) {
                item {
                    Text(
                        text = "Esta semana (${state.estaSemana.size})",
                        color = TikTokCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                items(state.estaSemana, key = { "sem_${it.id}" }) { c ->
                    TarjetaRelleno(
                        cliente = c,
                        onWhatsApp = {
                            val mensaje = viewModel.generarMensajeRelleno(c)
                            val tel = c.telefono.replace(Regex("[^0-9+]"), "")
                            val url = if (tel.isNotEmpty())
                                "https://wa.me/$tel?text=${Uri.encode(mensaje)}"
                            else
                                "https://wa.me/?text=${Uri.encode(mensaje)}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    )
                }
            }

            if (state.proximos.isNotEmpty()) {
                item {
                    Text(
                        text = "Próximos (${state.proximos.size})",
                        color = TikTokTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                items(state.proximos, key = { "prox_${it.id}" }) { c ->
                    TarjetaRelleno(
                        cliente = c,
                        onWhatsApp = {
                            val mensaje = viewModel.generarMensajeRelleno(c)
                            val tel = c.telefono.replace(Regex("[^0-9+]"), "")
                            val url = if (tel.isNotEmpty())
                                "https://wa.me/$tel?text=${Uri.encode(mensaje)}"
                            else
                                "https://wa.me/?text=${Uri.encode(mensaje)}"
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    )
                }
            }

            if (state.atrasados.isEmpty() && state.estaSemana.isEmpty() && state.proximos.isEmpty()) {
                item {
                    EstadoVacio(
                        "Sin rellenos pendientes",
                        "Cuando cobres a una clienta, se calculará automáticamente su próximo relleno"
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaRelleno(
    cliente: Cliente,
    onWhatsApp: () -> Unit
) {
    TarjetaTikTok(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarInicial(nombre = cliente.nombre)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = cliente.nombre,
                    color = TikTokTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Relleno: ${Formatos.fecha(cliente.fechaProximoRelleno)}",
                    color = TikTokTextSecondary,
                    fontSize = 12.sp
                )
            }
            ChipEtiqueta(
                texto = "WhatsApp",
                onClick = onWhatsApp,
                colorFondo = TikTokCyan.copy(alpha = 0.2f),
                colorTexto = TikTokCyan
            )
        }
    }
}