package com.pustovit.marky.feature.tasks.presentation.day

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.CreateButton
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.TaskRow
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.presentation.ui.ObserveAsEvents
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.domain.Weekday
import com.pustovit.marky.feature.tasks.presentation.daylist.DayLabel
import com.pustovit.marky.feature.tasks.presentation.daylist.dayLabel
import marky.feature.tasks.presentation.generated.resources.Res
import marky.feature.tasks.presentation.generated.resources.cd_back
import marky.feature.tasks.presentation.generated.resources.cd_mark_done
import marky.feature.tasks.presentation.generated.resources.cd_mark_not_done
import marky.feature.tasks.presentation.generated.resources.cd_new_task
import marky.feature.tasks.presentation.generated.resources.empty_day_message
import marky.feature.tasks.presentation.generated.resources.empty_day_title
import marky.feature.tasks.presentation.generated.resources.full_date
import marky.feature.tasks.presentation.generated.resources.label_today
import marky.feature.tasks.presentation.generated.resources.label_tomorrow
import marky.feature.tasks.presentation.generated.resources.label_yesterday
import marky.feature.tasks.presentation.generated.resources.month_apr
import marky.feature.tasks.presentation.generated.resources.month_aug
import marky.feature.tasks.presentation.generated.resources.month_dec
import marky.feature.tasks.presentation.generated.resources.month_feb
import marky.feature.tasks.presentation.generated.resources.month_jan
import marky.feature.tasks.presentation.generated.resources.month_jul
import marky.feature.tasks.presentation.generated.resources.month_jun
import marky.feature.tasks.presentation.generated.resources.month_mar
import marky.feature.tasks.presentation.generated.resources.month_may
import marky.feature.tasks.presentation.generated.resources.month_nov
import marky.feature.tasks.presentation.generated.resources.month_oct
import marky.feature.tasks.presentation.generated.resources.month_sep
import marky.feature.tasks.presentation.generated.resources.weekday_friday
import marky.feature.tasks.presentation.generated.resources.weekday_monday
import marky.feature.tasks.presentation.generated.resources.weekday_saturday
import marky.feature.tasks.presentation.generated.resources.weekday_sunday
import marky.feature.tasks.presentation.generated.resources.weekday_thursday
import marky.feature.tasks.presentation.generated.resources.weekday_tuesday
import marky.feature.tasks.presentation.generated.resources.weekday_wednesday
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DayRoot(
    onBack: () -> Unit,
    onOpenTask: (String, String) -> Unit,
    viewModel: DayViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DayEvent.OpenTask -> onOpenTask(event.date, event.taskId)
        }
    }
    DayScreen(
        state = state,
        onBack = onBack,
        onToggle = { viewModel.onAction(DayAction.Toggle(it)) },
        onOpen = { onOpenTask(state.date, it) },
        onCreate = { viewModel.onAction(DayAction.Create) },
    )
}

@Composable
fun DayScreen(
    state: DayState,
    onBack: () -> Unit,
    onToggle: (String) -> Unit,
    onOpen: (String) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    icon = FieldIcons.Back,
                    contentDescription = stringResource(Res.string.cd_back),
                    onClick = onBack,
                )
            }
            if (state.isEmpty) {
                Text(
                    text = state.date.heading(state.today),
                    modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp),
                    style = FieldTypography.listTitle,
                    color = colors.ink,
                )
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(Res.string.empty_day_title),
                        message = stringResource(Res.string.empty_day_message),
                        icon = FieldIcons.Tasks,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 88.dp),
                ) {
                    item(key = "title") {
                        Text(
                            text = state.date.heading(state.today),
                            modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp),
                            style = FieldTypography.listTitle,
                            color = colors.ink,
                        )
                    }
                    items(state.tasks, key = { it.id }) { task ->
                        TaskRow(
                            text = task.firstLine,
                            done = task.done,
                            onToggle = { onToggle(task.id) },
                            onOpen = { onOpen(task.id) },
                            toggleDescription = stringResource(
                                if (task.done) Res.string.cd_mark_not_done else Res.string.cd_mark_done,
                            ),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                        )
                    }
                }
            }
        }
        CreateButton(
            onClick = onCreate,
            contentDescription = stringResource(Res.string.cd_new_task),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 28.dp),
        )
    }
}

@Composable
private fun String.heading(today: CalendarDay): String {
    val parsed = CalendarDay.parseIso(this)
    if (parsed == null) return this
    return when (val label = dayLabel(this, today)) {
        DayLabel.Today -> stringResource(Res.string.label_today)
        DayLabel.Tomorrow -> stringResource(Res.string.label_tomorrow)
        DayLabel.Yesterday -> stringResource(Res.string.label_yesterday)
        is DayLabel.NamedWeekday -> stringResource(label.weekday.dayName())
        is DayLabel.Full -> stringResource(
            Res.string.full_date,
            parsed.day,
            stringResource(parsed.month.monthName()),
            parsed.year,
        )
    }
}

private fun Weekday.dayName() = when (this) {
    Weekday.Monday -> Res.string.weekday_monday
    Weekday.Tuesday -> Res.string.weekday_tuesday
    Weekday.Wednesday -> Res.string.weekday_wednesday
    Weekday.Thursday -> Res.string.weekday_thursday
    Weekday.Friday -> Res.string.weekday_friday
    Weekday.Saturday -> Res.string.weekday_saturday
    Weekday.Sunday -> Res.string.weekday_sunday
}

private fun Int.monthName() = when (this) {
    1 -> Res.string.month_jan
    2 -> Res.string.month_feb
    3 -> Res.string.month_mar
    4 -> Res.string.month_apr
    5 -> Res.string.month_may
    6 -> Res.string.month_jun
    7 -> Res.string.month_jul
    8 -> Res.string.month_aug
    9 -> Res.string.month_sep
    10 -> Res.string.month_oct
    11 -> Res.string.month_nov
    else -> Res.string.month_dec
}

@Preview(name = "Populated", widthDp = 390, heightDp = 844)
@Composable
private fun DayPopulatedPreview() {
    FieldTheme { DayScreenPreview(sampleDay()) }
}

@Preview(name = "Populated, dark", widthDp = 390, heightDp = 844)
@Composable
private fun DayPopulatedDarkPreview() {
    FieldTheme(darkTheme = true) { DayScreenPreview(sampleDay()) }
}

@Preview(name = "Empty", widthDp = 390, heightDp = 844)
@Composable
private fun DayEmptyPreview() {
    FieldTheme { DayScreenPreview(DayState(date = "2026-12-09")) }
}

@Preview(name = "Empty, dark", widthDp = 390, heightDp = 844)
@Composable
private fun DayEmptyDarkPreview() {
    FieldTheme(darkTheme = true) { DayScreenPreview(DayState(date = "2026-12-09")) }
}

@Composable
private fun DayScreenPreview(state: DayState) {
    DayScreen(
        state = state.copy(today = CalendarDay(2026, 12, 8)),
        onBack = {},
        onToggle = {},
        onOpen = {},
        onCreate = {},
    )
}

private fun sampleDay(): DayState {
    return DayState(
        date = "2026-12-08",
        tasks = listOf(
            DayTaskUi("1", "Buy coffee beans", "Buy coffee beans\nThe riverside stall opens at eight.", false, 1),
            DayTaskUi("2", "Email Mara about the stall", "Email Mara about the stall", true, 2),
            DayTaskUi("3", "Pack the canvas bag", "Pack the canvas bag", false, 3),
            DayTaskUi("4", "Charge the camera", "Charge the camera", true, 4),
        ),
    )
}
