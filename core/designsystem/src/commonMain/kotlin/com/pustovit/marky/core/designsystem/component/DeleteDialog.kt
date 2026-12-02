package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.cancel
import marky.core.designsystem.generated.resources.delete
import org.jetbrains.compose.resources.stringResource

@Composable
fun DeleteDialog(
    title: String,
    body: String,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Surface(
        modifier = modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = colors.shadowMenu,
                spotColor = colors.shadowMenu,
            ),
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FieldFonts.sans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    letterSpacing = (-0.02).em,
                    color = colors.ink,
                ),
            )
            Text(
                text = body,
                modifier = Modifier.padding(top = 8.dp),
                style = TextStyle(
                    fontFamily = FieldFonts.sans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    color = colors.ink2,
                ),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    text = stringResource(Res.string.cancel),
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    style = ButtonStyle.Secondary,
                )
                Button(
                    text = stringResource(Res.string.delete),
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                    style = ButtonStyle.Danger,
                )
            }
        }
    }
}

@Preview(name = "Delete")
@Composable
private fun DeleteDialogPreview() {
    FieldPreview {
        DeleteDialog(
            title = "Delete “Weekend market”?",
            body = "This can’t be undone.",
            onCancel = {},
            onDelete = {},
        )
    }
}

@Preview(name = "Delete, dark")
@Composable
private fun DeleteDialogDarkPreview() {
    FieldPreview(darkTheme = true) {
        DeleteDialog(
            title = "Delete “Weekend market”?",
            body = "This can’t be undone.",
            onCancel = {},
            onDelete = {},
        )
    }
}

@Preview(name = "Long title")
@Composable
private fun DeleteDialogLongPreview() {
    FieldPreview {
        DeleteDialog(
            title = "Delete “Saturday plan for the riverside market”?",
            body = "This can’t be undone.",
            onCancel = {},
            onDelete = {},
        )
    }
}
