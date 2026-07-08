package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SatelliteScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    var selectedTimelineIndex by remember { mutableStateOf(0) }
    val timelineWeeks = listOf("Current Week", "1 Week Ago", "2 Weeks Ago", "3 Weeks Ago")

    // Dynamic data matching the timeline weeks
    val ndviValues = listOf(0.78f, 0.81f, 0.76f, 0.64f)
    val moistureIndices = listOf(0.41f, 0.44f, 0.48f, 0.35f)
    val canopyTemps = listOf("29.4°C", "28.1°C", "27.8°C", "31.2°C")
    val stressLevels = listOf("OPTIMAL (15%)", "EXCELLENT (10%)", "STABLE (20%)", "STRESSED (38%)")
    val stressColors = listOf(Color(0xFF10B981), Color(0xFF10B981), Color(0xFF10B981), Color(0xFFEF4444))

    val currentNdvi = ndviValues[selectedTimelineIndex]
    val currentMoisture = moistureIndices[selectedTimelineIndex]
    val currentTemp = canopyTemps[selectedTimelineIndex]
    val currentStress = stressLevels[selectedTimelineIndex]
    val currentStressColor = stressColors[selectedTimelineIndex]

    // GEE Simulated AI Analysis Report based on selected index
    val aiExplanation = when (selectedTimelineIndex) {
        0 -> "Vegetation health is at 78% (optimal density). Canopy temperature is stable at 29.4°C, suggesting adequate moisture transpiring from leaves."
        1 -> "Peak biomass detected at 81% NDVI due to the post-rain nitrogen flush. Vegetation health is optimal across 98% of the plot boundaries."
        2 -> "Water saturation is steady at 48%. Growth is progressing uniformly. Minor nitrogen deficiency starting to show in the north-east zone."
        3 -> "Vegetation health decreased by 18% during this period due to mild dry-spell water stress. Soil moisture fell to 35%."
        else -> ""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Satellite GIS Monitor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Refresh */ }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh Map Data")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = currentColors.background,
                    titleContentColor = currentColors.onBackground
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Satellite Integration Headers
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // dark tech background
                    modifier = Modifier.fillMaxWidth().testTag("satellite_header_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.Public, tint = Color(0xFF38BDF8), contentDescription = null)
                                Text("Sentinel-2 Ground Node Sync", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0284C7))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("GEE Engine", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tracking Lat/Long Coordinates (${activeFarmer?.latitude ?: 16.3}, ${activeFarmer?.longitude ?: 80.4}) via multispectral band signatures.",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Interactive Heatmap Canvas Overlay representing Sentinel-2 Band Analysis
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("satellite_map_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Interactive NDVI Farm Heatmap",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Canvas drawing representing Farm layout
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw farm perimeter grid
                                val width = size.width
                                val height = size.height

                                // Draw boundaries (grid lines representing mock GEE bands)
                                drawRect(
                                    color = Color(0xFF334155),
                                    topLeft = Offset(10f, 10f),
                                    size = Size(width - 20f, height - 20f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                                )

                                // Draw healthy Green biomass area
                                drawCircle(
                                    color = Color(0xFF10B981).copy(alpha = if (selectedTimelineIndex == 3) 0.4f else 0.75f),
                                    radius = width * 0.28f,
                                    center = Offset(width * 0.35f, height * 0.5f)
                                )

                                // Draw moderate Yellow stress area
                                drawCircle(
                                    color = Color(0xFFF59E0B).copy(alpha = 0.6f),
                                    radius = width * 0.15f,
                                    center = Offset(width * 0.7f, height * 0.45f)
                                )

                                // Draw critical Red dehydrated zone
                                drawCircle(
                                    color = Color(0xFFEF4444).copy(alpha = if (selectedTimelineIndex == 3) 0.8f else 0.3f),
                                    radius = width * 0.08f,
                                    center = Offset(width * 0.8f, height * 0.7f)
                                )
                            }

                            // Interactive Overlays
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LegendItem(name = "Healthy Canopy (NDVI > 0.7)", color = Color(0xFF10B981))
                                LegendItem(name = "Moderate (NDVI 0.4 - 0.7)", color = Color(0xFFF59E0B))
                                LegendItem(name = "Dry / Stressed (NDVI < 0.4)", color = Color(0xFFEF4444))
                            }

                            // Compass/HUD Overlay
                            Text(
                                text = "N ↑\nSentinel-2 Orbit Node 9B",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Timeline selection tabs representing "Allow comparison between previous weeks"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            timelineWeeks.forEachIndexed { index, title ->
                                val isSelected = index == selectedTimelineIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isSelected) currentColors.primary else currentColors.onSurface.copy(alpha = 0.05f)
                                        )
                                        .clickable { selectedTimelineIndex = index }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) currentColors.onPrimary else currentColors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Google Earth Engine Analytics Dashboard Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SatelliteMetricCard(
                        title = "Vegetation (NDVI)",
                        value = currentNdvi.toString(),
                        subtitle = "Target > 0.75",
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    SatelliteMetricCard(
                        title = "Moisture Index (NDWI)",
                        value = "${Math.round(currentMoisture * 100)}%",
                        subtitle = "Leaf saturation",
                        color = Color(0xFF3B82F6),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SatelliteMetricCard(
                        title = "Canopy Temperature",
                        value = currentTemp,
                        subtitle = "Leaf thermal state",
                        color = Color(0xFFEC4899),
                        modifier = Modifier.weight(1f)
                    )
                    SatelliteMetricCard(
                        title = "Biomass Stress",
                        value = currentStress,
                        subtitle = "Health threshold",
                        color = currentStressColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // GEE Artificial Intelligence Explanation Section
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("satellite_ai_explanation_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.AutoAwesome, tint = Color(0xFF8B5CF6), contentDescription = null)
                            Text("Google Cloud GEE Artificial Intelligence", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = aiExplanation,
                            fontSize = 12.sp,
                            color = currentColors.onSurfaceVariant.copy(alpha = 0.9f),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF2F2))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Advisory: North-East patch shows canopy dry stress. Increase drip irrigation cycle by 15 mins to avert crop yield reduction.",
                                fontSize = 11.sp,
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun LegendItem(name: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Text(text = name, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SatelliteMetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 9.sp, color = Slate500)
        }
    }
}
