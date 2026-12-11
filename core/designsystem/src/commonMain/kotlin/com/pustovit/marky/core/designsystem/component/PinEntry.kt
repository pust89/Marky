package com.pustovit.marky.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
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
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.cd_pin_delete
import marky.core.designsystem.generated.resources.ic_pin_delete
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

const val PinDigitCount = 4

private const val PinEnterMillis = 250
private const val PinDotMillis = 150

@Composable
fun PinEntry(
    filledCount: Int,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    animateEntrance: Boolean = true,
) {
    val colors = LocalFieldColors.current
    val inspection = LocalInspectionMode.current
    val progress = remember { Animatable(if (inspection || !animateEntrance) 1f else 0f) }
    LaunchedEffect(animateEntrance) {
        if (!inspection && animateEntrance) {
            progress.animateTo(1f, tween(PinEnterMillis))
        }
    }
    val count = filledCount.coerceIn(0, PinDigitCount)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val amount = progress.value
                alpha = amount
                translationY = (1f - amount) * 16.dp.toPx()
            }
            .background(colors.keyboard)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(PinDigitCount) { index ->
                PinDot(filled = index < count)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                listOf(1, 2, 3),
                listOf(4, 5, 6),
                listOf(7, 8, 9),
            ).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { digit ->
                        PinKey(
                            label = digit.toString(),
                            contentDescription = digit.toString(),
                            onClick = { onDigit(digit) },
                            modifier = Modifier.weight(1f),
                            enabled = enabled,
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.weight(1f))
                PinKey(
                    label = "0",
                    contentDescription = "0",
                    onClick = { onDigit(0) },
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                )
                PinKey(
                    label = null,
                    contentDescription = stringResource(Res.string.cd_pin_delete),
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    enabled = enabled,
                    icon = true,
                )
            }
        }
    }
}

@Composable
private fun PinDot(filled: Boolean) {
    val colors = LocalFieldColors.current
    val inspection = LocalInspectionMode.current
    val fill = animateFloatAsState(
        targetValue = if (filled) 1f else 0f,
        animationSpec = tween(PinDotMillis),
        label = "pinDot",
    )
    Box(
        modifier = Modifier.size(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .border(width = 1.5.dp, color = colors.ink3, shape = CircleShape),
        )
        Box(
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer {
                    val amount = if (inspection) {
                        if (filled) 1f else 0f
                    } else {
                        fill.value
                    }
                    alpha = amount
                    scaleX = amount
                    scaleY = amount
                }
                .background(colors.ink, CircleShape),
        )
    }
}

@Composable
private fun PinKey(
    label: String?,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val container = when {
        !enabled -> colors.disabledBg
        isPressed -> colors.sageSoft
        else -> colors.surface
    }
    val content = if (enabled) colors.ink else colors.disabledFg
    MaterialButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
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
        if (icon) {
            Icon(
                painter = painterResource(Res.drawable.ic_pin_delete),
                contentDescription = null,
                modifier = Modifier
                    .size(22.dp)
                    .clearAndSetSemantics {},
            )
        } else {
            Text(
                text = label.orEmpty(),
                modifier = Modifier.clearAndSetSemantics {},
                style = TextStyle(
                    fontFamily = FieldFonts.sans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                ),
            )
        }
    }
}

@Preview(name = "Empty")
@Composable
private fun PinEntryEmptyPreview() {
    FieldPreview { PinEntry(filledCount = 0, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Empty, dark")
@Composable
private fun PinEntryEmptyDarkPreview() {
    FieldPreview(darkTheme = true) { PinEntry(filledCount = 0, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Partial")
@Composable
private fun PinEntryPartialPreview() {
    FieldPreview { PinEntry(filledCount = 2, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Partial, dark")
@Composable
private fun PinEntryPartialDarkPreview() {
    FieldPreview(darkTheme = true) { PinEntry(filledCount = 2, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Cleared")
@Composable
private fun PinEntryClearedPreview() {
    FieldPreview { PinEntry(filledCount = 0, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Cleared, dark")
@Composable
private fun PinEntryClearedDarkPreview() {
    FieldPreview(darkTheme = true) { PinEntry(filledCount = 0, onDigit = {}, onDelete = {}) }
}

@Preview(name = "Disabled")
@Composable
private fun PinEntryDisabledPreview() {
    FieldPreview { PinEntry(filledCount = 0, onDigit = {}, onDelete = {}, enabled = false) }
}

@Preview(name = "Disabled, dark")
@Composable
private fun PinEntryDisabledDarkPreview() {
    FieldPreview(darkTheme = true) {
        PinEntry(filledCount = 0, onDigit = {}, onDelete = {}, enabled = false)
    }
}
