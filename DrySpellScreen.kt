package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrySpellScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    // Environmental variables matching drought analysis
    val soilMoisture = 22f // critically low (below standard 40%)
    val temperature = 38.6f
    val humidity = 32
    val windSpeed = 16.4f // km/h
    val upcomingDryDays = 6
    val rainfallChance = 5 // %

    // Determine Drought risk tier
    val droughtRiskLevel = "CRITICAL"
    val riskBadgeColor = Color(0xFFEF4444)
    val riskBgColor = Color(0xFFFEF2F2)

    val alerts = listOf(
        "No rainfall expected for the next $upcomingDryDays days.",
        "High risk of atmospheric and soil drought.",
        "Deep root crop hydration required within 24 hours."
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Dry Spell Advisor", fontWeight = FontWeight.Bold) },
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
            // Critical Drought Risk Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = riskBgColor),
                    border = BorderStroke(1.dp, riskBadgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("dry_spell_risk_banner")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.Warning, tint = riskBadgeColor, contentDescription = "Drought Alert")
                                Text(
                                    text = "Drought & Dry Spell Risk Level",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = riskBadgeColor
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(riskBadgeColor)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = droughtRiskLevel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Warning: The micro-climate indicators for ${activeFarmer?.village ?: "Guntur"} show an imminent high-temperature arid cycle with severe moisture deficit.",
                            fontSize = 12.sp,
                            color = Color(0xFF7F1D1D),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Real-time weather telemetry inputs panel
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outlineVariant),
                    modifier = Modifier.fillMaxWidth().testTag("dry_spell_telemetry_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Aridity Telemetry Indices",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TelemetryMiniCard(
                                title = "Soil Moisture",
                                value = "$soilMoisture%",
                                status = "CRITICAL (<40%)",
                                color = Color(0xFFEF4444),
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMiniCard(
                                title = "Air Temp",
                                value = "$temperature°C",
                                status = "EXTREME",
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TelemetryMiniCard(
                                title = "Relative Humid.",
                                value = "$humidity%",
                                status = "DRY AIR",
                                color = Color(0xFF3B82F6),
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMiniCard(
                                title = "Wind Speed",
                                value = "$windSpeed km/h",
                                status = "MODERATE",
                                color = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // AI Generated Emergency alerts checklist
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outlineVariant),
                    modifier = Modifier.fillMaxWidth().testTag("dry_spell_alerts_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.NotificationsActive, tint = Color(0xFFF59E0B), contentDescription = null)
                            Text("Active Climatic Bulletins", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        alerts.forEachIndexed { index, alertText ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFEF3C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                }
                                Text(
                                    text = alertText,
                                    fontSize = 12.sp,
                                    color = currentColors.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Specific Mitigation Recommendations (Water Scheduling, Mulching, Drip, Crop Protection)
            item {
                Text(
                    text = "Aridity Mitigation Protocols",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentColors.onBackground.copy(alpha = 0.8f)
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DroughtMitigationCard(
                        title = "Water Scheduling Protocol",
                        instruction = "Irrigate strictly during early morning (4:00 AM - 7:00 AM) or late evening (6:00 PM - 9:00 PM) to avoid up to 40% losses due to solar evaporation.",
                        icon = Icons.Default.Schedule,
                        color = Color(0xFF3B82F6)
                    )

                    DroughtMitigationCard(
                        title = "Mulching Deployment",
                        instruction = "Apply a 4-inch layer of dry straw mulch or coconut husks around root centers. This retains residual soil moisture for an extra 4 days.",
                        icon = Icons.Default.Grass,
                        color = Color(0xFF10B981)
                    )

                    DroughtMitigationCard(
                        title = "Drip Irrigation Optimization",
                        instruction = "Reduce flow rates to 2 Litres/hour per dripper. Run the system for exactly 35 minutes twice a day to maintain optimal rhizosphere saturation.",
                        icon = Icons.Default.WaterDrop,
                        color = Color(0xFF06B6D4)
                    )

                    DroughtMitigationCard(
                        title = "Transpiration Protection Spray",
                        instruction = "Spray a 2% solution of Kaolin clay or Potassium nitrate. This forms a reflective film on crop leaves to reduce transpiration losses by 22%.",
                        icon = Icons.Default.WbSunny,
                        color = Color(0xFFEAB308)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun TelemetryMiniCard(
    title: String,
    value: String,
    status: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = color)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun DroughtMitigationCard(
    title: String,
    instruction: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, tint = color, contentDescription = null, modifier = Modifier.size(20.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = instruction,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
