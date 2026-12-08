package com.pustovit.marky.feature.tasks.presentation.daylist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.CreateButton
import com.pustovit.marky.core.designsystem.component.DayRow
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.presentation.ui.ObserveAsEvents
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.domain.Weekday
import com.pustovit.marky.feature.tasks.presentation.picker.rememberDatePicker
import marky.feature.tasks.presentation.generated.resources.Res
import marky.feature.tasks.presentation.generated.resources.cd_choose_date
import marky.feature.tasks.presentation.generated.resources.empty_days_message
import marky.feature.tasks.presentation.generated.resources.empty_days_title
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
import marky.feature.tasks.presentation.generated.resources.section_earlier
import marky.feature.tasks.presentation.generated.resources.section_today
import marky.feature.tasks.presentation.generated.resources.section_upcoming
import marky.feature.tasks.presentation.generated.resources.task_count
import marky.feature.tasks.presentation.generated.resources.tasks_title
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
fun DayListRoot(
    onDayClick: (String) -> Unit,
    viewModel: DayListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is DayListEvent.OpenDay -> onDayClick(event.date)
        }
    }
    val picker = rememberDatePicker(minimum = state.today) { day ->
        viewModel.onAction(DayListAction.DatePicked(day))
    }
    DayListScreen(
        state = state,
        onDayClick = onDayClick,
        onCreateClick = { picker.launch() },
    )
}

@Composable
fun DayListScreen(
    state: DayListState,
    onDayClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        if (state.isEmpty) {
            Column(modifier = Modifier.fillMaxSize()) {
                TasksTitle()
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(Res.string.empty_days_title),
                        message = stringResource(Res.string.empty_days_message),
                        icon = FieldIcons.Tasks,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                item(key = "header") { TasksTitle() }
                if (state.todayRows.isNotEmpty()) {
                    item(key = "today-label") { SectionLabel(stringResource(Res.string.section_today)) }
                    itemsIndexed(state.todayRows, key = { _, row -> row.date }) { index, row ->
                        DayListRow(row, index == state.todayRows.lastIndex, onDayClick)
                    }
                }
                if (state.upcoming.isNotEmpty()) {
                    item(key = "upcoming-label") { SectionLabel(stringResource(Res.string.section_upcoming)) }
                    itemsIndexed(state.upcoming, key = { _, row -> row.date }) { index, row ->
                        DayListRow(row, index == state.upcoming.lastIndex, onDayClick)
                    }
                }
                if (state.earlier.isNotEmpty()) {
                    item(key = "earlier-label") { SectionLabel(stringResource(Res.string.section_earlier)) }
                    itemsIndexed(state.earlier, key = { _, row -> row.date }) { index, row ->
                        DayListRow(row, index == state.earlier.lastIndex, onDayClick)
                    }
                }
            }
        }
        CreateButton(
            onClick = onCreateClick,
            contentDescription = stringResource(Res.string.cd_choose_date),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp),
        )
    }
}

@Composable
private fun TasksTitle() {
    val colors = LocalFieldColors.current
    Text(
        text = stringResource(Res.string.tasks_title),
        modifier = Modifier.padding(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp),
        style = FieldTypography.listTitle,
        color = colors.ink,
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 8.dp),
        style = FieldTypography.sectionLabel,
    )
}

@Composable
private fun DayListRow(
    row: DayRowUi,
    isLast: Boolean,
    onDayClick: (String) -> Unit,
) {
    DayRow(
        label = row.label.text(),
        count = stringResource(Res.string.task_count, row.doneCount, row.totalCount),
        onClick = { onDayClick(row.date) },
        modifier = Modifier.padding(
            start = 16.dp,
            end = 16.dp,
            bottom = if (isLast) 0.dp else 10.dp,
        ),
    )
}

@Composable
private fun DayLabel.text(): String {
    return when (this) {
        DayLabel.Today -> stringResource(Res.string.label_today)
        DayLabel.Tomorrow -> stringResource(Res.string.label_tomorrow)
        DayLabel.Yesterday -> stringResource(Res.string.label_yesterday)
        is DayLabel.NamedWeekday -> stringResource(weekday.label())
        is DayLabel.Full -> stringResource(
            Res.string.full_date,
            day.day,
            stringResource(day.month.monthLabel()),
            day.year,
        )
    }
}

private fun Weekday.label() = when (this) {
    Weekday.Monday -> Res.string.weekday_monday
    Weekday.Tuesday -> Res.string.weekday_tuesday
    Weekday.Wednesday -> Res.string.weekday_wednesday
    Weekday.Thursday -> Res.string.weekday_thursday
    Weekday.Friday -> Res.string.weekday_friday
    Weekday.Saturday -> Res.string.weekday_saturday
    Weekday.Sunday -> Res.string.weekday_sunday
}

private fun Int.monthLabel() = when (this) {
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
private fun DayListPopulatedPreview() {
    FieldTheme { DayListPreview(sampleDays()) }
}

@Preview(name = "Populated, dark", widthDp = 390, heightDp = 844)
@Composable
private fun DayListPopulatedDarkPreview() {
    FieldTheme(darkTheme = true) { DayListPreview(sampleDays()) }
}

@Preview(name = "Empty", widthDp = 390, heightDp = 844)
@Composable
private fun DayListEmptyPreview() {
    FieldTheme { DayListPreview(DayListState(today = CalendarDay(2026, 12, 8))) }
}

@Preview(name = "Empty, dark", widthDp = 390, heightDp = 844)
@Composable
private fun DayListEmptyDarkPreview() {
    FieldTheme(darkTheme = true) { DayListPreview(DayListState(today = CalendarDay(2026, 12, 8))) }
}

@Composable
private fun DayListPreview(state: DayListState) {
    val colors = LocalFieldColors.current
    Column(modifier = Modifier.fillMaxSize().background(colors.bg)) {
        DayListScreen(
            state = state,
            onDayClick = {},
            onCreateClick = {},
            modifier = Modifier.weight(1f),
        )
        MainTabBar(selected = MainTab.Tasks, onTasksClick = {}, onNotesClick = {}, onWeatherClick = {})
    }
}

private fun sampleDays(): DayListState {
    val today = CalendarDay(2026, 12, 8)
    return DayListState(
        today = today,
        todayRows = listOf(DayRowUi("2026-12-08", DayLabel.Today, doneCount = 3, totalCount = 5)),
        upcoming = listOf(
            DayRowUi("2026-12-09", DayLabel.Tomorrow, doneCount = 0, totalCount = 2),
            DayRowUi("2026-12-10", DayLabel.NamedWeekday(Weekday.Thursday), doneCount = 1, totalCount = 1),
        ),
        earlier = listOf(
            DayRowUi("2026-12-07", DayLabel.Yesterday, doneCount = 2, totalCount = 4),
            DayRowUi("2026-12-01", DayLabel.NamedWeekday(Weekday.Tuesday), doneCount = 4, totalCount = 4),
        ),
    )
}
