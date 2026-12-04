package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed

@Composable
fun NoteCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: String = "",
    meta: String? = null,
    highlight: String? = null,
    body: (@Composable () -> Unit)? = null,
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
        Column(modifier = Modifier.padding(PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 13.dp))) {
            Text(
                text = highlighted(title, highlight),
                style = FieldTypography.cardTitle,
                color = colors.ink,
            )
            if (body != null) {
                body()
            } else if (preview.isNotEmpty()) {
                Text(
                    text = highlighted(preview, highlight),
                    modifier = Modifier.padding(top = 4.dp),
                    style = FieldTypography.preview,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (meta != null) {
                Text(
                    text = meta,
                    modifier = Modifier.padding(top = 10.dp),
                    style = FieldTypography.meta,
                )
            }
        }
    }
}

@Composable
private fun highlighted(text: String, query: String?): AnnotatedString {
    if (query.isNullOrBlank()) return AnnotatedString(text)
    val colors = LocalFieldColors.current
    return buildAnnotatedString {
        var start = 0
        while (start < text.length) {
            val index = text.indexOf(query, startIndex = start, ignoreCase = true)
            if (index < 0) {
                append(text.substring(start))
                break
            }
            append(text.substring(start, index))
            withStyle(SpanStyle(background = colors.highlight, color = colors.highlightInk)) {
                append(text.substring(index, index + query.length))
            }
            start = index + query.length
        }
    }
}

@Preview(name = "Enabled")
@Composable
private fun NoteCardPreview() {
    FieldPreview { SampleCard() }
}

@Preview(name = "Enabled, dark")
@Composable
private fun NoteCardDarkPreview() {
    FieldPreview(darkTheme = true) { SampleCard() }
}

@Preview(name = "Pressed")
@Composable
private fun NoteCardPressedPreview() {
    FieldPreview { SampleCard(interactionSource = rememberPreviewPressed()) }
}

@Preview(name = "Pressed, dark")
@Composable
private fun NoteCardPressedDarkPreview() {
    FieldPreview(darkTheme = true) { SampleCard(interactionSource = rememberPreviewPressed()) }
}

@Preview(name = "Pinned")
@Composable
private fun NoteCardPinnedPreview() {
    FieldPreview {
        NoteCard(
            title = "Packing list",
            preview = "Cash, tote, notebook, and the charger that always gets left.",
            meta = "Pinned · Yesterday",
            onClick = {},
        )
    }
}

@Preview(name = "Pinned, dark")
@Composable
private fun NoteCardPinnedDarkPreview() {
    FieldPreview(darkTheme = true) {
        NoteCard(
            title = "Packing list",
            preview = "Cash, tote, notebook, and the charger that always gets left.",
            meta = "Pinned · Yesterday",
            onClick = {},
        )
    }
}

@Preview(name = "Search match")
@Composable
private fun NoteCardMatchPreview() {
    FieldPreview { SampleCard(meta = null, highlight = "market") }
}

@Preview(name = "Search match, dark")
@Composable
private fun NoteCardMatchDarkPreview() {
    FieldPreview(darkTheme = true) { SampleCard(meta = null, highlight = "market") }
}

@Preview(name = "Long preview")
@Composable
private fun NoteCardLongPreview() {
    FieldPreview {
        SampleCard(
            preview = "The riverside market opens at eight. Bring the canvas bag, the list from last week, and enough cash for bread, stone fruit, and coffee if the weather turns.",
        )
    }
}

@Preview(name = "Font scale 2x")
@Composable
private fun NoteCardLargeFontPreview() {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density = density.density, fontScale = 2f)) {
        FieldPreview { SampleCard() }
    }
}

@Composable
private fun SampleCard(
    preview: String = "The riverside market opens at eight. Bring the canvas bag.",
    meta: String? = "2h ago",
    highlight: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    NoteCard(
        title = "Weekend market",
        preview = preview,
        meta = meta,
        highlight = highlight,
        onClick = {},
        interactionSource = interactionSource,
    )
}
