package com.example.taskwithcoordinates.location

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.taskwithcoordinates.MainActivity
import com.example.taskwithcoordinates.data.TaskRepository // Наш репозиторий
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class LocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private val radiusMeters = 500.0
    @Inject
    lateinit var repository: TaskRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val triggeredTaskIds = mutableSetOf<java.util.UUID>()

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                serviceScope.launch {
                    for (location in result.locations) {
                        evaluateDistanceToTasks(location)
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannels()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    PERSISTENT_ID,
                    buildPersistentNotification(),
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(PERSISTENT_ID, buildPersistentNotification())
            }
            requestLocationUpdates()
        } catch (e: SecurityException) {
            e.printStackTrace()
            stopSelf()
        }
        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun requestLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, TimeUnit.SECONDS.toMillis(10))
            .setMinUpdateIntervalMillis(TimeUnit.SECONDS.toMillis(5))
            .build()
        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    private suspend fun evaluateDistanceToTasks(currentLocation: Location) {
        try {
            val allTasksFromDb = repository.getAllTasksFlow().first()

            val activeTasks = allTasksFromDb.filter { !it.isCompleted }

            for (task in activeTasks) {
                val distanceResults = FloatArray(1)

                Location.distanceBetween(
                    currentLocation.latitude, currentLocation.longitude,
                    task.latitude, task.longitude,
                    distanceResults
                )
                val distance = distanceResults[0]

                if (distance <= radiusMeters) {
                    if (!triggeredTaskIds.contains(task.id)) {
                        withContext(Dispatchers.Main) {
                            triggerTaskNotification(task.title, distance.toInt())
                        }
                        triggeredTaskIds.add(task.id)
                    }
                } else {
                    triggeredTaskIds.remove(task.id)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun buildPersistentNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, TRACKING_CHANNEL)
            .setContentTitle("Поиск задач рядом")
            .setContentText("Сканируем ваши задачи в фоновом режиме...")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun triggerTaskNotification(taskTitle: String, distance: Int) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL)
            .setContentTitle("Задача совсем близко!")
            .setContentText("Вы в $distance метрах от точки: \"$taskTitle\"")
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(ALERT_ID, notification)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val trackingChan = NotificationChannel(TRACKING_CHANNEL, "Фоновый трекинг", NotificationManager.IMPORTANCE_LOW)
            val alertChan = NotificationChannel(ALERT_CHANNEL, "Уведомления о задачах", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(trackingChan)
            manager.createNotificationChannel(alertChan)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val TRACKING_CHANNEL = "tracking_channel"
        const val ALERT_CHANNEL = "alert_channel"
        const val PERSISTENT_ID = 2001
        const val ALERT_ID = 2002
    }
}