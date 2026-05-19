package com.example.taskwithcoordinatesapp.utils

import android.annotation.SuppressLint
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

object TimeUtils {
    @SuppressLint("SimpleDateFormat")
    private val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm")

    fun formatDateTime(isoString: String?): String {
        if (isoString == null) return "Дата не указана"
        return try {
            val localDateTime = LocalDateTime.parse(isoString)
            val millis = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            formatter.format(Date(millis))
        } catch (e: Exception) {
            isoString
        }
    }

    fun isoStringToMillis(isoString: String?): Long {
        if (isoString == null) return System.currentTimeMillis()
        return try {
            val localDateTime = LocalDateTime.parse(isoString)
            localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    fun millisToIsoString(millis: Long): String {
        val localDateTime = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(millis),
            ZoneId.systemDefault()
        )
        return localDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }
}