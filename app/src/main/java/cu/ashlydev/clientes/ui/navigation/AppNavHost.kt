package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cu.ashlydev.clientes.ui.theme.TikTokBlack
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokWhite

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Inicio.route,
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBlack)
    ) {
        composable(Route.Inicio.route) { PlaceholderScreen("Inicio") }
        composable(Route.Agenda.route) { PlaceholderScreen("Agenda") }
        composable(Route.Clientes.route) { PlaceholderScreen("Clientes") }
        composable(Route.Servicios.route) { PlaceholderScreen("Servicios") }
        composable(Route.Caja.route) { PlaceholderScreen("Caja") }
        composable(Route.Mas.route) { PlaceholderScreen("Más") }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = TikTokWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Próximamente",
                color = TikTokCyan,
                fontSize = 14.sp
            )
        }
    }
}