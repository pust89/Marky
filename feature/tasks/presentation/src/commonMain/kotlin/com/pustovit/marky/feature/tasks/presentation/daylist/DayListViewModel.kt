package com.pustovit.marky.feature.tasks.presentation.daylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.feature.tasks.domain.DaySummary
import com.pustovit.marky.feature.tasks.domain.LocalDates
import com.pustovit.marky.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DayListViewModel(
    private val repository: TaskRepository,
    dates: LocalDates,
) : ViewModel() {
    private val today = dates.today()
    private val _state = MutableStateFlow(DayListState(today = today))
    val state = _state.asStateFlow()

    private val _events = Channel<DayListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.observeDays().collect { result ->
                if (result is Result.Success) {
                    val groups = groupDays(result.data, today)
                    _state.update {
                        it.copy(
                            todayRows = groups.today.toRows(),
                            upcoming = groups.upcoming.toRows(),
                            earlier = groups.earlier.toRows(),
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: DayListAction) {
        when (action) {
            is DayListAction.DatePicked -> open(action.day)
        }
    }

    private fun open(day: com.pustovit.marky.feature.tasks.domain.CalendarDay) {
        if (day < today) return
        viewModelScope.launch { _events.send(DayListEvent.OpenDay(day.toIso())) }
    }

    private fun List<DaySummary>.toRows(): List<DayRowUi> {
        return map { day ->
            DayRowUi(
                date = day.date,
                label = dayLabel(day.date, today),
                doneCount = day.doneCount,
                totalCount = day.totalCount,
            )
        }
    }
}
