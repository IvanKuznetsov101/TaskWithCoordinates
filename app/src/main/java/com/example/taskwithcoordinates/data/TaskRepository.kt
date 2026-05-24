package com.example.taskwithcoordinates.data


import com.example.taskwithcoordinatesapp.model.TaskItem
import com.example.taskwithcoordinates.data.api.TaskApiService
import com.example.taskwithcoordinates.data.local.TaskDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao,
    private val apiService: TaskApiService
) {
    fun getAllTasksFlow(): Flow<List<TaskItem>> = taskDao.getAllTasks()

    suspend fun addTask(task: TaskItem) = taskDao.insertTask(task)

    suspend fun updateTask(task: TaskItem) = taskDao.updateTask(task)

    suspend fun deleteTask(task: TaskItem) = taskDao.deleteTask(task)

    suspend fun fetchAndMergeRemoteTasks() {
        val remoteTasks = apiService.fetchRemoteTasks().tasks
        val localTasks = taskDao.getAllTasks().first()
        val localTasksMap = localTasks.associateBy { it.id }

        val mergedTasks = remoteTasks.map { remoteTask ->
            val localCopy = localTasksMap[remoteTask.id]
            if (localCopy != null) {
                remoteTask.copy(
                    isCompleted = localCopy.isCompleted,
                    updatedAt = localCopy.updatedAt
                )
            } else {
                remoteTask
            }
        }
        taskDao.insertTasks(mergedTasks)
    }
}