package cu.ashlydev.clientes.ui.agenda

import androidx.compose.foundation.background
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.ui.components.BotonPrincipal
import cu.ashlydev.clientes.ui.components.CampoTexto
import cu.ashlydev.clientes.ui.components.ChipEtiqueta
import cu.ashlydev.clientes.ui.components.PantallaHeader
import cu.ashlydev.clientes.ui.components.TarjetaTikTok
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.util.Formatos
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitaFormScreen(
    onBack: () -> Unit,
    viewModel: CitaFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.guardado) { if (state.guardado) onBack() }

    var mostrarClientes by remember { mutableStateOf(false) }
    var mostrarServicios by remember { mutableStateOf(false) }
    var horaTexto by remember { mutableStateOf(Formatos.hora(state.fechaInicio)) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        PantallaHeader(
            titulo = if (state.id != null) "Editar cita" else "Nueva cita",
            onBack = onBack
        )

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
                onClick = { mostrarClientes = !mostrarClientes }
            ) {
                val seleccionada = state.clientes.firstOrNull { it.id == state.clienteId }
                Text(
                    text = seleccionada?.nombre ?: "Toca para seleccionar",
                    color = if (seleccionada != null) TikTokTextPrimary else TikTokGray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (mostrarClientes) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.clientes.forEach { c ->
                        TarjetaTikTok(
                            Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.setCliente(c.id)
                                mostrarClientes = false
                            }
                        ) {
                            Text(c.nombre, color = TikTokTextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            }

            Text("Servicio (opcional)", color = TikTokTextSecondary, fontSize = 12.sp)
            TarjetaTikTok(
                Modifier.fillMaxWidth(),
                onClick = { mostrarServicios = !mostrarServicios }
            ) {
                val sel = state.servicios.firstOrNull { it.id == state.servicioId }
                Text(
                    text = sel?.nombre ?: "Sin servicio específico",
                    color = if (sel != null) TikTokTextPrimary else TikTokGray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (mostrarServicios) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.servicios.forEach { s ->
                        TarjetaTikTok(
                            Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.setServicio(s.id)
                                mostrarServicios = false
                            }
                        ) {
                            Text(
                                text = "${s.nombre} · ${s.duracionMin} min",
                                color = TikTokTextPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Fecha
            Text("Fecha *", color = TikTokTextSecondary, fontSize = 12.sp)
            TarjetaTikTok(
                Modifier.fillMaxWidth(),
                onClick = { mostrarDatePicker = true }
            ) {
                Text(
                    text = Formatos.fecha(state.fechaInicio),
                    color = TikTokTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Hora
            CampoTexto(
                valor = horaTexto,
                onValorChange = { v ->
                    horaTexto = v
                    val partes = v.split(":")
                    if (partes.size == 2) {
                        val h = partes[0].toIntOrNull()
                        val m = partes[1].toIntOrNull()
                        if (h != null && m != null && h in 0..23 && m in 0..59) {
                            viewModel.setHora(h, m)
                        }
                    }
                },
                etiqueta = "Hora (HH:MM)",
                teclado = KeyboardType.Number
            )

            // Duración
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60, 90, 120).forEach { min ->
                    ChipEtiqueta(
                        texto = "$min min",
                        onClick = { viewModel.setDuracion(min) },
                        colorFondo = if (state.duracionMin == min) TikTokPink.copy(alpha = 0.25f) else TikTokPink.copy(alpha = 0.1f)
                    )
                }
            }
            Text(
                text = "Duración actual: ${state.duracionMin} min",
                color = TikTokTextSecondary,
                fontSize = 12.sp
            )

            CampoTexto(
                valor = state.notas,
                onValorChange = viewModel::setNotas,
                etiqueta = "Notas",
                multilinea = true
            )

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
                texto = if (state.guardando) "Guardando..." else "Guardar cita",
                onClick = { viewModel.guardar() },
                habilitado = !state.guardando && state.clienteId != null
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (mostrarDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.fechaInicio
        )
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Conservar la hora actual, solo cambiar la fecha
                        val calActual = Calendar.getInstance().apply { timeInMillis = state.fechaInicio }
                        val calNueva = Calendar.getInstance().apply {
                            timeInMillis = millis
                            set(Calendar.HOUR_OF_DAY, calActual.get(Calendar.HOUR_OF_DAY))
                            set(Calendar.MINUTE, calActual.get(Calendar.MINUTE))
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        viewModel.setFecha(calNueva.timeInMillis)
                    }
                    mostrarDatePicker = false
                }) {
                    Text("Aceptar", color = TikTokPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) {
                    Text("Cancelar", color = TikTokTextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = TikTokSurface)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = TikTokSurface,
                    titleContentColor = TikTokTextPrimary,
                    headlineContentColor = TikTokTextPrimary,
                    weekdayContentColor = TikTokTextSecondary,
                    subheadlineContentColor = TikTokTextSecondary,
                    dayContentColor = TikTokTextPrimary,
                    selectedDayContainerColor = TikTokPink,
                    selectedDayContentColor = cu.ashlydev.clientes.ui.theme.TikTokWhite,
                    todayContentColor = TikTokPink,
                    todayDateBorderColor = TikTokPink
                )
            )
        }
    }
}