package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import cu.ashlydev.clientes.ui.agenda.AgendaScreen
import cu.ashlydev.clientes.ui.agenda.CitaFormScreen
import cu.ashlydev.clientes.ui.agenda.EsperaFormScreen
import cu.ashlydev.clientes.ui.caja.CajaScreen
import cu.ashlydev.clientes.ui.clientes.ClienteDetalleScreen
import cu.ashlydev.clientes.ui.clientes.ClienteFormScreen
import cu.ashlydev.clientes.ui.clientes.ClientesScreen
import cu.ashlydev.clientes.ui.finanzas.FinanzasScreen
import cu.ashlydev.clientes.ui.finanzas.GastoFormScreen
import cu.ashlydev.clientes.ui.inventario.InventarioScreen
import cu.ashlydev.clientes.ui.inventario.MaterialFormScreen
import cu.ashlydev.clientes.ui.mas.MasScreen
import cu.ashlydev.clientes.ui.rellenos.RellenosScreen
import cu.ashlydev.clientes.ui.servicios.ComboFormScreen
import cu.ashlydev.clientes.ui.servicios.PromocionFormScreen
import cu.ashlydev.clientes.ui.servicios.RecargoFormScreen
import cu.ashlydev.clientes.ui.servicios.ServicioFormScreen
import cu.ashlydev.clientes.ui.servicios.ServiciosScreen
import cu.ashlydev.clientes.ui.servicios.VariantesScreen
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Inicio.route,
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        composable(Route.Inicio.route) { SectionScreen("Inicio") }
        composable(Route.Agenda.route) { AgendaScreen(navController) }
        composable(Route.Clientes.route) { ClientesScreen(navController) }
        composable(Route.Servicios.route) { ServiciosScreen(navController) }
        composable(Route.Caja.route) { CajaScreen() }
        composable(Route.Mas.route) { MasScreen(navController) }

        // Clientes
        composable(
            route = "cliente_form?clienteId={clienteId}",
            arguments = listOf(navArgument("clienteId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { ClienteFormScreen(onBack = { navController.popBackStack() }) }

        composable(
            route = "cliente_detalle/{clienteId}",
            arguments = listOf(navArgument("clienteId") { type = NavType.StringType })
        ) {
            ClienteDetalleScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Route.ClienteForm.editar(id)) }
            )
        }

        // Servicios
        composable(
            route = "servicio_form?servicioId={servicioId}",
            arguments = listOf(navArgument("servicioId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { ServicioFormScreen(onBack = { navController.popBackStack() }) }

        composable(
            route = "combo_form?comboId={comboId}",
            arguments = listOf(navArgument("comboId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { ComboFormScreen(onBack = { navController.popBackStack() }) }

        composable(
            route = "variantes/{servicioId}",
            arguments = listOf(navArgument("servicioId") { type = NavType.StringType })
        ) { VariantesScreen(onBack = { navController.popBackStack() }) }

        composable(
            route = "promocion_form?promoId={promoId}",
            arguments = listOf(navArgument("promoId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { PromocionFormScreen(onBack = { navController.popBackStack() }) }

        composable(
            route = "recargo_form?recargoId={recargoId}",
            arguments = listOf(navArgument("recargoId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { RecargoFormScreen(onBack = { navController.popBackStack() }) }

        // Agenda
        composable(
            route = "cita_form?citaId={citaId}&clienteId={clienteId}&fecha={fecha}",
            arguments = listOf(
                navArgument("citaId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("clienteId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("fecha") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { CitaFormScreen(onBack = { navController.popBackStack() }) }

        composable("espera_form") {
            EsperaFormScreen(onBack = { navController.popBackStack() })
        }

        composable("rellenos") {
            RellenosScreen(onBack = { navController.popBackStack() })
        }

        // Finanzas
        composable("finanzas") {
            FinanzasScreen(
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }

        composable("gasto_form") {
            GastoFormScreen(onBack = { navController.popBackStack() })
        }

        // Inventario
        composable("inventario") {
            InventarioScreen(
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "material_form?materialId={materialId}",
            arguments = listOf(navArgument("materialId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) {
            MaterialFormScreen(onBack = { navController.popBackStack() })
        }

        // Ajustes (Pack 10)
        composable("ajustes") { SectionScreen("Ajustes") }
    }
}

@Composable
private fun SectionScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxSize()) {
            Text(text = title, color = TikTokTextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(text = "Próximamente", color = TikTokTextSecondary, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}