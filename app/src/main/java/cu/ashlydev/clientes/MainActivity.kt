package cu.ashlydev.clientes

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cu.ashlydev.clientes.ui.navigation.AppNavHost
import cu.ashlydev.clientes.ui.navigation.BottomBar
import cu.ashlydev.clientes.ui.navigation.Route
import cu.ashlydev.clientes.ui.theme.ClientesTheme
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClientesTheme {
                ClientesAppRoot()
            }
        }
    }
}

@Composable
fun ClientesAppRoot() {
    val navController = rememberNavController()
    val context = LocalContext.current
    var mostrarModalCrear by remember { mutableStateOf(false) }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permisoLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { }
        LaunchedEffect(Unit) {
            val tiene = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!tiene) {
                permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val rutasConBottomBar = listOf(
        Route.Inicio.route,
        Route.Agenda.route,
        Route.Clientes.route,
        Route.Servicios.route
    )
    val esSeccionPrincipal = currentRoute != null && rutasConBottomBar.contains(currentRoute)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        // Contenido
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AppNavHost(navController)
        }

        // Barra inferior fija (4 items)
        if (esSeccionPrincipal) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TikTokSurface)
                    .navigationBarsPadding()
            ) {
                BottomBar(navController)

                // Botón negro central como overlay, encima de la barra
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 0.dp)
                ) {
                    FloatingActionButton(
                        onClick = { mostrarModalCrear = true },
                        containerColor = androidx.compose.ui.graphics.Color.Black,
                        contentColor = androidx.compose.ui.graphics.Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Crear",
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }
                }
            }
        }
    }

    // FABs de secciones (Agenda, Clientes, Servicios)
    Box(modifier = Modifier.fillMaxSize()) {
        when (currentRoute) {
            Route.Agenda.route -> {
                FloatingActionButton(
                    onClick = { navController.navigate("cita_form") },
                    containerColor = TikTokPink,
                    contentColor = TikTokWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 100.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nueva cita")
                }
            }
            Route.Clientes.route -> {
                FloatingActionButton(
                    onClick = { navController.navigate("cliente_form") },
                    containerColor = TikTokPink,
                    contentColor = TikTokWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 100.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nuevo cliente")
                }
            }
            Route.Servicios.route -> {
                FloatingActionButton(
                    onClick = { navController.navigate("servicio_form") },
                    containerColor = TikTokPink,
                    contentColor = TikTokWhite,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 100.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nuevo servicio")
                }
            }
        }
    }

    if (mostrarModalCrear) {
        ModalCrear(
            onDismiss = { mostrarModalCrear = false },
            onNuevaClienta = {
                mostrarModalCrear = false
                navController.navigate("cliente_form") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                }
            },
            onNuevaCita = {
                mostrarModalCrear = false
                navController.navigate("cita_form") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                }
            },
            onNuevaDeuda = {
                mostrarModalCrear = false
                navController.navigate("deudas") {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                }
            }
        )
    }
}

@Composable
private fun ModalCrear(
    onDismiss: () -> Unit,
    onNuevaClienta: () -> Unit,
    onNuevaCita: () -> Unit,
    onNuevaDeuda: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Qué quieres crear?", color = TikTokTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OpcionCrear(Icons.Outlined.PersonAdd, "Nueva clienta", onNuevaClienta)
                OpcionCrear(Icons.Outlined.CalendarMonth, "Nueva cita", onNuevaCita)
                OpcionCrear(Icons.Outlined.MoneyOff, "Nueva deuda", onNuevaDeuda)
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = TikTokTextSecondary)
            }
        },
        containerColor = TikTokSurface
    )
}

@Composable
private fun OpcionCrear(
    icono: ImageVector,
    titulo: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = titulo,
            tint = TikTokTextPrimary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.size(12.dp))
        Text(
            text = titulo,
            color = TikTokTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}