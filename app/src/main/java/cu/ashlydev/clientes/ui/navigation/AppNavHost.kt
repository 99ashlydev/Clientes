package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import cu.ashlydev.clientes.ui.agenda.AgendaScreen
import cu.ashlydev.clientes.ui.agenda.CitaFormScreen
import cu.ashlydev.clientes.ui.agenda.EsperaFormScreen
import cu.ashlydev.clientes.ui.ajustes.AjustesScreen
import cu.ashlydev.clientes.ui.caja.CajaScreen
import cu.ashlydev.clientes.ui.caja.EditarPagoScreen
import cu.ashlydev.clientes.ui.clientes.ClienteDetalleScreen
import cu.ashlydev.clientes.ui.clientes.ClienteFormScreen
import cu.ashlydev.clientes.ui.clientes.ClientesScreen
import cu.ashlydev.clientes.ui.deudas.DeudasScreen
import cu.ashlydev.clientes.ui.finanzas.FinanzasScreen
import cu.ashlydev.clientes.ui.finanzas.GastoFormScreen
import cu.ashlydev.clientes.ui.inicio.InicioScreen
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

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Inicio.route,
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
    ) {
        composable(Route.Inicio.route) { InicioScreen(navController) }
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
                onEdit = { cid -> navController.navigate(Route.ClienteForm.editar(cid)) },
                onCobrar = { navController.navigate(Route.Caja.route) },
                onNuevaCita = { cid -> navController.navigate("cita_form?clienteId=$cid") },
                onEditarPago = { pid -> navController.navigate(Route.EditarPago.forId(pid)) }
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

        composable("espera_form") { EsperaFormScreen(onBack = { navController.popBackStack() }) }
        composable("rellenos") { RellenosScreen(onBack = { navController.popBackStack() }) }

        // Finanzas
        composable("finanzas") { FinanzasScreen(navController, onBack = { navController.popBackStack() }) }
        composable(
            route = "gasto_form?gastoId={gastoId}",
            arguments = listOf(navArgument("gastoId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { GastoFormScreen(onBack = { navController.popBackStack() }) }

        // Inventario
        composable("inventario") { InventarioScreen(navController, onBack = { navController.popBackStack() }) }
        composable(
            route = "material_form?materialId={materialId}",
            arguments = listOf(navArgument("materialId") {
                type = NavType.StringType; nullable = true; defaultValue = null
            })
        ) { MaterialFormScreen(onBack = { navController.popBackStack() }) }

        // Deudas
        composable("deudas") { DeudasScreen(onBack = { navController.popBackStack() }) }

        // Editar pago
        composable(
            route = "editar_pago/{pagoId}",
            arguments = listOf(navArgument("pagoId") { type = NavType.StringType })
        ) { EditarPagoScreen(onBack = { navController.popBackStack() }) }

        // Ajustes
        composable("ajustes") { AjustesScreen(onBack = { navController.popBackStack() }) }
    }
}