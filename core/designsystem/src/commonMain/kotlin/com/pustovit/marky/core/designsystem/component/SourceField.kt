package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun SourceField(
    value: String,
    onValueChange: (String, Int, Int) -> Unit,
    selectionStart: Int,
    selectionEnd: Int,
    onSelectionChange: (Int, Int) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    val range = TextRange(
        selectionStart.coerceIn(0, value.length),
        selectionEnd.coerceIn(0, value.length),
    )
    var field by remember { mutableStateOf(TextFieldValue(value, range)) }
    if (field.text != value || field.selection != range) {
        field = TextFieldValue(value, range)
    }
    TextField(
        value = field,
        onValueChange = { next ->
            field = next
            if (next.text != value) {
                onValueChange(next.text, next.selection.start, next.selection.end)
            } else {
                onSelectionChange(next.selection.start, next.selection.end)
            }
        },
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = FieldTypography.body.copy(color = colors.ink3),
            )
        },
        textStyle = FieldTypography.body,
        minLines = 1,
        maxLines = Int.MAX_VALUE,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = colors.sageText,
            focusedTextColor = colors.ink,
            unfocusedTextColor = colors.ink,
            focusedPlaceholderColor = colors.ink3,
            unfocusedPlaceholderColor = colors.ink3,
        ),
    )
}

@Preview(name = "Filled")
@Composable
private fun SourceFieldFilledPreview() {
    FieldPreview {
        SourceField(
            value = "The riverside market opens at eight.",
            onValueChange = { _, _, _ -> },
            selectionStart = 0,
            selectionEnd = 0,
            onSelectionChange = { _, _ -> },
            placeholder = "Write in Markdown",
            modifier = Modifier.padding(0.dp),
        )
    }
}

@Preview(name = "Filled, dark")
@Composable
private fun SourceFieldFilledDarkPreview() {
    FieldPreview(darkTheme = true) {
        SourceField(
            value = "The riverside market opens at eight.",
            onValueChange = { _, _, _ -> },
            selectionStart = 0,
            selectionEnd = 0,
            onSelectionChange = { _, _ -> },
            placeholder = "Write in Markdown",
        )
    }
}

@Preview(name = "Empty")
@Composable
private fun SourceFieldEmptyPreview() {
    FieldPreview {
        SourceField(
            value = "",
            onValueChange = { _, _, _ -> },
            selectionStart = 0,
            selectionEnd = 0,
            onSelectionChange = { _, _ -> },
            placeholder = "Write in Markdown",
        )
    }
}

@Preview(name = "Empty, dark")
@Composable
private fun SourceFieldEmptyDarkPreview() {
    FieldPreview(darkTheme = true) {
        SourceField(
            value = "",
            onValueChange = { _, _, _ -> },
            selectionStart = 0,
            selectionEnd = 0,
            onSelectionChange = { _, _ -> },
            placeholder = "Write in Markdown",
        )
    }
}
