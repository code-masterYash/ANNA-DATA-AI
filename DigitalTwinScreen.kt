package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FarmerEntity
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalTwinScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    var showPdfReport by remember { mutableStateOf(false) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Farm Digital Twin") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            isGeneratingPdf = true
                            delay(1500)
                            isGeneratingPdf = false
                            showPdfReport = true
                        }
                    }) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = currentColors.primary)
                        } else {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Generate PDF Twin Report")
                        }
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
        ) {
            activeFarmer?.let { farmer ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Twin Header Status Card
                    TwinHeaderCard(farmer = farmer)

                    // Live Satellite NDVI & Soil Health Indexes
                    Text(
                        text = "Twin Health Indices & Saturation",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentColors.onBackground.copy(alpha = 0.8f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IndexMetricCard(
                            title = "NDVI Crop Vigor",
                            value = "0.78",
                            subtext = "Optimal Density",
                            icon = Icons.Default.Grass,
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        IndexMetricCard(
                            title = "Soil Moisture",
                            value = "41%",
                            subtext = "Target: 40-50%",
                            icon = Icons.Default.WaterDrop,
                            color = Color(0xFF3B82F6),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // N-P-K Soil Level Indexes
                    SoilChemicalBarGraphCard(farmer = farmer)

                    // Growth Stage Timeline
                    GrowthStageTimelineCard(farmer = farmer)

                    // Predictive Risk Meters
                    PredictiveRiskMetersCard(farmer = farmer)

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // PDF Report Fullscreen Mock Dialog
            if (showPdfReport) {
                AlertDialog(
                    onDismissRequest = { showPdfReport = false },
                    confirmButton = {
                        Button(onClick = { showPdfReport = false }) {
                            Text("Print & Export")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPdfReport = false }) {
                            Text("Close")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, tint = Color(0xFF10B981), contentDescription = null)
                            Text("PDF Digital Twin Report Generated")
                        }
                    },
                    text = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(400.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "ANNA-DATA AI DIGITAL TWIN CERTIFIED REPORT",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Divider(color = Color.DarkGray, thickness = 1.dp)

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Twin ID: AD-TWIN-${activeFarmer?.id ?: 100}92", fontSize = 10.sp, color = Color.Gray)
                                    Text("Date: 2026-07-06", fontSize = 10.sp, color = Color.Gray)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("FARMER DEMOGRAPHICS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Name: ${activeFarmer?.name}\nPhone: ${activeFarmer?.phone}\nLocation: ${activeFarmer?.village}, ${activeFarmer?.district}, ${activeFarmer?.state}", fontSize = 10.sp, color = Color.DarkGray)

                                Divider(color = Color.LightGray)

                                Text("TWIN CROP METRICS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Crop Type: ${activeFarmer?.crop}\nTotal Sown Area: ${activeFarmer?.area} Acres\nSowing Date: ${activeFarmer?.sowingDate}\nSoil Category: ${activeFarmer?.soilType}\nIrrigation System: ${activeFarmer?.irrigationType}", fontSize = 10.sp, color = Color.DarkGray)

                                Divider(color = Color.LightGray)

                                Text("DIGITAL HEALTH SIGNATURES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("Health Score: ${activeFarmer?.healthScore}/100\nMoisture Level: 41.5% (Optimum)\nNDVI Biomass Index: 0.78 (Healthy Crop density)\nOrganic Carbon Level: 0.62% (Stable)\nWater saturation status: ${activeFarmer?.waterStatus}", fontSize = 10.sp, color = Color.DarkGray)

                                Divider(color = Color.LightGray)

                                Text("PREDICTIVE RISKS DETECTED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                Text("• Crop Disease Risk: LOW (No immediate active fungus spores detected)\n• Pest infestation Risk: CRITICAL (Nearby vector attacks reported)\n• Irrigation Stress Risk: LOW (Sufficient borewell pressure)", fontSize = 10.sp, color = Color.DarkGray)

                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Anna-Data AI Official Audit Certificate. Automated twin models generated on Google AI Studio Cloud.", fontSize = 8.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TwinHeaderCard(farmer: FarmerEntity) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().testTag("twin_header_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981)) // Online pulse
                )
                Text(
                    text = "VIRTUAL COPIER ONLINE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Color(0xFF10B981)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${farmer.farmName} Digital Copy",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onSurface
            )
            Text(
                text = "Tracking coordinates (${farmer.latitude}, ${farmer.longitude}) via Sentinel-2 satellite nodes.",
                fontSize = 12.sp,
                color = Slate500,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun IndexMetricCard(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = value,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = currentColors.onSurface)
            Text(text = subtext, fontSize = 10.sp, color = Slate500)
        }
    }
}

@Composable
fun SoilChemicalBarGraphCard(farmer: FarmerEntity) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Soil Macronutrient Signature (N-P-K)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Nutrient N
            NutrientBar(name = "Nitrogen (N)", level = 0.65f, targetText = "65% - Stable", barColor = Color(0xFF3B82F6))
            Spacer(modifier = Modifier.height(12.dp))

            // Nutrient P
            NutrientBar(name = "Phosphorus (P)", level = 0.48f, targetText = "48% - Balanced", barColor = Color(0xFFEAB308))
            Spacer(modifier = Modifier.height(12.dp))

            // Nutrient K
            NutrientBar(name = "Potassium (K)", level = 0.72f, targetText = "72% - High", barColor = Color(0xFF8B5CF6))
        }
    }
}

@Composable
fun NutrientBar(
    name: String,
    level: Float,
    targetText: String,
    barColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = name, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(text = targetText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = barColor)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(level)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun GrowthStageTimelineCard(farmer: FarmerEntity) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Crop Growth Timeline Status",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Parse timeline events
            val timelineList = remember(farmer.timelineEventsJson) {
                val list = mutableListOf<Pair<String, String>>()
                try {
                    val array = JSONArray(farmer.timelineEventsJson)
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        list.add(Pair(obj.getString("title"), obj.getString("description")))
                    }
                } catch (e: Exception) {
                    list.add(Pair("Sowing Phase", "Initial seed sowing stage completed successfully."))
                }
                list
            }

            timelineList.forEachIndexed { index, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(currentColors.primary)
                        )
                        if (index < timelineList.size - 1) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(30.dp)
                                    .background(currentColors.primary.copy(alpha = 0.3f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = pair.first,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentColors.primary
                        )
                        Text(
                            text = pair.second,
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PredictiveRiskMetersCard(farmer: FarmerEntity) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AI Threat Prediction Modeling",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onSurface,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val pestRisk = if (farmer.communityAlerts.isNotEmpty()) 0.85f else 0.2f
            val diseaseRisk = if (farmer.diseaseHistory.isNotEmpty()) 0.5f else 0.15f
            val irrigationRisk = if (farmer.waterStatus.lowercase() == "deficient") 0.75f else 0.1f

            RiskProgress(label = "Insect/Pest Outbreak Threat", risk = pestRisk, Color(0xFFEF4444))
            Spacer(modifier = Modifier.height(10.dp))
            RiskProgress(label = "Fungal Crop Infection Threat", risk = diseaseRisk, Color(0xFFF59E0B))
            Spacer(modifier = Modifier.height(10.dp))
            RiskProgress(label = "Soil Dehydration Risk", risk = irrigationRisk, Color(0xFF3B82F6))
        }
    }
}

@Composable
fun RiskProgress(
    label: String,
    risk: Float,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            Text(
                text = when {
                    risk >= 0.75f -> "CRITICAL (${Math.round(risk*100)}%)"
                    risk >= 0.4f -> "MEDIUM (${Math.round(risk*100)}%)"
                    else -> "SAFE (${Math.round(risk*100)}%)"
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(risk)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
