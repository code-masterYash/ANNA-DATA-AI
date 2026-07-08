package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlertEntity
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val alertsList by viewModel.alerts.collectAsState()
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    var showReportDialog by remember { mutableStateOf(false) }

    // Dialog form fields
    var alertTitle by remember { mutableStateOf("") }
    var alertDescription by remember { mutableStateOf("") }
    var alertCrop by remember { mutableStateOf("") }
    var alertSeverity by remember { mutableStateOf("Warning") }

    // Radar pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val pulseRadiusScale by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseOutQuad),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseOutQuad),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Threat Radar") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = currentColors.background,
                    titleContentColor = currentColors.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Pre-populate with current farmer crop
                    alertCrop = activeFarmer?.crop ?: ""
                    showReportDialog = true
                },
                containerColor = ForestGreenLight,
                contentColor = Color.White,
                modifier = Modifier.testTag("report_threat_fab")
            ) {
                Icon(imageVector = Icons.Default.Campaign, contentDescription = "Report Threat")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
        ) {
            // Threat Radar Visual Canvas (Mimics Maps API without blocking dependencies)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = LightSurface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        
                        // Draw radar background concentric circles
                        drawCircle(color = Color(0x0F059669), radius = width * 0.45f)
                        drawCircle(color = Color(0x0F059669), radius = width * 0.3f)
                        drawCircle(color = Color(0x0F059669), radius = width * 0.15f)
                        
                        // Draw crosshair axes
                        drawLine(Color(0x1F059669), Offset(0f, height/2), Offset(width, height/2), strokeWidth = 1.dp.toPx())
                        drawLine(Color(0x1F059669), Offset(width/2, 0f), Offset(width/2, height), strokeWidth = 1.dp.toPx())
                        
                        // Center dot (Your location)
                        drawCircle(color = ForestGreenLight, radius = 6.dp.toPx())
                        
                        // Animated pulse wave expanding
                        drawCircle(
                            color = Color(0x33EF4444),
                            radius = width * 0.4f * pulseRadiusScale,
                            center = Offset(width * 0.3f, height * 0.4f)
                        )
                        
                        // Blinking active hot spots (Insect outbreaks)
                        drawCircle(
                            color = Color(0xFFEF4444).copy(alpha = pulseAlpha),
                            radius = 5.dp.toPx(),
                            center = Offset(width * 0.3f, height * 0.4f)
                        )
                        drawCircle(
                            color = Color(0xFFEF4444).copy(alpha = pulseAlpha),
                            radius = 4.dp.toPx(),
                            center = Offset(width * 0.7f, height * 0.65f)
                        )
                        drawCircle(
                            color = Color(0xFFF59E0B).copy(alpha = pulseAlpha),
                            radius = 4.dp.toPx(),
                            center = Offset(width * 0.6f, height * 0.25f)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Slate900.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Live Pest Radar: ${alertsList.size} active warnings in regional grid",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Text(
                text = "Community Safety Feeds",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 20.dp, bottom = 10.dp)
            )

            // Feed list
            if (alertsList.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No threats reported yet. Great news!", color = currentColors.onBackground.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(alertsList) { alert ->
                        AlertFeedCard(alert = alert)
                    }
                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }
        }

        // Report Threat Form Dialog
        if (showReportDialog) {
            AlertDialog(
                onDismissRequest = { showReportDialog = false },
                confirmButton = {
                    Button(
                        onClick = {
                            if (alertTitle.isNotBlank() && alertDescription.isNotBlank()) {
                                viewModel.submitCommunityAlert(
                                    title = alertTitle,
                                    description = alertDescription,
                                    crop = alertCrop,
                                    status = alertSeverity
                                )
                                showReportDialog = false
                                alertTitle = ""
                                alertDescription = ""
                            }
                        }
                    ) {
                        Text("Broadcast Threat")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showReportDialog = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Report Community Threat") },
                text = {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = alertTitle,
                            onValueChange = { alertTitle = it },
                            label = { Text("Threat Name (e.g. Stem Borer Outbreak)") },
                            modifier = Modifier.fillMaxWidth().testTag("threat_title_input")
                        )

                        OutlinedTextField(
                            value = alertCrop,
                            onValueChange = { alertCrop = it },
                            label = { Text("Affected Crop (e.g. Paddy)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Severity Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Severity: ", fontSize = 12.sp)
                            listOf("Critical", "Warning", "Info").forEach { level ->
                                val isSelected = alertSeverity == level
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { alertSeverity = level },
                                    label = { Text(level, fontSize = 11.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = alertDescription,
                            onValueChange = { alertDescription = it },
                            label = { Text("Threat Details & Symptoms") },
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun AlertFeedCard(alert: AlertEntity) {
    val currentColors = MaterialTheme.colorScheme
    val isCritical = alert.status.uppercase() == "CRITICAL"
    
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("alert_feed_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isCritical) Color(0xFFEF4444) else Color(0xFFF59E0B))
                    )
                    Text(
                        text = alert.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isCritical) Color(0xFFFEE2E2) else Color(0xFFFEF3C7))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = alert.status,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCritical) Color(0xFFB91C1C) else Color(0xFFB45309)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = alert.description,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Slate500
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = ForestGreenLight)
                    Text(text = alert.location, fontSize = 10.sp, color = Slate500)
                }
                Text(
                    text = "Reported by: ${alert.reporterName}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreenLight
                )
            }
        }
    }
}
