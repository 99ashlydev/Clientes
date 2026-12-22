package cu.ashlydev.clientes.ui.clientes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cu.ashlydev.clientes.ui.components.AvatarInicial
import cu.ashlydev.clientes.ui.components.Buscador
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite

@Composable
fun ClientesScreen(
    navController: NavHostController,
    viewModel: ClientesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val etiquetas = viewModel.etiquetasDisponibles()

    Scaffold(
        containerColor = TikTokBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("cliente_form") },
                containerColor = TikTokPink,
                contentColor = TikTokWhite
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nuevo cliente")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokBackground)
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Clientes",
                color = TikTokTextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Buscador(
                valor = state.busqueda,
                onValorChange = { viewModel.setBusqueda(it) }
            )
            Spacer(Modifier.height(10.dp))

            // Filtros por etiqueta
            if (etiquetas.isNotEmpty() || state.soloInactivas) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        ChipEtiqueta(
                            texto = if (state.soloInactivas) "Inactivas ✓" else "Inactivas",
                            onClick = { viewModel.toggleInactivas() },
                            colorFondo = if (state.soloInactivas) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                        )
                    }
                    items(etiquetas) { tag ->
                        val sel = state.etiquetaFiltro == tag
                        ChipEtiqueta(
                            texto = tag,
                            onClick = { viewModel.setEtiqueta(if (sel) null else tag) },
                            colorFondo = if (sel) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (state.clientes.isEmpty() && !state.cargando) {
                EstadoVacio(
                    titulo = "Sin clientes",
                    subtitulo = "Toca el botón + para agregar tu primera clienta"
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(state.clientes, key = { it.id }) { cliente ->
                        TarjetaTikTok(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { navController.navigate("cliente_detalle/${cliente.id}") }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarInicial(nombre = cliente.nombre)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = cliente.nombre,
                                        color = TikTokTextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp
                                    )
                                    if (cliente.telefono.isNotBlank()) {
                                        Text(
                                            text = cliente.telefono,
                                            color = TikTokTextSecondary,
                                            fontSize = 13.sp
                                        )
                                    }
                                    val etiq = cliente.etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    if (etiq.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            etiq.take(3).forEach { tag ->
                                                ChipEtiqueta(texto = tag)
                                            }
                                        }
                                    }
                                }
                                IconButton(onClick = { viewModel.eliminar(cliente) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Eliminar",
                                        tint = TikTokGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}