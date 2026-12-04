package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

enum class MarkdownLevel {
    H1,
    H2,
    H3,
}

sealed interface MarkdownInline {
    data class Plain(val text: String) : MarkdownInline
    data class Strong(val text: String) : MarkdownInline
    data class Emphasis(val text: String) : MarkdownInline
    data class Code(val text: String) : MarkdownInline
    data class Link(val text: String, val url: String) : MarkdownInline
}

@Composable
fun MarkdownHeading(
    text: String,
    level: MarkdownLevel,
    modifier: Modifier = Modifier,
) {
    val style = when (level) {
        MarkdownLevel.H1 -> FieldTypography.heading1
        MarkdownLevel.H2 -> FieldTypography.heading2
        MarkdownLevel.H3 -> FieldTypography.heading3
    }
    Text(text = text, modifier = modifier.fillMaxWidth(), style = style)
}

@Composable
fun MarkdownParagraph(
    inlines: List<MarkdownInline>,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    val text = buildAnnotatedString {
        inlines.forEach { inline ->
            when (inline) {
                is MarkdownInline.Plain -> append(inline.text)
                is MarkdownInline.Strong -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold))
                    append(inline.text)
                    pop()
                }
                is MarkdownInline.Emphasis -> {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    append(inline.text)
                    pop()
                }
                is MarkdownInline.Code -> {
                    pushStyle(
                        SpanStyle(
                            fontFamily = FieldFonts.mono,
                            background = colors.sageSoft,
                            color = colors.sageText,
                        ),
                    )
                    append(inline.text)
                    pop()
                }
                is MarkdownInline.Link -> {
                    pushLink(
                        LinkAnnotation.Clickable(
                            tag = inline.url,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = colors.sageText,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ),
                            linkInteractionListener = { onLinkClick(inline.url) },
                        ),
                    )
                    append(inline.text)
                    pop()
                }
            }
        }
    }
    Text(text = text, modifier = modifier.fillMaxWidth(), style = FieldTypography.body)
}

@Composable
fun MarkdownBulletList(
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    MarkdownList(items = items, modifier = modifier, marker = { "•" }, numbered = false)
}

@Composable
fun MarkdownNumberedList(
    items: List<String>,
    modifier: Modifier = Modifier,
) {
    MarkdownList(items = items, modifier = modifier, marker = { "${it + 1}." }, numbered = true)
}

@Composable
private fun MarkdownList(
    items: List<String>,
    marker: (Int) -> String,
    numbered: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            Row(modifier = Modifier.padding(top = if (index == 0) 0.dp else 7.dp)) {
                Text(
                    text = marker(index),
                    modifier = Modifier.width(22.dp),
                    style = FieldTypography.body.copy(
                        color = colors.sageText,
                        fontWeight = if (numbered) FontWeight.Bold else FontWeight.Normal,
                    ),
                )
                Text(text = item, style = FieldTypography.body, color = colors.ink)
            }
        }
    }
}

@Composable
fun MarkdownQuote(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.quoteBg,
        border = BorderStroke(1.dp, colors.cardLine),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            style = FieldTypography.body,
            color = colors.ink,
        )
    }
}

@Composable
fun MarkdownCodeBlock(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.codeBg,
        border = BorderStroke(1.dp, colors.codeLine),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            style = FieldTypography.code.copy(color = colors.codeFg),
        )
    }
}

@Preview(name = "Heading 1")
@Composable
private fun MarkdownH1Preview() {
    FieldPreview { MarkdownHeading(text = "Saturday plan", level = MarkdownLevel.H1) }
}

@Preview(name = "Heading 1, dark")
@Composable
private fun MarkdownH1DarkPreview() {
    FieldPreview(darkTheme = true) { MarkdownHeading(text = "Saturday plan", level = MarkdownLevel.H1) }
}

@Preview(name = "Heading 2")
@Composable
private fun MarkdownH2Preview() {
    FieldPreview { MarkdownHeading(text = "Stalls", level = MarkdownLevel.H2) }
}

@Preview(name = "Heading 2, dark")
@Composable
private fun MarkdownH2DarkPreview() {
    FieldPreview(darkTheme = true) { MarkdownHeading(text = "Stalls", level = MarkdownLevel.H2) }
}

@Preview(name = "Heading 3")
@Composable
private fun MarkdownH3Preview() {
    FieldPreview { MarkdownHeading(text = "To pack", level = MarkdownLevel.H3) }
}

@Preview(name = "Heading 3, dark")
@Composable
private fun MarkdownH3DarkPreview() {
    FieldPreview(darkTheme = true) { MarkdownHeading(text = "To pack", level = MarkdownLevel.H3) }
}

@Preview(name = "Paragraph")
@Composable
private fun MarkdownParagraphPreview() {
    FieldPreview { SampleParagraph() }
}

@Preview(name = "Paragraph, dark")
@Composable
private fun MarkdownParagraphDarkPreview() {
    FieldPreview(darkTheme = true) { SampleParagraph() }
}

@Preview(name = "Bullet list")
@Composable
private fun MarkdownBulletsPreview() {
    FieldPreview { MarkdownBulletList(items = listOf("Bread from Mara", "Stone fruit")) }
}

@Preview(name = "Bullet list, dark")
@Composable
private fun MarkdownBulletsDarkPreview() {
    FieldPreview(darkTheme = true) {
        MarkdownBulletList(items = listOf("Bread from Mara", "Stone fruit"))
    }
}

@Preview(name = "Numbered list")
@Composable
private fun MarkdownNumbersPreview() {
    FieldPreview { MarkdownNumberedList(items = listOf("Charge the camera", "Leave by 7:40")) }
}

@Preview(name = "Numbered list, dark")
@Composable
private fun MarkdownNumbersDarkPreview() {
    FieldPreview(darkTheme = true) {
        MarkdownNumberedList(items = listOf("Charge the camera", "Leave by 7:40"))
    }
}

@Preview(name = "Quote")
@Composable
private fun MarkdownQuotePreview() {
    FieldPreview {
        MarkdownQuote(text = "If it rains, the covered row still has coffee and the book stall.")
    }
}

@Preview(name = "Quote, dark")
@Composable
private fun MarkdownQuoteDarkPreview() {
    FieldPreview(darkTheme = true) {
        MarkdownQuote(text = "If it rains, the covered row still has coffee and the book stall.")
    }
}

@Preview(name = "Code block")
@Composable
private fun MarkdownCodePreview() {
    FieldPreview { MarkdownCodeBlock(text = "sat 08:00–13:00\ngate B, row 4") }
}

@Preview(name = "Code block, dark")
@Composable
private fun MarkdownCodeDarkPreview() {
    FieldPreview(darkTheme = true) { MarkdownCodeBlock(text = "sat 08:00–13:00\ngate B, row 4") }
}

@Composable
private fun SampleParagraph() {
    MarkdownParagraph(
        inlines = listOf(
            MarkdownInline.Plain("The "),
            MarkdownInline.Strong("riverside market"),
            MarkdownInline.Plain(" opens at eight. Bring the "),
            MarkdownInline.Emphasis("canvas bag"),
            MarkdownInline.Plain(", the "),
            MarkdownInline.Code("list.md"),
            MarkdownInline.Plain(" from last week, and the "),
            MarkdownInline.Link("map", "https://example.com/riverside"),
            MarkdownInline.Plain("."),
        ),
        onLinkClick = {},
    )
}
