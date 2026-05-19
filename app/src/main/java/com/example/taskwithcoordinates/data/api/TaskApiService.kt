package com.example.taskwithcoordinates.data.api

import com.example.taskwithcoordinates.model.TaskResponse
import com.example.taskwithcoordinatesapp.model.TaskItem
import retrofit2.http.GET

interface TaskApiService {
    @GET("tasks-with-coordinates")
    suspend fun fetchRemoteTasks(): TaskResponse
}