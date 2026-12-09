package com.pustovit.marky.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pustovit.marky.core.designsystem.theme.FieldFonts
import com.pustovit.marky.core.designsystem.theme.FieldPreview
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.designsystem.theme.rememberPreviewPressed
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.tab_notes
import marky.core.designsystem.generated.resources.tab_tasks
import marky.core.designsystem.generated.resources.tab_weather
import org.jetbrains.compose.resources.stringResource

enum class MainTab {
    Tasks,
    Notes,
    Weather,
}

@Composable
fun MainTabBar(
    selected: MainTab,
    onTasksClick: () -> Unit,
    onNotesClick: () -> Unit,
    onWeatherClick: () -> Unit,
    modifier: Modifier = Modifier,
    tasksInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    notesInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    weatherInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = LocalFieldColors.current
    Column(modifier = modifier.fillMaxWidth().background(colors.surface)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.line),
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        TabButton(
            label = stringResource(Res.string.tab_tasks),
            icon = FieldIcons.Tasks,
            selected = selected == MainTab.Tasks,
            onClick = onTasksClick,
            interactionSource = tasksInteractionSource,
            modifier = Modifier.weight(1f),
        )
        TabButton(
            label = stringResource(Res.string.tab_notes),
            icon = FieldIcons.Note,
            selected = selected == MainTab.Notes,
            onClick = onNotesClick,
            interactionSource = notesInteractionSource,
            modifier = Modifier.weight(1f),
        )
        TabButton(
            label = stringResource(Res.string.tab_weather),
            icon = FieldIcons.Sun,
            selected = selected == MainTab.Weather,
            onClick = onWeatherClick,
            interactionSource = weatherInteractionSource,
            modifier = Modifier.weight(1f),
        )
        }
    }
}

@Composable
private fun TabButton(
    label: String,
    icon: Painter,
    selected: Boolean,
    onClick: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = LocalFieldColors.current
    val tint = if (selected) colors.sageText else colors.ink2
    Column(
        modifier = modifier
            .height(56.dp)
            .background(if (pressed) colors.sageSoft else Color.Transparent)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = tint,
        )
        Text(
            text = label,
            color = tint,
            fontFamily = FieldFonts.sans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
        )
    }
}

@Preview(name = "Tasks selected")
@Composable
private fun MainTabBarTasksPreview() {
    FieldPreview {
        MainTabBar(selected = MainTab.Tasks, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Tasks selected, dark")
@Composable
private fun MainTabBarTasksDarkPreview() {
    FieldPreview(darkTheme = true) {
        MainTabBar(selected = MainTab.Tasks, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Notes selected")
@Composable
private fun MainTabBarNotesPreview() {
    FieldPreview {
        MainTabBar(selected = MainTab.Notes, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Notes selected, dark")
@Composable
private fun MainTabBarNotesDarkPreview() {
    FieldPreview(darkTheme = true) {
        MainTabBar(selected = MainTab.Notes, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Weather selected")
@Composable
private fun MainTabBarWeatherPreview() {
    FieldPreview {
        MainTabBar(selected = MainTab.Weather, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Weather selected, dark")
@Composable
private fun MainTabBarWeatherDarkPreview() {
    FieldPreview(darkTheme = true) {
        MainTabBar(selected = MainTab.Weather, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

@Preview(name = "Pressed")
@Composable
private fun MainTabBarPressedPreview() {
    FieldPreview {
        MainTabBar(
            selected = MainTab.Tasks,
            onTasksClick = {},
            onNotesClick = {},
            onWeatherClick = {},
            tasksInteractionSource = rememberPreviewPressed(),
        )
    }
}
