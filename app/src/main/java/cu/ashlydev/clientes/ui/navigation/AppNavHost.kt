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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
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
        composable(Route.Agenda.route) { SectionScreen("Agenda") }
        composable(Route.Clientes.route) { SectionScreen("Clientes") }
        composable(Route.Servicios.route) { SectionScreen("Servicios") }
        composable(Route.Caja.route) { SectionScreen("Caja") }
        composable(Route.Mas.route) { SectionScreen("Más") }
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
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = title,
                color = TikTokTextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Próximamente",
                color = TikTokTextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}