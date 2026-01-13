package com.teamzenith.potholedetector.data

import android.graphics.Bitmap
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
    suspend fun syncWithEsp32(lat: Double, lng: Double) {
        try {
            val response = esp32Api.getEvents()
            response.events.forEach { event ->
                // Map 'dip' to severity. Assuming negative dip means depth.
                // Example: -22 is deeper than -16.
                val depth = kotlin.math.abs(event.dip)
                val severity = when {
                    depth > 20 -> "Critical"
                    depth > 14 -> "High"
                    depth > 10 -> "Medium"
                    else -> "Low"
                }

                val report = PotholeReport(
                    type = "Auto",
                    severity = severity,
                    latitude = lat, // Use phone's GPS location
                    longitude = lng,
                    timestamp = System.currentTimeMillis() // Use current time of sync
                )
                dao.insertReport(report)
            }
        } catch (e: Exception) {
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
