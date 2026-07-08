package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorDashboardScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    // Dynamic Sensor state simulating live incoming MQTT/Firebase telemetry
    var soilMoisture by remember { mutableStateOf(34.2f) }
    var soilTemp by remember { mutableStateOf(28.6f) }
    var airHumidity by remember { mutableStateOf(52.0f) }
    var soilPh by remember { mutableStateOf(6.75f) }
    var nitrogen by remember { mutableStateOf(64f) }
    var phosphorus by remember { mutableStateOf(48f) }
    var potassium by remember { mutableStateOf(71f) }
    var rainVal by remember { mutableStateOf(0.0f) }
    var tankLevel by remember { mutableStateOf(78f) }
    var lightIntensity by remember { mutableStateOf(4100f) }

    var packetCount by remember { mutableStateOf(294) }

    // Simulating continuous incoming real-time sensor ticks
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            // Gently fluctuate parameters to simulate a live ESP32 stream
            soilMoisture = (soilMoisture + (-1.5f + (Math.random() * 3f).toFloat())).coerceIn(28f, 45f)
            soilTemp = (soilTemp + (-0.2f + (Math.random() * 0.4f).toFloat())).coerceIn(26f, 31f)
            airHumidity = (airHumidity + (-1f + (Math.random() * 2f).toFloat())).coerceIn(48f, 60f)
            soilPh = (soilPh + (-0.02f + (Math.random() * 0.04f).toFloat())).coerceIn(6.4f, 7.1f)
            nitrogen = (nitrogen + (-1..1).random()).coerceIn(58f, 70f)
            phosphorus = (phosphorus + (-1..1).random()).coerceIn(45f, 55f)
            potassium = (potassium + (-1..1).random()).coerceIn(65f, 78f)
            tankLevel = (tankLevel + (-0.5f + (Math.random() * 1f).toFloat())).coerceIn(70f, 95f)
            lightIntensity = (lightIntensity + (-100 + (Math.random() * 200).toInt())).coerceIn(3800f, 4600f)
            packetCount++
        }
    }

    val liveSensorsList = remember(soilMoisture, soilTemp, airHumidity, soilPh, nitrogen, phosphorus, potassium, rainVal, tankLevel, lightIntensity) {
        listOf(
            SensorNode(
                name = "Soil Moisture",
                value = String.format("%.1f%%", soilMoisture),
                status = if (soilMoisture < 35f) "CRITICAL LOW" else "OPTIMUM",
                statusColor = if (soilMoisture < 35f) Color(0xFFEF4444) else Color(0xFF10B981),
                icon = Icons.Default.WaterDrop,
                color = Color(0xFF3B82F6)
            ),
            SensorNode(
                name = "Soil Temperature",
                value = String.format("%.1f°C", soilTemp),
                status = "NORMAL RANGE",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.Thermostat,
                color = Color(0xFFEF4444)
            ),
            SensorNode(
                name = "Air Humidity",
                value = String.format("%.1f%%", airHumidity),
                status = "STABLE",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.Cloud,
                color = Color(0xFF06B6D4)
            ),
            SensorNode(
                name = "Soil pH Level",
                value = String.format("%.2f pH", soilPh),
                status = "OPTIMAL",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.Science,
                color = Color(0xFF84CC16)
            ),
            SensorNode(
                name = "Nitrogen (N) Node",
                value = String.format("%d mg/kg", nitrogen.toInt()),
                status = "STABLE DEPLETED",
                statusColor = Color(0xFFF59E0B),
                icon = Icons.Default.OfflineBolt,
                color = Color(0xFF3B82F6)
            ),
            SensorNode(
                name = "Rain Sensor",
                value = if (rainVal > 10) "RAINING" else "0.0 mm/h",
                status = "DRY GROUND",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.Grain,
                color = Color(0xFF6366F1)
            ),
            SensorNode(
                name = "Water Tank Level",
                value = String.format("%.1f%%", tankLevel),
                status = "SUFFICIENT CAP",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.Layers,
                color = Color(0xFF0EA5E9)
            ),
            SensorNode(
                name = "Solar Light Node",
                value = String.format("%d Lux", lightIntensity.toInt()),
                status = "OPTIMAL SUN",
                statusColor = Color(0xFF10B981),
                icon = Icons.Default.WbSunny,
                color = Color(0xFFF59E0B)
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("IoT Farm Telemetry Panel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFECFDF5))
                            .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                            Text(
                                text = "Live Pacs: $packetCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857),
                                fontFamily = FontFamily.Monospace
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // IoT Sync Status Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = currentColors.primary.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth().testTag("iot_status_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.Wifi, tint = currentColors.primary, contentDescription = null)
                            Text("ESP32 Nodes (MQTT Gateway)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = currentColors.primary)
                        }
                        Text("Firebase RTDB Active", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = currentColors.primary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hardware Gateway status: ONLINE. Data polled dynamically at 2000ms. Soil sensor probes calibrated to depth of 30cm.",
                        fontSize = 11.sp,
                        color = currentColors.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }
            }

            // Real-time Critical AI Recommendation warning based on values
            if (soilMoisture < 35f) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                    modifier = Modifier.fillMaxWidth().testTag("iot_critical_warning_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Error, tint = Color(0xFFEF4444), contentDescription = null, modifier = Modifier.size(24.dp))
                        Column {
                            Text("AI Operational Intelligence Alert", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF991B1B))
                            Text("Soil moisture is critically low (%.1f%%). Irrigate within 8 hours to prevent maize vegetative leaf-rolling.".format(soilMoisture), fontSize = 11.sp, color = Color(0xFF7F1D1D))
                        }
                    }
                }
            }

            // Real-Time Trend Charts (Graph displaying the moisture depletion curve)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                border = BorderStroke(1.dp, currentColors.outlineVariant),
                modifier = Modifier.fillMaxWidth().height(140.dp).testTag("iot_trends_chart")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("24H Soil Moisture Retention Trend (%)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Probes Active", fontSize = 9.sp, color = Slate500)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Simulated live line chart drawn on Compose Canvas
                    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val path = Path()
                            val width = size.width
                            val height = size.height

                            val points = listOf(
                                Offset(0f, height * 0.2f),
                                Offset(width * 0.15f, height * 0.25f),
                                Offset(width * 0.3f, height * 0.35f),
                                Offset(width * 0.45f, height * 0.48f),
                                Offset(width * 0.6f, height * 0.52f),
                                Offset(width * 0.75f, height * 0.65f),
                                Offset(width * 0.9f, height * 0.72f),
                                Offset(width, height * (1f - (soilMoisture / 100f))) // anchor to dynamic live reading
                            )

                            path.moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                path.lineTo(points[i].x, points[i].y)
                            }

                            // Draw baseline indicators
                            drawLine(
                                color = Color(0xFFEF4444).copy(alpha = 0.4f), // Critically low moisture threshold line (35%)
                                start = Offset(0f, height * 0.65f),
                                end = Offset(width, height * 0.65f),
                                strokeWidth = 2f
                            )

                            // Draw actual curve
                            drawPath(
                                path = path,
                                color = Color(0xFF3B82F6),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                            )

                            // Draw node points
                            points.forEach { pt ->
                                drawCircle(color = Color(0xFF3B82F6), radius = 5f, center = pt)
                            }
                        }
                    }
                }
            }

            // Grid of Live gauge cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).testTag("sensor_nodes_grid")
            ) {
                items(liveSensorsList) { node ->
                    SensorNodeCard(node = node)
                }
            }
        }
    }
}

data class SensorNode(
    val name: String,
    val value: String,
    val status: String,
    val statusColor: Color,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun SensorNodeCard(node: SensorNode) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(node.color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = node.icon, tint = node.color, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = node.status,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = node.statusColor
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = node.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate500)
            Text(text = node.value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
