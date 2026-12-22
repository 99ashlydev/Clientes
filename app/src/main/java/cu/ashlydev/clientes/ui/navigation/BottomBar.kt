package cu.ashlydev.clientes.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary

private fun iconFor(route: Route): ImageVector = when (route) {
    Route.Inicio -> Icons.Filled.Home
    Route.Agenda -> Icons.Filled.CalendarMonth
    Route.Clientes -> Icons.Filled.People
    Route.Servicios -> Icons.Outlined.Category
    else -> Icons.Filled.Home
}

@Composable
fun BottomBar(
    navController: NavHostController,
    onCentralClick: () -> Unit
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Route.Inicio.route

    NavigationBar(
        containerColor = TikTokSurface,
        contentColor = TikTokTextPrimary
    ) {
        // Primeros 2 items
        bottomRoutes.take(2).forEach { route ->
            BarraItem(route, currentRoute, navController, iconFor(route))
        }

        // Botón central negro (estilo TikTok)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = onCentralClick,
                containerColor = Color.Black,
                contentColor = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Crear",
                    tint = Color.White
                )
            }
        }

        // Últimos 2 items
        bottomRoutes.drop(2).forEach { route ->
            BarraItem(route, currentRoute, navController, iconFor(route))
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BarraItem(
    route: Route,
    currentRoute: String?,
    navController: NavHostController,
    icon: ImageVector
) {
    val selected = currentRoute == route.route
    NavigationBarItem(
        selected = selected,
        onClick = {
            navController.navigate(route.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = {
            Icon(
                imageVector = icon,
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