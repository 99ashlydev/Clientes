package cu.ashlydev.clientes.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TikTokColorScheme = darkColorScheme(
    primary = TikTokCyan,
    onPrimary = TikTokBlack,
    secondary = TikTokPink,
    onSecondary = TikTokWhite,
    background = TikTokBlack,
    onBackground = TikTokWhite,
    surface = TikTokSurface,
    onSurface = TikTokWhite,
    surfaceVariant = TikTokSurfaceElevated,
    onSurfaceVariant = TikTokGray,
    outline = TikTokGrayDark,
    error = TikTokPink,
    onError = TikTokWhite
)

@Composable
fun ClientesTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = TikTokColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = TikTokBlack.toArgb()
            window.navigationBarColor = TikTokBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}