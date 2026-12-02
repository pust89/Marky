package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButton as MaterialIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed

@Composable
fun IconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    MaterialIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = CircleShape,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (pressed && enabled) colors.sageSoft else Color.Transparent,
            contentColor = colors.ink,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = colors.disabledFg,
        ),
        interactionSource = interactionSource,
    ) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Preview(name = "Enabled")
@Composable
private fun IconButtonPreview() {
    FieldPreview { IconButton(FieldIcons.Search, "Search", onClick = {}) }
}

@Preview(name = "Enabled, dark")
@Composable
private fun IconButtonDarkPreview() {
    FieldPreview(darkTheme = true) { IconButton(FieldIcons.Search, "Search", onClick = {}) }
}

@Preview(name = "Pressed")
@Composable
private fun IconButtonPressedPreview() {
    FieldPreview {
        IconButton(FieldIcons.Search, "Search", onClick = {}, interactionSource = rememberPreviewPressed())
    }
}

@Preview(name = "Pressed, dark")
@Composable
private fun IconButtonPressedDarkPreview() {
    FieldPreview(darkTheme = true) {
        IconButton(FieldIcons.Search, "Search", onClick = {}, interactionSource = rememberPreviewPressed())
    }
}

@Preview(name = "Disabled")
@Composable
private fun IconButtonDisabledPreview() {
    FieldPreview { IconButton(FieldIcons.Search, "Search", onClick = {}, enabled = false) }
}

@Preview(name = "Disabled, dark")
@Composable
private fun IconButtonDisabledDarkPreview() {
    FieldPreview(darkTheme = true) {
        IconButton(FieldIcons.Search, "Search", onClick = {}, enabled = false)
    }
}
