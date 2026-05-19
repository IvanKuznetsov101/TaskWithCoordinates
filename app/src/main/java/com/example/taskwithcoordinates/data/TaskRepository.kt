package com.example.taskwithcoordinates.data

import android.content.Context
import com.example.taskwithcoordinatesapp.model.TaskItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

class TaskRepository(context: Context) {

    private val sharedPrefs = context.getSharedPreferences("tasks_storage",
        Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "tasks_list"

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
}