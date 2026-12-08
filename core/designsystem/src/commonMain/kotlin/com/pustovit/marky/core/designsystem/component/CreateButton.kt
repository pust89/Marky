package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.cd_new_note
import org.jetbrains.compose.resources.stringResource

@Composable
fun CreateButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String = stringResource(Res.string.cd_new_note),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val container = when {
        !enabled -> colors.disabledBg
        pressed -> colors.sagePressed
        else -> colors.sage
    }
    val content = if (enabled) colors.onSage else colors.disabledFg
    FloatingActionButton(
        onClick = { if (enabled) onClick() },
        modifier = modifier
            .size(56.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = colors.shadowFab,
                        spotColor = colors.shadowFab,
                    )
                } else {
                    Modifier.semantics { disabled() }
                },
            ),
        shape = CircleShape,
        containerColor = container,
        contentColor = content,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
        interactionSource = interactionSource,
    ) {
        Icon(
            painter = FieldIcons.Plus,
            contentDescription = contentDescription,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Preview(name = "Enabled")
@Composable
private fun CreateButtonPreview() {
    FieldPreview { CreateButton(onClick = {}) }
}

@Preview(name = "Enabled, dark")
@Composable
private fun CreateButtonDarkPreview() {
    FieldPreview(darkTheme = true) { CreateButton(onClick = {}) }
}

@Preview(name = "Pressed")
@Composable
private fun CreateButtonPressedPreview() {
    FieldPreview { CreateButton(onClick = {}, interactionSource = rememberPreviewPressed()) }
}

@Preview(name = "Pressed, dark")
@Composable
private fun CreateButtonPressedDarkPreview() {
    FieldPreview(darkTheme = true) {
        CreateButton(onClick = {}, interactionSource = rememberPreviewPressed())
    }
}

@Preview(name = "Disabled")
@Composable
private fun CreateButtonDisabledPreview() {
    FieldPreview { CreateButton(onClick = {}, enabled = false) }
}

@Preview(name = "Disabled, dark")
@Composable
private fun CreateButtonDisabledDarkPreview() {
    FieldPreview(darkTheme = true) { CreateButton(onClick = {}, enabled = false) }
}
