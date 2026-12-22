package cu.ashlydev.clientes.ui.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import cu.ashlydev.clientes.data.local.entity.Cita
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.EstadoVacio
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokGrayLight
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite
import cu.ashlydev.clientes.util.Formatos
import java.util.Calendar

@Composable
fun AgendaScreen(
    navController: NavHostController,
    viewModel: AgendaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var modoCalendario by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = TikTokBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (modoCalendario) navController.navigate("cita_form?fecha=${state.diaSeleccionado}")
                    else navController.navigate("cita_form")
                },
                containerColor = TikTokPink,
                contentColor = TikTokWhite
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nueva cita")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TikTokBackground)
                .padding(padding)
        ) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Agenda",
                        color = TikTokTextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipEtiqueta(
                        texto = "Rellenos",
                        onClick = { navController.navigate("rellenos") },
                        colorFondo = TikTokCyan.copy(alpha = 0.2f),
                        colorTexto = TikTokCyan
                    )
                    ChipEtiqueta(
                        texto = "+ A espera",
                        onClick = { navController.navigate("espera_form") }
                    )
                    ChipEtiqueta(
                        texto = if (modoCalendario) "Calendario" else "Vista hoy",
                        onClick = { modoCalendario = !modoCalendario }
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            if (modoCalendario) {
                CalendarioMensual(
                    mesActual = state.mesActual,
                    diaSeleccionado = state.diaSeleccionado,
                    citasMes = state.citasMes,
                    onDiaClick = { viewModel.seleccionarDia(it) },
                    onMesAnterior = { viewModel.irMesAnterior() },
                    onMesSiguiente = { viewModel.irMesSiguiente() },
                    onHoy = { viewModel.irHoy() }
                )
            }

            val tituloDia = if (Formatos.inicioDelDia(System.currentTimeMillis()) == state.diaSeleccionado)
                "Hoy · ${Formatos.fecha(state.diaSeleccionado)}"
            else Formatos.fecha(state.diaSeleccionado)

            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(10.dp))
                Text(tituloDia, color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(6.dp))
            }

            if (state.citasHoy.isEmpty()) {
                EstadoVacio("Sin citas", "Toca + para agendar una cita")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.citasHoy, key = { it.cita.id }) { item ->
                        TarjetaCita(
                            item = item,
                            onEditar = { navController.navigate("cita_form?citaId=${item.cita.id}") },
                            onCambiarEstado = { estado -> viewModel.actualizarEstado(item.cita, estado) },
                            onEliminar = { viewModel.eliminarCita(item.cita) },
                            onCobrar = {
                                val cid = item.cita.clienteId
                                val sid = item.cita.servicioId
                                val url = buildString {
                                    append("caja?clienteId=$cid")
                                    if (sid != null) append("&servicioId=$sid")
                                }
                                navController.navigate(url)
                            }
                        )
                    }
                }
            }

            if (state.espera.isNotEmpty()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(TikTokSurface)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Lista de espera (${state.espera.size})",
                        color = TikTokTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.espera, key = { it.id }) { e ->
                            val cliente = state.clientes.firstOrNull { it.id == e.clienteId }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = cliente?.nombre ?: "Cliente #${e.clienteId}",
                                        color = TikTokTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (e.notas.isNotBlank()) {
                                        Text(e.notas, color = TikTokTextSecondary, fontSize = 11.sp)
                                    }
                                }
                                ChipEtiqueta(
                                    texto = "Agendar",
                                    onClick = {
                                        viewModel.pasarDeEsperaAFormulario(e) { clienteId ->
                                            navController.navigate("cita_form?clienteId=$clienteId")
                                        }
                                    },
                                    colorFondo = TikTokCyan.copy(alpha = 0.2f),
                                    colorTexto = TikTokCyan
                                )
                                Spacer(Modifier.width(6.dp))
                                ChipEtiqueta(
                                    texto = "Quitar",
                                    onClick = { viewModel.eliminarEspera(e) },
                                    colorFondo = TikTokGrayLight,
                                    colorTexto = TikTokGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarioMensual(
    mesActual: Long,
    diaSeleccionado: Long,
    citasMes: List<Cita>,
    onDiaClick: (Long) -> Unit,
    onMesAnterior: () -> Unit,
    onMesSiguiente: () -> Unit,
    onHoy: () -> Unit
) {
    val cal = Calendar.getInstance().apply { timeInMillis = mesActual }
    val nombreMes = String.format("%tB %tY", cal, cal)
    val diasConCitas = citasMes.map { Formatos.inicioDelDia(it.fechaHoraInicio) }.toSet()
    val primerDia = Calendar.getInstance().apply {
        timeInMillis = mesActual
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val diasEnMes = primerDia.getActualMaximum(Calendar.DAY_OF_MONTH)
    val diaSemanaInicio = primerDia.get(Calendar.DAY_OF_WEEK) - 1
    val hoy = Formatos.inicioDelDia(System.currentTimeMillis())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(TikTokSurface)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMesAnterior) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Mes anterior", tint = TikTokTextPrimary)
            }
            Text(
                text = nombreMes.replaceFirstChar { it.uppercase() },
                color = TikTokTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onMesSiguiente) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Mes siguiente", tint = TikTokTextPrimary)
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("D", "L", "M", "X", "J", "V", "S").forEach { d ->
                Text(
                    text = d,
                    color = TikTokTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        val totalCeldas = diaSemanaInicio + diasEnMes
        val filas = (totalCeldas + 6) / 7
        for (f in 0 until filas) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    val idx = f * 7 + c
                    val dia = idx - diaSemanaInicio + 1
                    if (dia in 1..diasEnMes) {
                        val calDia = Calendar.getInstance().apply {
                            timeInMillis = mesActual
                            set(Calendar.DAY_OF_MONTH, dia)
                        }
                        val ts = Formatos.inicioDelDia(calDia.timeInMillis)
                        val esHoy = ts == hoy
                        val esSel = ts == diaSeleccionado
                        val tieneCitas = diasConCitas.contains(ts)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        esSel -> TikTokPink
                                        esHoy -> TikTokGrayLight
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onDiaClick(ts) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dia.toString(),
                                    color = if (esSel) TikTokWhite else TikTokTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (esSel || esHoy) FontWeight.Bold else FontWeight.Normal
                                )
                                if (tieneCitas) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (esSel) TikTokWhite else TikTokCyan)
                                    )
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f).height(40.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            ChipEtiqueta(texto = "Hoy", onClick = onHoy)
        }
    }
}

@Composable
private fun TarjetaCita(
    item: CitaConCliente,
    onEditar: () -> Unit,
    onCambiarEstado: (String) -> Unit,
    onEliminar: () -> Unit,
    onCobrar: () -> Unit
) {
    val c = item.cita
    val colorEstado = when (c.estado) {
        "confirmada" -> TikTokCyan
        "completada" -> TikTokPink
        "cancelada" -> TikTokGray
        else -> TikTokGray
    }
    TarjetaTikTok(Modifier.fillMaxWidth(), onClick = onEditar) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(item.cliente?.nombre ?: "Cliente #${c.clienteId}", color = TikTokTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${Formatos.hora(c.fechaHoraInicio)} · ${c.duracionMin} min", color = TikTokTextSecondary, fontSize = 13.sp)
                    if (c.notas.isNotBlank()) Text(c.notas, color = TikTokTextSecondary, fontSize = 12.sp)
                }
                ChipEtiqueta(
                    texto = c.estado.uppercase(),
                    colorFondo = colorEstado.copy(alpha = 0.15f),
                    colorTexto = colorEstado
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (c.estado == "pendiente") {
                    ChipEtiqueta("Confirmar", onClick = { onCambiarEstado("confirmada") })
                }
                if (c.estado == "confirmada") {
                    ChipEtiqueta("Completar", onClick = { onCambiarEstado("completada") })
                }
                if (c.estado != "cancelada" && c.estado != "completada") {
                    ChipEtiqueta(
                        texto = "Cobrar",
                        onClick = onCobrar,
                        colorFondo = TikTokCyan.copy(alpha = 0.2f),
                        colorTexto = TikTokCyan
                    )
                }
                if (c.estado != "cancelada" && c.estado != "completada") {
                    ChipEtiqueta(
                        texto = "Cancelar",
                        onClick = { onCambiarEstado("cancelada") },
                        colorFondo = TikTokGrayLight,
                        colorTexto = TikTokGray
                    )
                }
                ChipEtiqueta(
                    texto = "Eliminar",
                    onClick = onEliminar,
                    colorFondo = TikTokGrayLight,
                    colorTexto = TikTokGray
                )
            }
        }
    }
}