package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.FarmerEntity
import com.example.ui.FarmViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FarmViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val farmersList by viewModel.farmers.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()
    val alertsList by viewModel.alerts.collectAsState()

    var showFarmerSelector by remember { mutableStateOf(false) }

    val currentThemeColors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(currentThemeColors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Column {
                            Text(
                                text = "ANNA-DATA AI",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp,
                                color = currentThemeColors.primary
                            )
                            Text(
                                text = "Your Farm's Digital Twin",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = currentThemeColors.onSurface.copy(alpha = 0.7f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                },
                actions = {
                    // Profile Switcher Quick Action
                    IconButton(onClick = { showFarmerSelector = true }) {
                        Icon(
                            imageVector = Icons.Default.SwitchAccount,
                            contentDescription = "Switch Farmer Twin",
                            tint = currentThemeColors.primary
                        )
                    }
                    // Theme Switcher Quick Action
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (viewModel.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = currentThemeColors.background,
                    titleContentColor = currentThemeColors.onBackground
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(currentThemeColors.background)
                .padding(innerPadding)
        ) {
            activeFarmer?.let { farmer ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Farmer Overview Card
                    item {
                        FarmerHeroCard(farmer = farmer, onSwitchClick = { showFarmerSelector = true })
                    }

                    // 2. Twin Health Score & Quick Indicators
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HealthScoreCard(
                                score = farmer.healthScore,
                                modifier = Modifier.weight(1.2f)
                            )
                            
                            QuickIndicatorsColumn(
                                farmer = farmer,
                                modifier = Modifier.weight(1.0f)
                            )
                        }
                    }

                    // 3. AI Predictive Insights Snippet
                    item {
                        AIPredictionCard(
                            recommendation = farmer.aiRecommendations,
                            onExploreTwin = { onNavigate("twin") }
                        )
                    }

                    // 4. Quick Action Grid
                    item {
                        Text(
                            text = "AI Smart Control Centre",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentThemeColors.onBackground.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Digital Twin",
                                    icon = Icons.Default.SettingsSuggest,
                                    description = "Visual state & models",
                                    color = Color(0xFF10B981),
                                    onClick = { onNavigate("twin") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "AI Assistant",
                                    icon = Icons.Default.Chat,
                                    description = "Ask in English/Telugu",
                                    color = Color(0xFF06B6D4),
                                    onClick = { onNavigate("assistant") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Crop Scanner",
                                    icon = Icons.Default.Camera,
                                    description = "Scan leaves for disease",
                                    color = Color(0xFFE11D48),
                                    onClick = { onNavigate("disease") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Weather Radar",
                                    icon = Icons.Default.WbSunny,
                                    description = "Forecast & irrigation rules",
                                    color = Color(0xFFD97706),
                                    onClick = { onNavigate("weather") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Safety Alerts",
                                    icon = Icons.Default.Warning,
                                    description = "Report & track hazards",
                                    color = Color(0xFFF59E0B),
                                    onClick = { onNavigate("alerts") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Digital Card",
                                    icon = Icons.Default.QrCode,
                                    description = "Farm QR & PDF generator",
                                    color = Color(0xFF8B5CF6),
                                    onClick = { onNavigate("profile") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Crop Advisor",
                                    icon = Icons.Default.Spa,
                                    description = "AI Smart Crop Recommendation",
                                    color = Color(0xFF10B981),
                                    onClick = { onNavigate("crop_recommendation") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Satellite GIS",
                                    icon = Icons.Default.Public,
                                    description = "Sentinel-2 & GEE monitor",
                                    color = Color(0xFF0284C7),
                                    onClick = { onNavigate("satellite") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "IoT Sensors",
                                    icon = Icons.Default.Wifi,
                                    description = "ESP32 Live Gauges & Trends",
                                    color = Color(0xFF8B5CF6),
                                    onClick = { onNavigate("sensors") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Dry Spell AI",
                                    icon = Icons.Default.WbSunny,
                                    description = "Aridity & drought alerts",
                                    color = Color(0xFFF59E0B),
                                    onClick = { onNavigate("dry_spell") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Expert Connect",
                                    icon = Icons.Default.SupportAgent,
                                    description = "Consult regional Ag officers",
                                    color = Color(0xFFEC4899),
                                    onClick = { onNavigate("expert_connect") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Decision Engine",
                                    icon = Icons.Default.AutoAwesome,
                                    description = "Centralized priority core",
                                    color = Color(0xFF8B5CF6),
                                    onClick = { onNavigate("decision_engine") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                QuickActionItem(
                                    title = "Demo Mode",
                                    icon = Icons.Default.PlayCircle,
                                    description = "Automated farmer story",
                                    color = Color(0xFF0284C7),
                                    onClick = { onNavigate("demo_mode") },
                                    modifier = Modifier.weight(1f)
                                )
                                QuickActionItem(
                                    title = "Judge Hub",
                                    icon = Icons.Default.Gavel,
                                    description = "Audits, checklists, metrics",
                                    color = Color(0xFF10B981),
                                    onClick = { onNavigate("judge_dashboard") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 5. Regional Hazard Alerts Snippet
                    item {
                        val districtAlerts = alertsList.filter { it.location.contains(farmer.district, ignoreCase = true) }
                        RegionalAlertsCard(
                            alerts = districtAlerts,
                            districtName = farmer.district,
                            onViewAll = { onNavigate("alerts") }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
            }

            // Farmer Profile Switcher Dialog / Bottom Sheet
            if (showFarmerSelector) {
                AlertDialog(
                    onDismissRequest = { showFarmerSelector = false },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { showFarmerSelector = false }) {
                            Text("Close")
                        }
                    },
                    title = {
                        Text("Select Farmer Twin (50 Profiles)")
                    },
                    text = {
                        Box(modifier = Modifier.height(400.dp)) {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(farmersList) { item ->
                                    val isSelected = item.id == activeFarmer?.id
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) currentThemeColors.primaryContainer else currentThemeColors.surface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.selectFarmer(item.id)
                                                showFarmerSelector = false
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current)
                                                    .data(item.farmPhoto)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = "${item.crop} • ${item.village}, ${item.district}",
                                                    fontSize = 11.sp,
                                                    color = currentThemeColors.onSurface.copy(alpha = 0.6f)
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Active Twin",
                                                    tint = currentThemeColors.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun FarmerHeroCard(
    farmer: FarmerEntity,
    onSwitchClick: () -> Unit
) {
    val currentThemeColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = currentThemeColors.surfaceVariant),
        modifier = Modifier.fillMaxWidth().testTag("farmer_hero_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(farmer.farmPhoto)
                    .crossfade(true)
                    .build(),
                contentDescription = "${farmer.name}'s Farm Photo",
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = farmer.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = currentThemeColors.onSurfaceVariant
                    )
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(currentThemeColors.primary.copy(alpha = 0.15f))
                            .clickable { onSwitchClick() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Swap Twin",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentThemeColors.primary
                        )
                    }
                }

                Text(
                    text = farmer.farmName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = currentThemeColors.primary
                )

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        modifier = Modifier.size(14.dp),
                        tint = currentThemeColors.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${farmer.village}, ${farmer.district}",
                        fontSize = 12.sp,
                        color = currentThemeColors.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun HealthScoreCard(
    score: Int,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 1000, delayMillis = 200),
        label = "health_progress"
    )
    val colorScheme = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.5f)),
        modifier = modifier.height(130.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "FARM HEALTH SCORE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = Slate500
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Text(
                        text = "$score",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "/100",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                        modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (score >= 90) Color(0xFF10B981) else Color(0xFFF59E0B))
                    )
                    Text(
                        text = if (score >= 90) "Excellent Condition" else "Alert Status",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp)
            ) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    color = colorScheme.primary,
                    strokeWidth = 6.dp,
                    trackColor = colorScheme.outline.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "Top 5%",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate500
                )
            }
        }
    }
}

@Composable
fun QuickIndicatorsColumn(
    farmer: FarmerEntity,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.height(130.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Indicator 1: Crop Name
        IndicatorItem(
            label = "Active Crop",
            value = farmer.crop,
            icon = Icons.Default.Grass,
            iconColor = Color(0xFF10B981),
            modifier = Modifier.weight(1f)
        )
        // Indicator 2: Water Level
        val waterBadgeColor = when (farmer.waterStatus.lowercase()) {
            "optimum" -> Color(0xFF10B981)
            "deficient" -> Color(0xFFF59E0B)
            else -> Color(0xFFEF4444)
        }
        IndicatorItem(
            label = "Water Status",
            value = farmer.waterStatus,
            icon = Icons.Default.WaterDrop,
            iconColor = waterBadgeColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun IndicatorItem(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = iconColor
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = value,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AIPredictionCard(
    recommendation: String,
    onExploreTwin: () -> Unit
) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_prediction_card")
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF059669), // Emerald 600
                            Color(0xFF0F766E)  // Teal 700
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Pill badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AI INSIGHT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Text(
                    text = "Paddy leaf yellowing detected in nearby Sector 4.",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )

                Text(
                    text = "\"$recommendation\"",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onExploreTwin,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF047857)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "Apply Recommendation",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionItem(
    title: String,
    icon: ImageVector,
    description: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        modifier = modifier
            .height(72.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = color
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RegionalAlertsCard(
    alerts: List<com.example.data.AlertEntity>,
    districtName: String,
    onViewAll: () -> Unit
) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("regional_alerts_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Alerts",
                        tint = Color(0xFFEF4444)
                    )
                    Text(
                        text = "Alerts in $districtName",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = currentColors.onSurface
                    )
                }
                TextButton(onClick = onViewAll) {
                    Text("View All", fontSize = 11.sp, color = currentColors.primary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (alerts.isEmpty()) {
                Text(
                    text = "No severe alerts reported in your district this week. Stay alert, stay safe!",
                    fontSize = 12.sp,
                    color = currentColors.onSurface.copy(alpha = 0.6f)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    alerts.take(2).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F3F4), RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color(0xFFFFEDD5), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⚠️", fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "COMMUNITY ALERT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate500,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = item.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = currentColors.onSurface
                                )
                            }
                            Text(
                                text = "2m ago",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate500
                            )
                        }
                    }
                }
            }
        }
    }
}
