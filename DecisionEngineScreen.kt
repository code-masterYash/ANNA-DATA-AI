package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecisionEngineScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val weatherData by viewModel.weatherData.collectAsState()
    val currentColors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var isSynthesizing by remember { mutableStateOf(false) }
    var engineOutputJson by remember { mutableStateOf<DecisionOutput?>(null) }

    val defaultInputs = remember(activeFarmer, weatherData) {
        listOf(
            EngineInputItem("Weather advisory", "Rain in 24h, high humidity", Icons.Default.WbCloudy, Color(0xFF3B82F6)),
            EngineInputItem("Satellite NDVI", "0.78 Vigor, stable biomass", Icons.Default.Public, Color(0xFF10B981)),
            EngineInputItem("Soil health", "pH 6.8, Nitrogen stable", Icons.Default.Science, Color(0xFF84CC16)),
            EngineInputItem("IoT sensor feeds", "Soil moisture at 34% (Low)", Icons.Default.Sensors, Color(0xFF8B5CF6)),
            EngineInputItem("Disease scans", "No active fungus, pest risk nearby", Icons.Default.BugReport, Color(0xFFEF4444)),
            EngineInputItem("Market trends", "Cotton price up 5% this week", Icons.Default.TrendingUp, Color(0xFFEC4899))
        )
    }

    val simulatedActions = remember {
        listOf(
            PriorityAction(
                action = "Irrigate Field (Zone B)",
                priority = "CRITICAL",
                desc = "Soil moisture has depleted to 34% in the last 24 hours. Start drip system for 45 minutes to safeguard cotton root moisture.",
                icon = Icons.Default.WaterDrop,
                color = Color(0xFFEF4444)
            ),
            PriorityAction(
                action = "Spray Mancozeb (Preventative)",
                priority = "HIGH",
                desc = "Neighboring fields have reported leaf blast alerts. Apply systemic fungicide within 48 hours to secure crop boundary defenses.",
                icon = Icons.Default.BugReport,
                color = Color(0xFFF59E0B)
            ),
            PriorityAction(
                action = "Delay Nitrogen Fertilizer Application",
                priority = "MEDIUM",
                desc = "Incoming rain tomorrow will wash away nitrogen. Postponing top-dress application saves ₹1,200/acre in wasted nutrients.",
                icon = Icons.Default.EventNote,
                color = Color(0xFF3B82F6)
            ),
            PriorityAction(
                action = "Sell Sown Cotton after 5 Days",
                priority = "LOW",
                desc = "Current APMC mandi pricing shows cotton trends hitting a 5% peak by Friday. Avoid selling today for higher yield value.",
                icon = Icons.Default.AttachMoney,
                color = Color(0xFF10B981)
            )
        )
    }

    LaunchedEffect(activeFarmer) {
        // Automatically synthesize once initially
        isSynthesizing = true
        delay(1200)
        engineOutputJson = DecisionOutput(
            healthScore = activeFarmer?.healthScore ?: 91,
            actions = simulatedActions,
            aiSummary = "Combined GEE satellite scans, ESP32 moisture alerts, and regional pest bulletins indicate high aridity stress. Today's primary directive is field hydration and proactive pathogen shielding."
        )
        isSynthesizing = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart AI Decision Engine", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            isSynthesizing = true
                            delay(1500)
                            isSynthesizing = false
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Re-analyze all parameters")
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
            // Header Description Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    modifier = Modifier.fillMaxWidth().testTag("decision_engine_header")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.AutoAwesome, tint = Color(0xFF8B5CF6), contentDescription = null)
                            Text("Centralized Intelligence Core", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Instead of scattered advisory, Anna-Data's AI Decision Core unifies all IoT, Satellite, Soil, Weather, and Disease telemetry into ONE daily prioritization plan.",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Engine Inputs Panel
            item {
                Text(
                    text = "Aggregated Stream Inputs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentColors.onBackground.copy(alpha = 0.8f)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        defaultInputs.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(item.color.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = item.icon, tint = item.color, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    Text(text = item.label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = currentColors.onSurface)
                                }
                                Text(
                                    text = item.value,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = currentColors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Priority Actions Output List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Prioritized Action Plan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentColors.onBackground.copy(alpha = 0.8f)
                    )
                    if (isSynthesizing) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    }
                }
            }

            if (isSynthesizing || engineOutputJson == null) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        border = BorderStroke(1.dp, currentColors.outlineVariant)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(color = currentColors.primary)
                                Text("Synthesizing multi-modal telemetry via Gemini Pro...", fontSize = 11.sp, color = Slate500)
                            }
                        }
                    }
                }
            } else {
                engineOutputJson?.let { output ->
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = currentColors.primary.copy(alpha = 0.05f)),
                            border = BorderStroke(1.dp, currentColors.primary.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(imageVector = Icons.Default.Info, tint = currentColors.primary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Executive AI Decision Summary", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = currentColors.primary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = output.aiSummary,
                                    fontSize = 11.sp,
                                    color = currentColors.onSurface.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    items(output.actions) { action ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                            border = BorderStroke(1.dp, currentColors.outlineVariant),
                            modifier = Modifier.fillMaxWidth().testTag("decision_action_${action.priority.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(imageVector = action.icon, tint = action.color, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text(text = action.action, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = currentColors.onSurface)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(action.color.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = action.priority,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = action.color
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = action.desc,
                                    fontSize = 11.sp,
                                    color = currentColors.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

data class EngineInputItem(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val color: Color
)

data class PriorityAction(
    val action: String,
    val priority: String,
    val desc: String,
    val icon: ImageVector,
    val color: Color
)

data class DecisionOutput(
    val healthScore: Int,
    val actions: List<PriorityAction>,
    val aiSummary: String
)
