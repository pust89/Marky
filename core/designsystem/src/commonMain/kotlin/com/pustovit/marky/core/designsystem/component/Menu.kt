package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed

@Composable
fun Menu(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalFieldColors.current
    Surface(
        modifier = modifier
            .width(232.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = colors.shadowMenu,
                spotColor = colors.shadowMenu,
            ),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.cardLine),
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(6.dp), content = content)
    }
}

@Composable
fun MenuItem(
    label: String,
    icon: Painter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val labelColor = when {
        !enabled -> colors.disabledFg
        danger -> colors.danger
        else -> colors.ink
    }
    DropdownMenuItem(
        text = { Text(text = label, style = FieldTypography.button) },
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed && enabled) colors.sageSoft else Color.Transparent)
            .heightIn(min = 44.dp),
        leadingIcon = {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        },
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = labelColor,
            leadingIconColor = labelColor,
            disabledTextColor = colors.disabledFg,
            disabledLeadingIconColor = colors.disabledFg,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        interactionSource = interactionSource,
    )
}

@Composable
private fun SampleMenu(pressed: Boolean = false, pinned: Boolean = false, enabled: Boolean = true) {
    Menu {
        MenuItem(
            label = if (pinned) "Unpin" else "Pin",
            icon = FieldIcons.Pin,
            onClick = {},
            enabled = enabled,
            interactionSource = if (pressed) rememberPreviewPressed() else remember { MutableInteractionSource() },
        )
        MenuItem(label = "Export", icon = FieldIcons.Export, onClick = {}, enabled = enabled)
        MenuItem(label = "Delete", icon = FieldIcons.Delete, onClick = {}, danger = true, enabled = enabled)
    }
}

@Preview(name = "Enabled")
@Composable
private fun MenuPreview() {
    FieldPreview { SampleMenu() }
}

@Preview(name = "Enabled, dark")
@Composable
private fun MenuDarkPreview() {
    FieldPreview(darkTheme = true) { SampleMenu() }
}

@Preview(name = "Pressed")
@Composable
private fun MenuPressedPreview() {
    FieldPreview { SampleMenu(pressed = true) }
}

@Preview(name = "Pressed, dark")
@Composable
private fun MenuPressedDarkPreview() {
    FieldPreview(darkTheme = true) { SampleMenu(pressed = true) }
}

@Preview(name = "Pinned")
@Composable
private fun MenuPinnedPreview() {
    FieldPreview { SampleMenu(pinned = true) }
}

@Preview(name = "Pinned, dark")
@Composable
private fun MenuPinnedDarkPreview() {
    FieldPreview(darkTheme = true) { SampleMenu(pinned = true) }
}

@Preview(name = "Danger")
@Composable
private fun MenuDangerPreview() {
    FieldPreview {
        MenuItem(label = "Delete", icon = FieldIcons.Delete, onClick = {}, danger = true)
    }
}

@Preview(name = "Danger, dark")
@Composable
private fun MenuDangerDarkPreview() {
    FieldPreview(darkTheme = true) {
        MenuItem(label = "Delete", icon = FieldIcons.Delete, onClick = {}, danger = true)
    }
}

@Preview(name = "Disabled")
@Composable
private fun MenuDisabledPreview() {
    FieldPreview { SampleMenu(enabled = false) }
}

@Preview(name = "Disabled, dark")
@Composable
private fun MenuDisabledDarkPreview() {
    FieldPreview(darkTheme = true) { SampleMenu(enabled = false) }
}
