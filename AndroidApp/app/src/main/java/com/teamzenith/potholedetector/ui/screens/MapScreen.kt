package com.teamzenith.potholedetector.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.teamzenith.potholedetector.data.local.PotholeReport
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon

@Composable
fun MapScreen(
    reports: List<PotholeReport>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Initialize OSMDroid configuration
    remember {
        Configuration.getInstance().load(
            context,
            androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
        )
    }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(15.0)
                
                // Default center (e.g. city center, or user location if available)
                controller.setCenter(GeoPoint(20.2961, 85.8245)) // Bhubaneswar (KIIT area)
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            
            // Add Markers for Reports
            reports.forEach { report ->
                val marker = Marker(mapView)
                marker.position = GeoPoint(report.latitude, report.longitude)
                marker.title = "${report.severity} Severity"
                marker.snippet = report.description ?: "Detected Pothole"
                
                // Color code markers (simulated by icon or text)
                // In real app, set icon drawable based on severity
                
                mapView.overlays.add(marker)
            }
            
            // Simple "Heatmap" visualization (Circles)
            // OSMDroid doesn't have built-in HeatmapOverlay without extra libs, 
            // so we simulate with semi-transparent circles (Polygons)
            reports.forEach { report ->
                val circle = Polygon()
                circle.points = Polygon.pointsAsCircle(GeoPoint(report.latitude, report.longitude), 20.0) // 20m radius
                
                val color = when(report.severity) {
                    "Critical" -> 0x55FF0000 // Red with alpha
                    "High" -> 0x55FFA500
                    "Medium" -> 0x55FFFF00
                    else -> 0x5500FF00
                }.toInt()
                
                circle.fillPaint.color = color
                circle.outlinePaint.color = color
                
                mapView.overlays.add(circle)
            }
            
            mapView.invalidate()
        },
        modifier = modifier.fillMaxSize()
    )
    
    DisposableEffect(Unit) {
        onDispose {
            // Cleanup if needed
        }
    }
}
