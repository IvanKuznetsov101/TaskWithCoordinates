package com.example.taskwithcoordinatesapp.Utils

import android.annotation.SuppressLint
import java.text.SimpleDateFormat

import java.util.Date


object TimeUtils {
    @SuppressLint("SimpleDateFormat")
    val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm")

    fun formatDateTime(timeMillis: Long): String {
        return formatter.format(Date(timeMillis))
    }
}