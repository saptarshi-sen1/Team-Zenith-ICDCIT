package com.teamzenith.potholedetector.ui.screens

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.teamzenith.potholedetector.ui.viewmodel.ReportUiState
import com.teamzenith.potholedetector.ui.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportPotholeScreen(
    onBack: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    
    // Camera Logic (Simplified using ActivityResult for brevity and reliability in this context)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        capturedBitmap = bitmap
    }
    
    // Location Logic (Mocked for this scope, normally use FusedLocationProvider)
    val currentLat = 28.7041
    val currentLng = 77.1025

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Report Pothole") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = uiState) {
                is ReportUiState.Idle -> {
                    if (capturedBitmap == null) {
                        Button(onClick = { cameraLauncher.launch(null) }) {
                            Text("Take Photo")
                        }
                    } else {
                        Image(
                            bitmap = capturedBitmap!!.asImageBitmap(),
                            contentDescription = "Captured Image",
                            modifier = Modifier
                                .size(200.dp)
                                .padding(bottom = 16.dp)
                        )
                        Button(onClick = { 
                            viewModel.submitReport(capturedBitmap!!, currentLat, currentLng) 
                        }) {
                            Text("Analyze & Submit")
                        }
                        TextButton(onClick = { capturedBitmap = null }) {
                            Text("Retake")
                        }
                    }
                }
                is ReportUiState.Analyzing -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Analyzing with Gemini...")
                }
                is ReportUiState.Success -> {
                    Text("Report Submitted!", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { 
                        viewModel.resetState()
                        onBack() 
                    }) {
                        Text("Done")
                    }
                }
                is ReportUiState.Error -> {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { viewModel.resetState() }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}
