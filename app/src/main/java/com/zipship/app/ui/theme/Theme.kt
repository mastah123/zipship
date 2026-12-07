package com.zipship.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

@Composable
fun ZipShipTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val base = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (dark) darkColorScheme() else lightColorScheme()
    }
    MaterialTheme(colorScheme = if (dark) base.deepDark() else base.crispLight(), content = content)
}

/** The wallpaper colors, with a near-black background so cards, rows and chips stand out clearly. */
private fun ColorScheme.deepDark(): ColorScheme = copy(
    background = lerp(background, Color.Black, 0.65f),
    surface = lerp(surface, Color.Black, 0.65f),
    surfaceDim = lerp(surfaceDim, Color.Black, 0.7f),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = lerp(surfaceContainerLow, Color.Black, 0.4f),
    secondaryContainer = lerp(secondaryContainer, primary, 0.25f),
    onSurfaceVariant = lerp(onSurfaceVariant, Color.White, 0.2f),
    outlineVariant = lerp(outlineVariant, primary, 0.25f),
)

/** The wallpaper colors, with a clean background, tinted surfaces and a deeper accent. */
private fun ColorScheme.crispLight(): ColorScheme = copy(
    background = lerp(background, Color.White, 0.6f),
    surface = lerp(surface, Color.White, 0.6f),
    primary = lerp(primary, Color.Black, 0.18f),
    surfaceContainerHigh = lerp(surfaceContainerHigh, primary, 0.10f),
    surfaceContainerHighest = lerp(surfaceContainerHighest, primary, 0.14f),
    secondaryContainer = lerp(secondaryContainer, primary, 0.18f),
    onSurfaceVariant = lerp(onSurfaceVariant, Color.Black, 0.3f),
    outlineVariant = lerp(outlineVariant, primary, 0.3f),
)
