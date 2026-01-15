package com.teamzenith.potholedetector.ui.screens

import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
package com.teamzenith.potholedetector.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.teamzenith.potholedetector.data.local.PotholeReport
import com.teamzenith.potholedetector.ui.viewmodel.AuthorityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorityDashboardScreen(
    onBack: () -> Unit,
    viewModel: AuthorityViewModel = hiltViewModel()
) {
    val reports by viewModel.allReports.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Admin (Verify)", "Govt (Repairs)")

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Authority Dashboard") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (selectedTab == 0) {
                AdminView(reports)
            } else {
                GovernmentView(reports)
            }
        }
    }
}

@Composable
fun AdminView(reports: List<PotholeReport>) {
    // Admin validates reports
    // Filter mainly Manual reports or Critical ones that need check
    val unverifiedReports = reports.filter { !it.isSynced || it.type == "Manual" }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Pending Verification", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
        
        if (unverifiedReports.isEmpty()) {
            Text("No pending reports.", color = Color.Gray)
        }
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(unverifiedReports) { report ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Type: ${report.type}", style = MaterialTheme.typography.labelMedium)
                        Text("Severity: ${report.severity}", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row {
                            Button(onClick = { /* Verify logic */ }, modifier = Modifier.weight(1f)) {
                                Text("Verify")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(onClick = { /* Reject logic */ }, modifier = Modifier.weight(1f)) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GovernmentView(reports: List<PotholeReport>) {
    // Govt monitors repairs
    // Sort by Severity (High/Critical first)
    val criticalReports = reports.filter { it.severity == "Critical" || it.severity == "High" }
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Priority Repairs Required", style = MaterialTheme.typography.titleMedium, color = Color.Red, modifier = Modifier.padding(bottom = 8.dp))
        
        if (criticalReports.isEmpty()) {
            Text("No critical road damage reported.", color = Color.Gray)
        }
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(criticalReports) { report ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Severity: ${report.severity}", style = MaterialTheme.typography.titleMedium, color = Color.Red)
                        }
                        Text("Loc: ${report.latitude.toFloat()}, ${report.longitude.toFloat()}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { /* Assign Repair Job */ }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                            Text("Assign Repair Team")
                        }
                    }
                }
            }
        }
    }
}
