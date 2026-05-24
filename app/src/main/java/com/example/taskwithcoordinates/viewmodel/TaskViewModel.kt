package com.example.taskwithcoordinatesapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskwithcoordinates.data.TaskRepository
import com.example.taskwithcoordinatesapp.model.TaskItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

enum class SortOrder { DATE_DESC, DATE_ASC }
enum class FilterStatus { ALL, COMPLETED, ACTIVE }

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents: SharedFlow<String> = _errorEvents
    private val _sortOrder = MutableStateFlow(SortOrder.DATE_DESC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder

    private val _filterStatus = MutableStateFlow(FilterStatus.ALL)
    val filterStatus: StateFlow<FilterStatus> = _filterStatus
    val tasks: StateFlow<List<TaskItem>> = combine(
        repository.getAllTasksFlow(),
        _sortOrder,
        _filterStatus
    ) { tasksList, sort, filter ->
        var result = tasksList

        result = when (filter) {
            FilterStatus.COMPLETED -> result.filter { it.isCompleted }
            FilterStatus.ACTIVE -> result.filter { !it.isCompleted }
            FilterStatus.ALL -> result
        }

        result = when (sort) {
            SortOrder.DATE_ASC -> result.sortedBy { it.datetime }
            SortOrder.DATE_DESC -> result.sortedByDescending { it.datetime }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshTasksManually()
    }

    fun setFilter(status: FilterStatus) { _filterStatus.value = status }
    fun setSortOrder(order: SortOrder) { _sortOrder.value = order }

    fun addTask(title: String, description: String, datetime: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val currentFormattedTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            val newTask = TaskItem(
                id = UUID.randomUUID(), title = title, description = description,
                datetime = datetime, latitude = latitude, longitude = longitude,
                updatedAt = currentFormattedTime, isCompleted = false
            )
            repository.addTask(newTask)
        }
    }

    fun updateTask(id: UUID, title: String, description: String, datetime: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val taskToUpdate = repository.getAllTasksFlow().first().find { it.id == id } ?: return@launch
            val updatedTask = taskToUpdate.copy(
                title = title, description = description, datetime = datetime,
                latitude = latitude, longitude = longitude,
                updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            )
            repository.updateTask(updatedTask)
        }
    }

    fun toggleTaskCompletion(id: UUID) {
        viewModelScope.launch {
            val taskToToggle = repository.getAllTasksFlow().first().find { it.id == id } ?: return@launch
            repository.updateTask(taskToToggle.copy(isCompleted = !taskToToggle.isCompleted))
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun refreshTasksManually() {
        viewModelScope.launch {
            try {
                repository.fetchAndMergeRemoteTasks()
            } catch (e: Exception) {
                _errorEvents.emit("Ошибка обновления: ${e.message}")
            }
        }
    }
}