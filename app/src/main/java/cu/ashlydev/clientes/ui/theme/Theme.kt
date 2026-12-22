package cu.ashlydev.clientes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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
    MaterialTheme(
        colorScheme = TikTokLightColorScheme,
        typography = AppTypography,
        content = content
    )
}