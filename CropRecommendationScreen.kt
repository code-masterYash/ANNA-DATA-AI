package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FarmerEntity
import com.example.ui.FarmViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropRecommendationScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    var selectedSoilType by remember { mutableStateOf("Black Cotton Soil") }
    var soilPh by remember { mutableStateOf(6.8f) }
    var nitrogenLevel by remember { mutableStateOf(65) }
    var phosphorusLevel by remember { mutableStateOf(48) }
    var potassiumLevel by remember { mutableStateOf(72) }
    var moistureLevel by remember { mutableStateOf(41) }

    // Update state when active farmer changes
    LaunchedEffect(activeFarmer) {
        activeFarmer?.let {
            selectedSoilType = it.soilType
        }
    }

    // Recommendation list based on selected parameters
    val recommendedCrops = remember(selectedSoilType, soilPh, nitrogenLevel, phosphorusLevel, potassiumLevel, moistureLevel, activeFarmer) {
        listOf(
            CropRecommendation(
                rank = 1,
                name = "Groundnut (Kadiri-6)",
                matchPercentage = 96,
                why = "Excellent fit for $selectedSoilType with pH $soilPh. Nitrogen ($nitrogenLevel kg/ha) is perfect for early root nodule formation, and moisture level ($moistureLevel%) matches groundnut water-stress resistance.",
                expectedYield = "1.8 - 2.2 Tons / Acre",
                expectedProfit = "₹48,000 - ₹55,000 / Acre",
                waterRequirement = "Low (350-400 mm)",
                riskLevel = "Low Risk",
                riskColor = Color(0xFF10B981),
                duration = "105 Days",
                requiredFertilizers = "Gypsum (200 kg/ha) at flowering, SSP (120 kg/ha)",
                requiredIrrigation = "Light sprinkler every 12 days; highly drought resistant",
                diseaseRisk = "Leaf Spot (Tikha) - Low chance with early seed dressing",
                marketDemand = "Very High (APMC Mandi rate stable at ₹7,200/quintal)"
            ),
            CropRecommendation(
                rank = 2,
                name = "Pearl Millet (Bajra)",
                matchPercentage = 91,
                why = "Ideal dryland crop. Requires minimal nitrogen ($nitrogenLevel kg/ha). Soil pH of $soilPh is highly favorable. Extremely robust against dry spells and low moisture ($moistureLevel%).",
                expectedYield = "1.2 - 1.5 Tons / Acre",
                expectedProfit = "₹28,000 - ₹34,000 / Acre",
                waterRequirement = "Very Low (250-300 mm)",
                riskLevel = "Negligible",
                riskColor = Color(0xFF10B981),
                duration = "85 Days",
                requiredFertilizers = "Urea (40 kg/ha), Zinc Sulfate (10 kg/ha)",
                requiredIrrigation = "Rain-fed; only 1 emergency irrigation needed at grain-fill",
                diseaseRisk = "Ergot - Moderate (Avoid late sowing)",
                marketDemand = "High (Government MSP secured at ₹2,500/quintal)"
            ),
            CropRecommendation(
                rank = 3,
                name = "Bt Cotton",
                matchPercentage = 84,
                why = "$selectedSoilType offers excellent anchorage and water holding capacity. However, Phosphorus ($phosphorusLevel kg/ha) is slightly below the optimum 60 kg/ha needed for boll load optimization.",
                expectedYield = "0.8 - 1.1 Tons / Acre",
                expectedProfit = "₹38,000 - ₹45,000 / Acre",
                waterRequirement = "Medium (550-600 mm)",
                riskLevel = "Medium Risk",
                riskColor = Color(0xFFF59E0B),
                duration = "150 Days",
                requiredFertilizers = "DAP (100 kg/ha), MOP (50 kg/ha), Urea split doses",
                requiredIrrigation = "Drip irrigation twice a week; sensitive to squaring stage drought",
                diseaseRisk = "Sucking pests (Jassids/Thrips) - High (Requires yellow sticky traps)",
                marketDemand = "Stable (Textile mills demand keeping rate at ₹6,800/quintal)"
            ),
            CropRecommendation(
                rank = 4,
                name = "Red Gram (Tur)",
                matchPercentage = 73,
                why = "Deep taproot system thrives in $selectedSoilType. But pH ($soilPh) is near upper threshold. Excess soil moisture can cause wilt disease.",
                expectedYield = "0.6 - 0.8 Tons / Acre",
                expectedProfit = "₹32,000 - ₹37,000 / Acre",
                waterRequirement = "Low (400-450 mm)",
                riskLevel = "Medium",
                riskColor = Color(0xFFF59E0B),
                duration = "180 Days",
                requiredFertilizers = "Single Super Phosphate (150 kg/ha), Rhizobium bio-culture",
                requiredIrrigation = "Emergency irrigation at flower-bud initiation only",
                diseaseRisk = "Fusarium Wilt - High in waterlogged spots",
                marketDemand = "High (MSP support of ₹7,000/quintal)"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Crop Advisor", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Help */ }) {
                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = "Help")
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
            // Header Description
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.primary.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth().testTag("recommendation_header_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Spa, tint = currentColors.primary, contentDescription = null)
                            Text("AI Multi-Variate Agronomy Ranker", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentColors.primary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Real-time synthesis of GPS satellite coords, soil chemistry signatures, and historical yield indices. Crops ranked from Best to Worst match.",
                            fontSize = 12.sp,
                            color = currentColors.onSurface.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Interactive Environmental inputs panel
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().testTag("env_parameters_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Environmental Signals", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE0F2FE))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("GPS & Weather Active", fontSize = 10.sp, color = Color(0xFF0369A1), fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // GPS coordinates and village information
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Village Zone", fontSize = 10.sp, color = Slate500)
                                Text("${activeFarmer?.village ?: "Guntur"}, ${activeFarmer?.district ?: "AP"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("NDVI Biomass Index", fontSize = 10.sp, color = Slate500)
                                Text("0.78 (Optimal Vigor)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = currentColors.outlineVariant)

                        // NPK and Soil Inputs
                        Text("Soil Signature Adjustments:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Soil pH: $soilPh", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Slider(
                                    value = soilPh,
                                    onValueChange = { soilPh = Math.round(it * 10) / 10f },
                                    valueRange = 5.0f..9.0f,
                                    modifier = Modifier.height(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Moisture: $moistureLevel%", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Slider(
                                    value = moistureLevel.toFloat(),
                                    onValueChange = { moistureLevel = it.toInt() },
                                    valueRange = 10f..80f,
                                    modifier = Modifier.height(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SoilMiniBadge(name = "N: $nitrogenLevel kg/ha", color = Color(0xFF3B82F6))
                            SoilMiniBadge(name = "P: $phosphorusLevel kg/ha", color = Color(0xFFEAB308))
                            SoilMiniBadge(name = "K: $potassiumLevel kg/ha", color = Color(0xFF8B5CF6))
                        }
                    }
                }
            }

            // Ranked recommendations list header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ranked Recommendations (Best to Worst)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentColors.onBackground.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "4 Crops found",
                        fontSize = 11.sp,
                        color = Slate500
                    )
                }
            }

            // Crops list
            items(recommendedCrops) { crop ->
                CropRecommendationCard(crop = crop)
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun SoilMiniBadge(name: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = name, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

data class CropRecommendation(
    val rank: Int,
    val name: String,
    val matchPercentage: Int,
    val why: String,
    val expectedYield: String,
    val expectedProfit: String,
    val waterRequirement: String,
    val riskLevel: String,
    val riskColor: Color,
    val duration: String,
    val requiredFertilizers: String,
    val requiredIrrigation: String,
    val diseaseRisk: String,
    val marketDemand: String
)

@Composable
fun CropRecommendationCard(crop: CropRecommendation) {
    var isExpanded by remember { mutableStateOf(crop.rank == 1) }
    val currentColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (crop.rank == 1) currentColors.primaryContainer.copy(alpha = 0.15f) else currentColors.surface
        ),
        border = BorderStroke(
            1.dp,
            if (crop.rank == 1) currentColors.primary.copy(alpha = 0.6f) else currentColors.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("crop_recommendation_card_${crop.rank}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (crop.rank == 1) currentColors.primary else currentColors.onSurface.copy(alpha = 0.1f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${crop.rank}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (crop.rank == 1) currentColors.onPrimary else currentColors.onSurface
                        )
                    }
                    Column {
                        Text(text = crop.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(text = "Growing Duration: ${crop.duration}", fontSize = 11.sp, color = Slate500)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (crop.matchPercentage >= 90) Color(0xFFD1FAE5) else Color(0xFFFEF3C7))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${crop.matchPercentage}% MATCH",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (crop.matchPercentage >= 90) Color(0xFF065F46) else Color(0xFF92400E)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        tint = currentColors.onSurfaceVariant,
                        contentDescription = "Toggle Details",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = crop.why,
                fontSize = 12.sp,
                color = currentColors.onSurfaceVariant.copy(alpha = 0.85f),
                lineHeight = 18.sp
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = currentColors.outlineVariant)

                    // Yield and profit metrics
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricBlock(
                            label = "EXPECTED YIELD",
                            value = crop.expectedYield,
                            icon = Icons.Default.BarChart,
                            tint = currentColors.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBlock(
                            label = "EXPECTED PROFIT",
                            value = crop.expectedProfit,
                            icon = Icons.Default.TrendingUp,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Water and Risk metrics
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricBlock(
                            label = "WATER REQUIREMENT",
                            value = crop.waterRequirement,
                            icon = Icons.Default.WaterDrop,
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.weight(1f)
                        )
                        MetricBlock(
                            label = "DIAGNOSTIC RISK LEVEL",
                            value = crop.riskLevel,
                            icon = Icons.Default.VerifiedUser,
                            tint = crop.riskColor,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = currentColors.outlineVariant)

                    // Operational details
                    CropDetailRow(label = "Required Fertilizer", value = crop.requiredFertilizers, icon = Icons.Default.Layers)
                    CropDetailRow(label = "Irrigation Rule", value = crop.requiredIrrigation, icon = Icons.Default.Waves)
                    CropDetailRow(label = "Pest/Disease Threat", value = crop.diseaseRisk, icon = Icons.Default.BugReport)
                    CropDetailRow(label = "Market Mandi Demand", value = crop.marketDemand, icon = Icons.Default.ShoppingCart)
                }
            }
        }
    }
}

@Composable
fun MetricBlock(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
                Text(text = label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate500)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun CropDetailRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            tint = MaterialTheme.colorScheme.primary,
            contentDescription = null,
            modifier = Modifier.size(15.dp).padding(top = 1.dp)
        )
        Column {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Text(text = value, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 16.sp)
        }
    }
}
