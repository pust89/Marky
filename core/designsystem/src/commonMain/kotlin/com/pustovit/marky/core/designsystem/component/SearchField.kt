package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    autoFocus: Boolean = false,
) {
    val colors = LocalFieldColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val shape = RoundedCornerShape(14.dp)
    LaunchedEffect(autoFocus, focusRequester) {
        if (autoFocus) focusRequester.requestFocus()
    }
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .then(if (autoFocus) Modifier.focusRequester(focusRequester) else Modifier)
            .border(
                width = 1.5.dp,
                color = if (focused) colors.sageText else Color.Transparent,
                shape = shape,
            ),
        placeholder = {
            Text(
                text = placeholder,
                style = TextStyle(
                    fontFamily = FieldFonts.sans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    color = colors.ink3,
                ),
            )
        },
        textStyle = TextStyle(
            fontFamily = FieldFonts.sans,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
        ),
        singleLine = true,
        shape = shape,
        interactionSource = interactionSource,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            disabledContainerColor = colors.surface,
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

@Preview(name = "Empty")
@Composable
private fun SearchFieldEmptyPreview() {
    FieldPreview { SearchField(value = "", onValueChange = {}, placeholder = "Search notes") }
}

@Preview(name = "Empty, dark")
@Composable
private fun SearchFieldEmptyDarkPreview() {
    FieldPreview(darkTheme = true) {
        SearchField(value = "", onValueChange = {}, placeholder = "Search notes")
    }
}

@Preview(name = "Filled")
@Composable
private fun SearchFieldFilledPreview() {
    FieldPreview { SearchField(value = "market", onValueChange = {}, placeholder = "Search notes") }
}

@Preview(name = "Filled, dark")
@Composable
private fun SearchFieldFilledDarkPreview() {
    FieldPreview(darkTheme = true) {
        SearchField(value = "market", onValueChange = {}, placeholder = "Search notes")
    }
}

@Preview(name = "Long query")
@Composable
private fun SearchFieldLongPreview() {
    FieldPreview {
        SearchField(
            value = "riverside market saturday stalls",
            onValueChange = {},
            placeholder = "Search notes",
        )
    }
}
