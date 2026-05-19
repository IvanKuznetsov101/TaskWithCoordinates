package com.example.taskwithcoordinates.data

import android.content.Context
import com.example.taskwithcoordinatesapp.model.TaskItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit
import com.example.taskwithcoordinates.data.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(context: Context) {

    private val sharedPrefs = context.getSharedPreferences("tasks_storage",
        Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "tasks_list"
    private val apiService = RetrofitClient.apiService

    fun getTasks(): List<TaskItem> {
        val json = sharedPrefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<TaskItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addTask(task: TaskItem) {
        val currentTasks = getTasks().toMutableList()
        currentTasks.add(task)
        saveToPrefs(currentTasks)
    }

    fun updateTask(task: TaskItem) {
        val currentTasks = getTasks().toMutableList()
        val index = currentTasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            currentTasks[index] = task
            saveToPrefs(currentTasks)
        }
    }

    fun deleteTask(task: TaskItem) {
        val currentTasks = getTasks().toMutableList()
        currentTasks.removeAll { it.id == task.id }
        saveToPrefs(currentTasks)
    }

    fun saveToPrefs(tasks: List<TaskItem>) {
        val json = gson.toJson(tasks)
        sharedPrefs.edit { putString(key, json) }
    }
    suspend fun fetchAndMergeRemoteTasks() = withContext(Dispatchers.IO) {
        val remoteTasks = apiService.fetchRemoteTasks().tasks

        val localTasks = getTasks()
        val localTasksMap = localTasks.associateBy { it.id }

        val mergedTasks = remoteTasks.map { remoteTask ->
            val localCopy = localTasksMap[remoteTask.id]
            if (localCopy != null) {
                remoteTask.copy(
                    isCompleted = localCopy.isCompleted,
                    updatedAt = localCopy.updatedAt)
            } else {
                remoteTask
            }
        }.toMutableList()

        val remoteIds = remoteTasks.map { it.id }.toSet()
        val purelyLocalTasks = localTasks.filter { it.id !in remoteIds }
        mergedTasks.addAll(purelyLocalTasks)

        saveToPrefs(mergedTasks)
    }
}