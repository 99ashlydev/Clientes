package cu.ashlydev.clientes.ui.mas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import cu.ashlydev.clientes.ui.theme.TikTokBackground
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokSurface

@Composable
fun MasScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBackground)
            .padding(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Más",
            color = TikTokTextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))

        ItemMenu(
            icono = Icons.Filled.MonetizationOn,
            titulo = "Finanzas",
            onClick = { navController.navigate("finanzas") }
        )
        ItemMenu(
            icono = Icons.Filled.Inventory,
            titulo = "Inventario",
            onClick = { navController.navigate("inventario") }
        )
        ItemMenu(
            icono = Icons.Filled.Settings,
            titulo = "Ajustes",
            onClick = { navController.navigate("ajustes") }
        )
    }
}

@Composable
private fun ItemMenu(
    icono: ImageVector,
    titulo: String,
    onClick: () -> Unit
) {
    Modifier.fillMaxWidth().padding(vertical = 4.dp).let { m ->
        androidx.compose.foundation.layout.Box(
            modifier = m
                .clip(RoundedCornerShape(14.dp))
                .background(TikTokSurface)
                .clickable { onClick() }
                .padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(icono, contentDescription = titulo, tint = TikTokTextPrimary)
                androidx.compose.foundation.layout.Spacer(Modifier.padding(start = 12.dp))
                Text(
                    text = titulo,
                    color = TikTokTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TikTokGray)
            }
        }
    }
}