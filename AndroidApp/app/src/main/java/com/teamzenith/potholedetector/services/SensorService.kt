package com.teamzenith.potholedetector.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.teamzenith.potholedetector.R
import com.teamzenith.potholedetector.data.PotholeRepository
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

@AndroidEntryPoint
class SensorService : Service() {

    @Inject
    lateinit var repository: PotholeRepository

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var isRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startService()
            ACTION_STOP -> stopService()
        }
        return START_NOT_STICKY
    }

    private fun startService() {
        if (isRunning) return
        isRunning = true

        createNotificationChannel()
        val notification = createNotification("Monitoring Road Conditions...")
        startForeground(1, notification)

        // Start polling loop
        serviceScope.launch {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this@SensorService)
            
            while (isRunning) {
                // Get Location
                if (ContextCompat.checkSelfPermission(this@SensorService, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        if (location != null) {
                            serviceScope.launch {
                                // Sync with ESP32
                                repository.syncWithEsp32(location.latitude, location.longitude)
                                
                                // Logic to detect "Danger Zone" from recent reports would go here
                                // For now, we rely on repository sync
                            }
                        }
                    }
                }
                
                delay(5000) // Poll every 5 seconds
            }
        }
    }

    private fun stopService() {
        isRunning = false
        serviceJob.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Ride Monitoring",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(contentText: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pothole Detector Active")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Use default launcher icon if drawable missing
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val CHANNEL_ID = "sensor_service_channel"
    }
}
