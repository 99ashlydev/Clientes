package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokWhite

private fun iconFor(route: Route): ImageVector = when (route) {
    Route.Inicio -> Icons.Filled.Home
    Route.Agenda -> Icons.Filled.CalendarMonth
    Route.Clientes -> Icons.Filled.People
    Route.Servicios -> Icons.Outlined.Category
    Route.Caja -> Icons.Outlined.AccountBalanceWallet
    Route.Mas -> Icons.Filled.MoreHoriz
    else -> Icons.Filled.Home
}

@Composable
fun BottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Route.Inicio.route

    NavigationBar(
        containerColor = TikTokSurface,
        contentColor = TikTokTextPrimary
    ) {
        bottomRoutes.forEach { route ->
            val selected = currentRoute == route.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    // SIEMPRE navega al inicio de la sección (aunque ya estés en ella)
                    navController.navigate(route.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = iconFor(route),
                        contentDescription = route.label,
                        tint = if (selected) TikTokTextPrimary else TikTokGray
                    )
                },
                label = null,
                alwaysShowLabel = false,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TikTokTextPrimary,
                    unselectedIconColor = TikTokGray,
                    indicatorColor = TikTokGray.copy(alpha = 0.15f)
                )
            )
        }
    }
}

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