package com.pustovit.marky.feature.weather.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.presentation.ui.UiText
import marky.feature.weather.presentation.generated.resources.Res
import marky.feature.weather.presentation.generated.resources.cd_settings
import marky.feature.weather.presentation.generated.resources.weather_body
import marky.feature.weather.presentation.generated.resources.weather_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun WeatherRoot(
    onOpenSettings: () -> Unit,
    viewModel: WeatherViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WeatherScreen(
        state = state,
        onOpenSettings = onOpenSettings,
    )
}

@Composable
fun WeatherScreen(
    state: WeatherScreenState,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = state.title.asString(),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp, top = 4.dp, bottom = 8.dp),
                style = FieldTypography.listTitle,
                color = colors.ink,
            )
            IconButton(
                icon = FieldIcons.Settings,
                contentDescription = stringResource(Res.string.cd_settings),
                onClick = onOpenSettings,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = state.body.asString(),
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
        WeatherScreen(
            state = WeatherScreenState(
                title = UiText.Resource(Res.string.weather_title),
                body = UiText.Resource(Res.string.weather_body),
            ),
            onOpenSettings = {},
            modifier = Modifier.weight(1f),
        )
        MainTabBar(
            selected = MainTab.Weather,
            onTasksClick = {},
            onNotesClick = {},
            onWeatherClick = {},
        )
    }
}
