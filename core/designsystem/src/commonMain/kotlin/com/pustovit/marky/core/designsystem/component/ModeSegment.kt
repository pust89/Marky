package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.edit
import marky.core.designsystem.generated.resources.preview
import org.jetbrains.compose.resources.stringResource

enum class EditMode {
    Edit,
    Preview,
}

@Composable
fun ModeSegment(
    mode: EditMode,
    onModeChange: (EditMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    val label = TextStyle(
        fontFamily = FieldFonts.sans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
    )
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .background(colors.sageSoft, RoundedCornerShape(percent = 50))
            .padding(3.dp),
        space = 0.dp,
    ) {
        SegmentedButton(
            selected = mode == EditMode.Edit,
            onClick = { onModeChange(EditMode.Edit) },
            shape = RoundedCornerShape(percent = 50),
            colors = segmentColors(),
            border = BorderStroke(0.dp, Color.Transparent),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
            icon = {},
        ) {
            Text(text = stringResource(Res.string.edit), style = label)
        }
        SegmentedButton(
            selected = mode == EditMode.Preview,
            onClick = { onModeChange(EditMode.Preview) },
            shape = RoundedCornerShape(percent = 50),
            colors = segmentColors(),
            border = BorderStroke(0.dp, Color.Transparent),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
            icon = {},
        ) {
            Text(text = stringResource(Res.string.preview), style = label)
        }
    }
}

@Composable
private fun segmentColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = LocalFieldColors.current.segmentThumb,
    activeContentColor = LocalFieldColors.current.segmentInk,
    activeBorderColor = Color.Transparent,
    inactiveContainerColor = Color.Transparent,
    inactiveContentColor = LocalFieldColors.current.sageText,
    inactiveBorderColor = Color.Transparent,
    disabledActiveContainerColor = LocalFieldColors.current.segmentThumb,
    disabledActiveContentColor = LocalFieldColors.current.segmentInk,
    disabledActiveBorderColor = Color.Transparent,
    disabledInactiveContainerColor = Color.Transparent,
    disabledInactiveContentColor = LocalFieldColors.current.sageText,
    disabledInactiveBorderColor = Color.Transparent,
)

@Preview(name = "Preview selected")
@Composable
private fun ModeSegmentPreviewSelectedPreview() {
    FieldPreview { ModeSegment(mode = EditMode.Preview, onModeChange = {}) }
}

@Preview(name = "Preview selected, dark")
@Composable
private fun ModeSegmentPreviewSelectedDarkPreview() {
    FieldPreview(darkTheme = true) { ModeSegment(mode = EditMode.Preview, onModeChange = {}) }
}

@Preview(name = "Edit selected")
@Composable
private fun ModeSegmentEditSelectedPreview() {
    FieldPreview { ModeSegment(mode = EditMode.Edit, onModeChange = {}) }
}

@Preview(name = "Edit selected, dark")
@Composable
private fun ModeSegmentEditSelectedDarkPreview() {
    FieldPreview(darkTheme = true) { ModeSegment(mode = EditMode.Edit, onModeChange = {}) }
}
