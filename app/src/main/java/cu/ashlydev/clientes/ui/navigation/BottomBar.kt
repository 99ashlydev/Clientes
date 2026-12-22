package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import cu.ashlydev.clientes.ui.theme.TikTokBlack
import cu.ashlydev.clientes.ui.theme.TikTokCyan
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokWhite

private fun iconFor(route: Route): ImageVector = when (route) {
    Route.Inicio -> Icons.Filled.Home
    Route.Agenda -> Icons.Filled.CalendarMonth
    Route.Clientes -> Icons.Filled.People
    Route.Servicios -> Icons.Filled.List
    Route.Caja -> Icons.Filled.Sell
    Route.Mas -> Icons.Filled.MoreHoriz
}

@Composable
fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Route.Inicio.route

    NavigationBar(
        containerColor = TikTokBlack,
        contentColor = TikTokWhite
    ) {
        bottomRoutes.forEach { route ->
            val selected = currentRoute == route.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(route.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = iconFor(route),
                        contentDescription = route.label,
                        tint = if (selected) TikTokWhite else TikTokGray
                    )
                },
                label = {
                    Text(
                        text = route.label,
                        color = if (selected) TikTokWhite else TikTokGray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TikTokWhite,
                    selectedTextColor = TikTokWhite,
                    unselectedIconColor = TikTokGray,
                    unselectedTextColor = TikTokGray,
                    indicatorColor = TikTokPink.copy(alpha = 0.15f)
                )
            )
        }
    }
}

// Botón central flotante estilo TikTok (opcional, para agregar cita rápida)
@Composable
fun TikTokAddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(TikTokPink),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Agregar",
            tint = TikTokWhite
        )
    }
}