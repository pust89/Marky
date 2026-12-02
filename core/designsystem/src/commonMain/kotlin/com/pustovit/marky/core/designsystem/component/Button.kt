package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

enum class ButtonStyle {
    Secondary,
    Danger,
}

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Secondary,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val containerColor = when (style) {
        ButtonStyle.Secondary -> if (pressed) colors.sageSoftPressed else colors.sageSoft
        ButtonStyle.Danger -> if (pressed) colors.dangerPressed else colors.dangerFill
    }
    val contentColor = when (style) {
        ButtonStyle.Secondary -> colors.sageText
        ButtonStyle.Danger -> colors.onDanger
    }

    MaterialButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = colors.disabledBg,
            disabledContentColor = colors.disabledFg,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        interactionSource = interactionSource,
    ) {
        Text(text = text, style = FieldTypography.button)
    }
}

@Preview(name = "Secondary")
@Composable
private fun ButtonSecondaryPreview() {
    ButtonPreview(style = ButtonStyle.Secondary)
}

@Preview(name = "Secondary, dark")
@Composable
private fun ButtonSecondaryDarkPreview() {
    ButtonPreview(style = ButtonStyle.Secondary, darkTheme = true)
}

@Preview(name = "Secondary, disabled")
@Composable
private fun ButtonSecondaryDisabledPreview() {
    ButtonPreview(style = ButtonStyle.Secondary, enabled = false)
}

@Preview(name = "Secondary, disabled, dark")
@Composable
private fun ButtonSecondaryDisabledDarkPreview() {
    ButtonPreview(style = ButtonStyle.Secondary, enabled = false, darkTheme = true)
}

@Preview(name = "Secondary, pressed")
@Composable
private fun ButtonSecondaryPressedPreview() {
    ButtonPreview(style = ButtonStyle.Secondary, pressed = true)
}

@Preview(name = "Secondary, pressed, dark")
@Composable
private fun ButtonSecondaryPressedDarkPreview() {
    ButtonPreview(style = ButtonStyle.Secondary, pressed = true, darkTheme = true)
}

@Preview(name = "Danger")
@Composable
private fun ButtonDangerPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete")
}

@Preview(name = "Danger, dark")
@Composable
private fun ButtonDangerDarkPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete", darkTheme = true)
}

@Preview(name = "Danger, disabled")
@Composable
private fun ButtonDangerDisabledPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete", enabled = false)
}

@Preview(name = "Danger, disabled, dark")
@Composable
private fun ButtonDangerDisabledDarkPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete", enabled = false, darkTheme = true)
}

@Preview(name = "Danger, pressed")
@Composable
private fun ButtonDangerPressedPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete", pressed = true)
}

@Preview(name = "Danger, pressed, dark")
@Composable
private fun ButtonDangerPressedDarkPreview() {
    ButtonPreview(style = ButtonStyle.Danger, text = "Delete", pressed = true, darkTheme = true)
}

@Preview(name = "Long label")
@Composable
private fun ButtonLongLabelPreview() {
    ButtonPreview(text = "Delete this note and everything in it")
}

@Preview(name = "Font scale 2x")
@Composable
private fun ButtonLargeFontPreview() {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density = density.density, fontScale = 2f),
    ) {
        ButtonPreview()
    }
}

@Composable
private fun ButtonPreview(
    text: String = "Cancel",
    style: ButtonStyle = ButtonStyle.Secondary,
    enabled: Boolean = true,
    pressed: Boolean = false,
    darkTheme: Boolean = false,
) {
    FieldTheme(darkTheme = darkTheme) {
        val interactionSource = remember { MutableInteractionSource() }
        if (pressed) {
            LaunchedEffect(interactionSource) {
                interactionSource.emit(PressInteraction.Press(Offset.Zero))
            }
        }
        Box(
            modifier = Modifier
                .background(LocalFieldColors.current.bg)
                .padding(16.dp),
        ) {
            Button(
                text = text,
                onClick = {},
                style = style,
                enabled = enabled,
                interactionSource = interactionSource,
            )
        }
    }
}
