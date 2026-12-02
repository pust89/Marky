package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar as MaterialSnackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun Snackbar(
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    MaterialSnackbar(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        containerColor = colors.snackBg,
        contentColor = colors.snackFg,
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = FieldFonts.sans,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 19.sp,
            ),
        )
    }
}

@Preview(name = "Import failed")
@Composable
private fun SnackbarPreview() {
    FieldPreview { Snackbar(message = "Couldn’t import that file.") }
}

@Preview(name = "Import failed, dark")
@Composable
private fun SnackbarDarkPreview() {
    FieldPreview(darkTheme = true) { Snackbar(message = "Couldn’t import that file.") }
}

@Preview(name = "Long message")
@Composable
private fun SnackbarLongPreview() {
    FieldPreview {
        Snackbar(message = "Couldn’t import that file. The note was left unchanged and nothing was added.")
    }
}
