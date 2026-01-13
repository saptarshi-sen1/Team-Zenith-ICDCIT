package com.teamzenith.potholedetector.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "pothole_reports")
data class PotholeReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Auto", "Manual"
    val severity: String, // "Low", "Medium", "High", "Critical" (Gemini output or Vibration data)
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null, // Path to local image
    val description: String? = null, // Gemini analysis
    val isSynced: Boolean = false,
    val userConfirmationCount: Int = 1
)
