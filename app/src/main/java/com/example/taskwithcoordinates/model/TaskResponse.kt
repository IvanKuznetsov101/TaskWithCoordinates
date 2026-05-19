package com.example.taskwithcoordinates.model

import com.example.taskwithcoordinatesapp.model.TaskItem
import com.google.gson.annotations.SerializedName

data class TaskResponse(
    @SerializedName("tasks")
    val tasks: List<TaskItem>
)