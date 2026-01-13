package com.teamzenith.potholedetector.data

import android.graphics.Bitmap
import com.example.potholedetector.data.remote.Esp32Api // Fix import in real file if package differs
import com.teamzenith.potholedetector.data.local.PotholeDao
import com.teamzenith.potholedetector.data.local.PotholeReport
import com.teamzenith.potholedetector.data.remote.Esp32Api
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PotholeRepository @Inject constructor(
    private val dao: PotholeDao,
    private val esp32Api: Esp32Api,
    private val geminiHelper: GeminiHelper
) {
    val allReports: Flow<List<PotholeReport>> = dao.getAllReports()

    // ESP32: Poll for new events and save them locally
    suspend fun syncWithEsp32() {
        try {
            val events = esp32Api.getEvents()
            events.forEach { event ->
                // Basic logic to prevent duplicates could be added here
                val report = PotholeReport(
                    type = "Auto",
                    severity = if (event.severity > 0.8) "High" else "Medium",
                    latitude = 0.0, // GPS needed from phone in real sync
                    longitude = 0.0,
                    timestamp = event.timestamp
                )
                dao.insertReport(report)
            }
        } catch (e: Exception) {
            // Log error or handle offline state
            e.printStackTrace()
        }
    }

    // Manual Report with Gemini Analysis
    suspend fun createManualReport(bitmap: Bitmap, lat: Double, lng: Double) {
        // 1. Analyze with Gemini
        val analysis = geminiHelper.analyzePotholeImage(bitmap)
        
        // 2. Save to Local DB
        val report = PotholeReport(
            type = "Manual",
            severity = analysis.severity,
            latitude = lat,
            longitude = lng,
            description = analysis.description,
            imageUrl = "captured_image_path", // In real app, save bitmap to file and put path here
            isSynced = false
        )
        dao.insertReport(report)
    }
}
