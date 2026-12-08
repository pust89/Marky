package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

@Composable
fun TaskRow(
    text: String,
    done: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    toggleDescription: String = "",
    toggleInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    openInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val togglePressed by toggleInteractionSource.collectIsPressedAsState()
    val openPressed by openInteractionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.cardLine),
    ) {
        Row(
            modifier = Modifier.heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCheck(
                done = done,
                pressed = togglePressed,
                description = toggleDescription,
                onClick = onToggle,
                interactionSource = toggleInteractionSource,
            )
            Text(
                text = text,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                    .background(if (openPressed) colors.sageSoft else Color.Transparent)
                    .clickable(
                        interactionSource = openInteractionSource,
                        indication = null,
                        onClick = onOpen,
                    )
                    .padding(top = 10.dp, end = 12.dp, bottom = 10.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = FieldFonts.sans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = if (done) colors.ink2 else colors.ink,
                ),
            )
        }
    }
}

@Composable
private fun TaskCheck(
    done: Boolean,
    pressed: Boolean,
    description: String,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
) {
    val colors = LocalFieldColors.current
    val shape = RoundedCornerShape(7.dp)
    Row(
        modifier = Modifier
            .size(44.dp)
            .background(if (pressed) colors.sageSoft else Color.Transparent)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .then(if (description.isEmpty()) Modifier else Modifier.semantics { contentDescription = description }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(
            modifier = Modifier
                .padding(start = 12.dp)
                .size(22.dp)
                .background(if (done) colors.sage else Color.Transparent, shape)
                .border(1.5.dp, if (done) colors.sage else colors.sageText, shape),
        ) {
            if (!done) return@Canvas
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val path = Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.52f)
                lineTo(size.width * 0.42f, size.height * 0.72f)
                lineTo(size.width * 0.78f, size.height * 0.32f)
            }
            drawPath(path, color = colors.onSage, style = stroke)
        }
    }
}

@Preview(name = "Open")
@Composable
private fun TaskRowOpenPreview() {
    FieldPreview {
        TaskRow(text = "Buy coffee beans", done = false, onToggle = {}, onOpen = {})
    }
}

@Preview(name = "Open, dark")
@Composable
private fun TaskRowOpenDarkPreview() {
    FieldPreview(darkTheme = true) {
        TaskRow(text = "Buy coffee beans", done = false, onToggle = {}, onOpen = {})
    }
}

@Preview(name = "Done")
@Composable
private fun TaskRowDonePreview() {
    FieldPreview {
        TaskRow(text = "Email Mara about the stall", done = true, onToggle = {}, onOpen = {})
    }
}

@Preview(name = "Done, dark")
@Composable
private fun TaskRowDoneDarkPreview() {
    FieldPreview(darkTheme = true) {
        TaskRow(text = "Email Mara about the stall", done = true, onToggle = {}, onOpen = {})
    }
}
