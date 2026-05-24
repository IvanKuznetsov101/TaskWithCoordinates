package com.example.taskwithcoordinates.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.taskwithcoordinates.utils.UUIDConverter
import com.example.taskwithcoordinatesapp.model.TaskItem

@Database(entities = [TaskItem::class], version = 1, exportSchema = false)
@TypeConverters(UUIDConverter::class)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}