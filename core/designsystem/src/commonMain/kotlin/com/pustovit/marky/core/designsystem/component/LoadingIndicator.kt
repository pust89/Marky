package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors

@Composable
fun LoadingIndicator(
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    CircularProgressIndicator(
        modifier = modifier
            .size(32.dp)
            .semantics { this.contentDescription = contentDescription },
        color = colors.sageText,
        trackColor = colors.sageSoft,
        strokeWidth = 3.dp,
    )
}

@Preview(name = "Loading")
@Composable
private fun LoadingIndicatorPreview() {
    FieldPreview { LoadingIndicator(contentDescription = "Searching") }
}

@Preview(name = "Loading, dark")
@Composable
private fun LoadingIndicatorDarkPreview() {
    FieldPreview(darkTheme = true) { LoadingIndicator(contentDescription = "Searching") }
}
