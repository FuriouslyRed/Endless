package io.github.furiouslyred.endelium.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import io.github.furiouslyred.endelium.core.PrefKeys

private fun darkScheme(amoled: Boolean): androidx.compose.material3.ColorScheme {
    val base = darkColorScheme(
        primary = PrimaryDark,
        onPrimary = OnPrimaryDark,
        secondary = SecondaryDark,
        onSecondary = OnSecondaryDark,
        background = SurfaceDark,
        onBackground = OnSurfaceDark,
        surface = SurfaceDark,
        onSurface = OnSurfaceDark,
        surfaceVariant = SurfaceContainerDark,
        onSurfaceVariant = OnSurfaceVariantDark,
        surfaceContainer = SurfaceContainerDark,
        surfaceContainerHigh = SurfaceContainerHighDark,
        surfaceContainerHighest = SurfaceContainerHighDark,
        surfaceContainerLow = SurfaceContainerDark,
        surfaceContainerLowest = SurfaceDark,
        outline = OutlineDark,
        error = ErrorRed,
    )
    return if (!amoled) base else base.copy(
        background = Amoled,
        surface = Amoled,
        surfaceContainerLowest = Amoled,
        surfaceContainerLow = Color(0xFF070707),
        surfaceContainer = Color(0xFF0D0D0D),
        surfaceContainerHigh = Color(0xFF141414),
        surfaceContainerHighest = Color(0xFF1A1A1A),
    )
}

private val lightScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighLight,
    outline = OutlineLight,
    error = ErrorRed,
)

@Composable
fun EndeliumTheme(
    themeMode: String,
    dynamicColor: Boolean,
    amoled: Boolean,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        PrefKeys.THEME_LIGHT -> false
        PrefKeys.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    val supportsDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val context = LocalContext.current

    val scheme = when {
        supportsDynamic && dark -> {
            val dynamic = dynamicDarkColorScheme(context)
            if (amoled) dynamic.copy(background = Amoled, surface = Amoled) else dynamic
        }
        supportsDynamic -> dynamicLightColorScheme(context)
        dark -> darkScheme(amoled)
        else -> lightScheme
    }

    MaterialTheme(colorScheme = scheme, content = content)
}
