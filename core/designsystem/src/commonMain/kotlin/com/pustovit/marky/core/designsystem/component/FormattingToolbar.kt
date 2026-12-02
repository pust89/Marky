package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Button as MaterialButton
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.cd_bold
import marky.core.designsystem.generated.resources.cd_checklist
import marky.core.designsystem.generated.resources.cd_code_block
import marky.core.designsystem.generated.resources.cd_heading
import marky.core.designsystem.generated.resources.cd_italic
import marky.core.designsystem.generated.resources.cd_link
import marky.core.designsystem.generated.resources.cd_list
import marky.core.designsystem.generated.resources.cd_quote
import marky.core.designsystem.generated.resources.format_bold
import marky.core.designsystem.generated.resources.format_checklist
import marky.core.designsystem.generated.resources.format_code
import marky.core.designsystem.generated.resources.format_heading
import marky.core.designsystem.generated.resources.format_italic
import marky.core.designsystem.generated.resources.format_link
import marky.core.designsystem.generated.resources.format_list
import marky.core.designsystem.generated.resources.format_quote
import org.jetbrains.compose.resources.stringResource

enum class FormatAction {
    Heading,
    Bold,
    Italic,
    List,
    Checklist,
    Quote,
    Code,
    Link,
}

@Composable
fun FormattingToolbar(
    onAction: (FormatAction) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalFieldColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bg)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FormatAction.entries.forEach { action ->
            FormatKey(
                label = stringResource(action.label),
                contentDescription = stringResource(action.description),
                onClick = { onAction(action) },
                modifier = Modifier.weight(1f),
                enabled = enabled,
            )
        }
    }
}

@Composable
fun FormatKey(
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val container = when {
        !enabled -> colors.disabledBg
        pressed -> colors.sageSoft
        else -> colors.surface
    }
    val content = if (enabled) colors.sageText else colors.disabledFg
    MaterialButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 44.dp)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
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
        contentPadding = PaddingValues(0.dp),
        interactionSource = interactionSource,
    ) {
        Text(
            text = label,
            modifier = Modifier.clearAndSetSemantics {},
            style = TextStyle(
                fontFamily = FieldFonts.sans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            ),
        )
    }
}

private val FormatAction.label
    get() = when (this) {
        FormatAction.Heading -> Res.string.format_heading
        FormatAction.Bold -> Res.string.format_bold
        FormatAction.Italic -> Res.string.format_italic
        FormatAction.List -> Res.string.format_list
        FormatAction.Checklist -> Res.string.format_checklist
        FormatAction.Quote -> Res.string.format_quote
        FormatAction.Code -> Res.string.format_code
        FormatAction.Link -> Res.string.format_link
    }

private val FormatAction.description
    get() = when (this) {
        FormatAction.Heading -> Res.string.cd_heading
        FormatAction.Bold -> Res.string.cd_bold
        FormatAction.Italic -> Res.string.cd_italic
        FormatAction.List -> Res.string.cd_list
        FormatAction.Checklist -> Res.string.cd_checklist
        FormatAction.Quote -> Res.string.cd_quote
        FormatAction.Code -> Res.string.cd_code_block
        FormatAction.Link -> Res.string.cd_link
    }

@Preview(name = "Toolbar")
@Composable
private fun FormattingToolbarPreview() {
    FieldPreview { FormattingToolbar(onAction = {}) }
}

@Preview(name = "Toolbar, dark")
@Composable
private fun FormattingToolbarDarkPreview() {
    FieldPreview(darkTheme = true) { FormattingToolbar(onAction = {}) }
}

@Preview(name = "Toolbar disabled")
@Composable
private fun FormattingToolbarDisabledPreview() {
    FieldPreview { FormattingToolbar(onAction = {}, enabled = false) }
}

@Preview(name = "Toolbar disabled, dark")
@Composable
private fun FormattingToolbarDisabledDarkPreview() {
    FieldPreview(darkTheme = true) { FormattingToolbar(onAction = {}, enabled = false) }
}

@Preview(name = "Key pressed")
@Composable
private fun FormatKeyPressedPreview() {
    FieldPreview {
        FormatKey(
            label = "I",
            contentDescription = "Italic",
            onClick = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}

@Preview(name = "Key pressed, dark")
@Composable
private fun FormatKeyPressedDarkPreview() {
    FieldPreview(darkTheme = true) {
        FormatKey(
            label = "I",
            contentDescription = "Italic",
            onClick = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}

@Preview(name = "Key disabled")
@Composable
private fun FormatKeyDisabledPreview() {
    FieldPreview { FormatKey(label = "H", contentDescription = "Heading", onClick = {}, enabled = false) }
}

@Preview(name = "Key disabled, dark")
@Composable
private fun FormatKeyDisabledDarkPreview() {
    FieldPreview(darkTheme = true) {
        FormatKey(label = "H", contentDescription = "Heading", onClick = {}, enabled = false)
    }
}
