package cu.ashlydev.clientes.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TikTokLightColorScheme = lightColorScheme(
    primary = TikTokPink,
    onPrimary = TikTokWhite,
    secondary = TikTokCyan,
    onSecondary = TikTokBlack,
    background = TikTokBackground,
    onBackground = TikTokTextPrimary,
    surface = TikTokSurface,
    onSurface = TikTokTextPrimary,
    surfaceVariant = TikTokBackground,
    onSurfaceVariant = TikTokTextSecondary,
    outline = TikTokGrayLight,
    error = TikTokPink,
    onError = TikTokWhite
)

@Composable
fun ClientesTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = TikTokLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = TikTokBackground.toArgb()
            window.navigationBarColor = TikTokSurface.toArgb()
            // Barras con iconos oscuros (porque el fondo ahora es claro)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}