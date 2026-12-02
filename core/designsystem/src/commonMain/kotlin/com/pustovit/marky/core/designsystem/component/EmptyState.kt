package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun EmptyState(
    title: String,
    message: String,
    icon: Painter,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 28.dp, top = 12.dp, end = 28.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(colors.sageSoft, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = colors.sageText,
            )
        }
        Text(
            text = title,
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth(),
            style = TextStyle(
                fontFamily = FieldFonts.sans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                letterSpacing = (-0.02).em,
                color = colors.ink,
                textAlign = TextAlign.Center,
            ),
        )
        Text(
            text = message,
            modifier = Modifier
                .padding(top = 6.dp)
                .fillMaxWidth(),
            style = TextStyle(
                fontFamily = FieldFonts.sans,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = colors.ink2,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Preview(name = "No notes")
@Composable
private fun EmptyStatePreview() {
    FieldPreview {
        EmptyState(
            title = "No notes yet",
            message = "Write something, or import a Markdown file.",
            icon = FieldIcons.Note,
        )
    }
}

@Preview(name = "No notes, dark")
@Composable
private fun EmptyStateDarkPreview() {
    FieldPreview(darkTheme = true) {
        EmptyState(
            title = "No notes yet",
            message = "Write something, or import a Markdown file.",
            icon = FieldIcons.Note,
        )
    }
}

@Preview(name = "Search")
@Composable
private fun EmptyStateSearchPreview() {
    FieldPreview {
        EmptyState(
            title = "Search your notes",
            message = "Look through titles and the text of every note.",
            icon = FieldIcons.Search,
        )
    }
}

@Preview(name = "No matches")
@Composable
private fun EmptyStateNoMatchesPreview() {
    FieldPreview {
        EmptyState(
            title = "No matches",
            message = "Nothing contains “quark”.",
            icon = FieldIcons.Search,
        )
    }
}

@Preview(name = "Nothing to preview")
@Composable
private fun EmptyStatePreviewEmptyPreview() {
    FieldPreview {
        EmptyState(
            title = "Nothing to preview",
            message = "Switch to Edit and start writing.",
            icon = FieldIcons.Note,
        )
    }
}
