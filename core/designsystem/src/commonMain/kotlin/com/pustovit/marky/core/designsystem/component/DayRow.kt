package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed

@Composable
fun DayRow(
    label: String,
    count: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (pressed) colors.surfacePressed else colors.surface,
        border = BorderStroke(1.dp, colors.cardLine),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = FieldTypography.cardTitle,
                color = colors.ink,
            )
            Text(
                text = count,
                style = FieldTypography.meta,
            )
        }
    }
}

@Preview(name = "Count")
@Composable
private fun DayRowPreview() {
    FieldPreview { DayRow(label = "Today", count = "3/5", onClick = {}) }
}

@Preview(name = "Count, dark")
@Composable
private fun DayRowDarkPreview() {
    FieldPreview(darkTheme = true) { DayRow(label = "Today", count = "3/5", onClick = {}) }
}

@Preview(name = "Pressed")
@Composable
private fun DayRowPressedPreview() {
    FieldPreview {
        DayRow(
            label = "Today",
            count = "3/5",
            onClick = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}

@Preview(name = "Pressed, dark")
@Composable
private fun DayRowPressedDarkPreview() {
    FieldPreview(darkTheme = true) {
        DayRow(
            label = "Today",
            count = "3/5",
            onClick = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}
