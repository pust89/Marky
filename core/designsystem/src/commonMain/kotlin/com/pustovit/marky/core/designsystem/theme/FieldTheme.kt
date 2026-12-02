package com.pustovit.marky.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun FieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) FieldColors.Dark else FieldColors.Light
    val colorScheme = colors.toColorScheme(darkTheme)

    CompositionLocalProvider(LocalFieldColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(fontFamily = FieldFonts.sans),
            content = content,
        )
    }
}

private fun FieldColors.toColorScheme(darkTheme: Boolean): ColorScheme {
    val scheme = if (darkTheme) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }
    return scheme.copy(
        primary = sage,
        onPrimary = onSage,
        primaryContainer = sage,
        onPrimaryContainer = onSage,
        secondary = sageText,
        onSecondary = bg,
        secondaryContainer = sageSoft,
        onSecondaryContainer = sageText,
        error = dangerFill,
        onError = onDanger,
        errorContainer = dangerFill,
        onErrorContainer = onDanger,
        background = bg,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfacePressed,
        onSurfaceVariant = ink2,
        outline = line,
        outlineVariant = line,
        scrim = scrim,
        inverseSurface = snackBg,
        inverseOnSurface = snackFg,
        surfaceTint = sage,
    )
}
