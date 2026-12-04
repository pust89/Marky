package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed

@Composable
fun ChecklistRow(
    label: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val shape = RoundedCornerShape(12.dp)
    val border = BorderStroke(1.dp, colors.cardLine)
    val rowModifier = modifier.fillMaxWidth().heightIn(min = 44.dp)
    if (onCheckedChange != null) {
        Surface(
            onClick = { onCheckedChange(!checked) },
            modifier = rowModifier,
            shape = shape,
            color = if (pressed) colors.sageSoft else colors.surface,
            border = border,
            interactionSource = interactionSource,
        ) {
            ChecklistLabel(label = label, checked = checked)
        }
    } else {
        Surface(
            modifier = rowModifier,
            shape = shape,
            color = colors.surface,
            border = border,
        ) {
            ChecklistLabel(label = label, checked = checked)
        }
    }
}

@Composable
private fun ChecklistLabel(
    label: String,
    checked: Boolean,
) {
    val colors = LocalFieldColors.current
    Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckBox(checked = checked)
        Text(
            text = label,
            modifier = Modifier.padding(start = 10.dp),
            style = TextStyle(
                fontFamily = FieldFonts.sans,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                color = if (checked) colors.ink2 else colors.ink,
            ),
        )
    }
}

@Composable
private fun CheckBox(checked: Boolean) {
    val colors = LocalFieldColors.current
    val shape = RoundedCornerShape(7.dp)
    Canvas(
        modifier = Modifier
            .size(22.dp)
            .background(if (checked) colors.sage else Color.Transparent, shape)
            .border(1.5.dp, if (checked) colors.sage else colors.sageText, shape),
    ) {
        if (!checked) return@Canvas
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.52f)
            lineTo(size.width * 0.42f, size.height * 0.72f)
            lineTo(size.width * 0.78f, size.height * 0.32f)
        }
        drawPath(path, color = colors.onSage, style = stroke)
    }
}

@Preview(name = "Unchecked")
@Composable
private fun ChecklistUncheckedPreview() {
    FieldPreview { ChecklistRow(label = "Notebook", checked = false, onCheckedChange = {}) }
}

@Preview(name = "Unchecked, dark")
@Composable
private fun ChecklistUncheckedDarkPreview() {
    FieldPreview(darkTheme = true) {
        ChecklistRow(label = "Notebook", checked = false, onCheckedChange = {})
    }
}

@Preview(name = "Checked")
@Composable
private fun ChecklistCheckedPreview() {
    FieldPreview { ChecklistRow(label = "Cash", checked = true, onCheckedChange = {}) }
}

@Preview(name = "Checked, dark")
@Composable
private fun ChecklistCheckedDarkPreview() {
    FieldPreview(darkTheme = true) {
        ChecklistRow(label = "Cash", checked = true, onCheckedChange = {})
    }
}

@Preview(name = "Pressed")
@Composable
private fun ChecklistPressedPreview() {
    FieldPreview {
        ChecklistRow(
            label = "Notebook",
            checked = false,
            onCheckedChange = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}

@Preview(name = "Pressed, dark")
@Composable
private fun ChecklistPressedDarkPreview() {
    FieldPreview(darkTheme = true) {
        ChecklistRow(
            label = "Notebook",
            checked = false,
            onCheckedChange = {},
            interactionSource = rememberPreviewPressed(),
        )
    }
}

@Preview(name = "Long label")
@Composable
private fun ChecklistLongPreview() {
    FieldPreview {
        ChecklistRow(
            label = "The charger that always gets left on the kitchen table",
            checked = false,
            onCheckedChange = {},
        )
    }
}
