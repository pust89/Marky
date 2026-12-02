package com.pustovit.marky.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

@Composable
internal fun FieldPreview(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    FieldTheme(darkTheme = darkTheme) {
        Box(
            modifier = Modifier
                .background(LocalFieldColors.current.bg)
                .padding(16.dp),
        ) {
            content()
        }
    }
}

@Composable
internal fun rememberPreviewPressed(): MutableInteractionSource {
    val source = remember { MutableInteractionSource() }
    LaunchedEffect(source) {
        source.emit(PressInteraction.Press(Offset.Zero))
    }
    return source
}
