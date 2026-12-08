package com.pustovit.marky.feature.tasks.presentation.day

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.feature.tasks.domain.LocalDates
import com.pustovit.marky.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DayViewModel(
    private val repository: TaskRepository,
    dates: LocalDates,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val date = savedStateHandle.get<String>(DATE).orEmpty()
    private val _state = MutableStateFlow(DayState(date = date, today = dates.today()))
    val state = _state.asStateFlow()

    private val _events = Channel<DayEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.observeTasks(date).collect { result ->
                if (result is Result.Success) {
                    _state.update {
                        it.copy(
                            tasks = result.data.map { task ->
                                DayTaskUi(
                                    id = task.id,
                                    firstLine = task.text.substringBefore('\n'),
                                    text = task.text,
                                    done = task.done,
                                    createdAtEpochMillis = task.createdAtEpochMillis,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: DayAction) {
        when (action) {
            is DayAction.Toggle -> toggle(action.id)
            DayAction.Create -> viewModelScope.launch {
                _events.send(DayEvent.OpenTask(date = date, taskId = ""))
            }
        }
    }

    private fun toggle(id: String) {
        val task = _state.value.tasks.find { it.id == id } ?: return
        viewModelScope.launch {
            withContext(NonCancellable) {
                repository.upsert(
                    Task(
                        id = task.id,
                        date = date,
                        text = task.text,
                        done = !task.done,
                        createdAtEpochMillis = task.createdAtEpochMillis,
                    ),
                )
            }
        }
    }

    companion object {
        const val DATE = "date"
    }
}
