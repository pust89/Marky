package com.pustovit.marky.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.composeapp.generated.resources.Res
import marky.composeapp.generated.resources.weather_body
import marky.composeapp.generated.resources.weather_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun WeatherScreen(modifier: Modifier = Modifier) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Text(
            text = stringResource(Res.string.weather_title),
            modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp),
            style = FieldTypography.listTitle,
            color = colors.ink,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.weather_body),
                style = FieldTypography.body,
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(name = "Weather", widthDp = 390, heightDp = 844)
@Composable
private fun WeatherPreview() {
    FieldTheme { WeatherPreviewContent() }
}

@Preview(name = "Weather, dark", widthDp = 390, heightDp = 844)
@Composable
private fun WeatherDarkPreview() {
    FieldTheme(darkTheme = true) { WeatherPreviewContent() }
}

@Composable
private fun WeatherPreviewContent() {
    val colors = LocalFieldColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        WeatherScreen(modifier = Modifier.weight(1f))
        MainTabBar(
            selected = MainTab.Weather,
            onTasksClick = {},
            onNotesClick = {},
            onWeatherClick = {},
        )
    }
}
