package cu.ashlydev.clientes.ui.servicios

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Moneda
import cu.ashlydev.clientes.util.rememberMoneda

@Composable
fun VariantesScreen(
    onBack: () -> Unit,
    viewModel: VariantesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val moneda = rememberMoneda()
    var nombre by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(titulo = "Variantes", onBack = onBack)

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CampoTexto(nombre, { nombre = it }, "Nombre de la variante")
            CampoTexto(extra, { if (it.isEmpty() || it.matches(Regex("\\d*\\.?\\d*"))) extra = it }, "Precio extra", teclado = KeyboardType.Decimal)
            BotonPrincipal(
                texto = "Agregar variante",
                onClick = {
                    viewModel.agregar(nombre, extra.toDoubleOrNull() ?: 0.0)
                    nombre = ""; extra = ""
                },
                habilitado = nombre.isNotBlank()
            )
        }

        Spacer(Modifier.height(12.dp))

        if (state.variantes.isEmpty()) {
            EstadoVacio("Sin variantes", "Agrega variantes como 'Diseño sencillo', 'Diseño premium'...")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.variantes, key = { it.id }) { v ->
                    TarjetaTikTok(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(v.nombre, color = TikTokTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                Text("+ ${Moneda.formatear(v.precioExtra, moneda)}", color = TikTokTextSecondary, fontSize = 12.sp)
                            }
                            IconButton(onClick = { viewModel.eliminar(v) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = TikTokGray)
                            }
                        }
                    }
                }
            }
        }
    }
}