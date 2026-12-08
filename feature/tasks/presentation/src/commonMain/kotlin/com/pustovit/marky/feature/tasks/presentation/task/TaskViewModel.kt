package com.pustovit.marky.feature.tasks.presentation.task

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TaskViewModel(
    private val repository: TaskRepository,
    private val savedStateHandle: SavedStateHandle,
    private val clock: TaskClock,
    private val ids: TaskIds,
) : ViewModel() {
    private val date = savedStateHandle.get<String>(DATE).orEmpty()
    private val _state = MutableStateFlow(TaskEditorState())
    val state = _state.asStateFlow()

    private val _events = Channel<TaskEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val writes = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var persistedId: String? = null
    private var createdAt: Long = 0
    private var done: Boolean = false
    private var removed = false

    init {
        val routeId = savedStateHandle.get<String>(TASK_ID).orEmpty()
        if (savedStateHandle.contains(DRAFT)) {
            persistedId = savedStateHandle.get<String>(PERSISTED_ID) ?: routeId.takeIf { it.isNotEmpty() }
            createdAt = savedStateHandle.get<Long>(CREATED_AT) ?: 0
            done = savedStateHandle.get<Boolean>(DONE) == true
            val text = savedStateHandle.get<String>(DRAFT).orEmpty()
            _state.update {
                it.copy(
                    text = text,
                    selectionStart = (savedStateHandle.get<Int>(SELECTION_START) ?: text.length)
                        .coerceIn(0, text.length),
                    selectionEnd = (savedStateHandle.get<Int>(SELECTION_END) ?: text.length)
                        .coerceIn(0, text.length),
                    ready = true,
                )
            }
        } else if (routeId.isEmpty()) {
            _state.update { it.copy(ready = true) }
        } else {
            viewModelScope.launch { load(routeId) }
        }
    }

    fun onAction(action: TaskAction) {
        when (action) {
            is TaskAction.TextChanged -> updateText(action.text, action.selectionStart, action.selectionEnd)
            is TaskAction.SelectionChanged -> {
                _state.update {
                    it.copy(
                        selectionStart = action.start.coerceIn(0, it.text.length),
                        selectionEnd = action.end.coerceIn(0, it.text.length),
                    )
                }
                remember()
            }
            TaskAction.DeleteClicked -> _state.update { it.copy(confirmDelete = true) }
            TaskAction.DeleteDismissed -> _state.update { it.copy(confirmDelete = false) }
            TaskAction.DeleteConfirmed -> delete()
            TaskAction.Save -> save()
        }
    }

    override fun onCleared() {
        if (!removed) {
            writes.launch {
                try {
                    persist()
                } finally {
                    writes.cancel()
                }
            }
        } else {
            writes.cancel()
        }
    }

    private suspend fun load(id: String) {
        when (val result = repository.getTask(id)) {
            is Result.Success -> {
                val task = result.data
                persistedId = task?.id ?: id
                createdAt = task?.createdAtEpochMillis ?: 0
                done = task?.done == true
                val text = task?.text.orEmpty()
                _state.update {
                    it.copy(
                        text = text,
                        selectionStart = text.length,
                        selectionEnd = text.length,
                        ready = true,
                    )
                }
                remember()
            }
            is Result.Error -> _state.update { it.copy(ready = true) }
        }
    }

    private fun updateText(text: String, start: Int, end: Int) {
        _state.update {
            it.copy(
                text = text,
                selectionStart = start.coerceIn(0, text.length),
                selectionEnd = end.coerceIn(0, text.length),
            )
        }
        remember()
    }

    private fun save() {
        writes.launch { persist() }
    }

    private suspend fun persist() {
        if (removed) return
        val text = _state.value.text
        val existing = persistedId
        val task = if (existing == null) {
            if (text.isBlank()) return
            val id = ids.next()
            val at = clock.nowMillis()
            persistedId = id
            createdAt = at
            done = false
            remember()
            Task(
                id = id,
                date = date,
                text = text,
                done = false,
                createdAtEpochMillis = at,
            )
        } else {
            Task(
                id = existing,
                date = date,
                text = text,
                done = done,
                createdAtEpochMillis = createdAt,
            )
        }
        withContext(NonCancellable) {
            repository.upsert(task)
        }
    }

    private fun delete() {
        val id = persistedId
        removed = true
        if (id == null) {
            viewModelScope.launch { _events.send(TaskEditorEvent.Close) }
            return
        }
        viewModelScope.launch {
            withContext(NonCancellable) { repository.delete(id) }
            _events.send(TaskEditorEvent.Close)
        }
    }

    private fun remember() {
        val current = _state.value
        savedStateHandle[DRAFT] = current.text
        savedStateHandle[SELECTION_START] = current.selectionStart
        savedStateHandle[SELECTION_END] = current.selectionEnd
        savedStateHandle[PERSISTED_ID] = persistedId
        savedStateHandle[CREATED_AT] = createdAt
        savedStateHandle[DONE] = done
    }

    companion object {
        const val DATE = "date"
        const val TASK_ID = "taskId"
        private const val DRAFT = "draft"
        private const val SELECTION_START = "selectionStart"
        private const val SELECTION_END = "selectionEnd"
        private const val PERSISTED_ID = "persistedId"
        private const val CREATED_AT = "createdAt"
        private const val DONE = "done"
    }
}
