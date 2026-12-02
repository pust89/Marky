package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun TitleField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = FieldTypography.documentTitle.copy(color = colors.ink3),
            )
        },
        textStyle = FieldTypography.documentTitle,
        singleLine = true,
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
private fun TitleFieldFilledPreview() {
    FieldPreview {
        TitleField(value = "Weekend market", onValueChange = {}, placeholder = "Title")
    }
}

@Preview(name = "Filled, dark")
@Composable
private fun TitleFieldFilledDarkPreview() {
    FieldPreview(darkTheme = true) {
        TitleField(value = "Weekend market", onValueChange = {}, placeholder = "Title")
    }
}

@Preview(name = "Empty")
@Composable
private fun TitleFieldEmptyPreview() {
    FieldPreview { TitleField(value = "", onValueChange = {}, placeholder = "Title") }
}

@Preview(name = "Empty, dark")
@Composable
private fun TitleFieldEmptyDarkPreview() {
    FieldPreview(darkTheme = true) {
        TitleField(value = "", onValueChange = {}, placeholder = "Title")
    }
}

@Preview(name = "Long title")
@Composable
private fun TitleFieldLongPreview() {
    FieldPreview {
        TitleField(
            value = "Saturday plan for the riverside market and the late train home",
            onValueChange = {},
            placeholder = "Title",
        )
    }
}
