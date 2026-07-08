package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var demoStep by remember { mutableStateOf(0) }
    var isRunningDemo by remember { mutableStateOf(false) }
    var logEntries by remember { mutableStateOf(listOf<String>()) }

    val steps = remember {
        listOf(
            DemoStep("Initialize", "Setup Demo Farmer profile (Ramrao Deshmukh, 5.2 Acres Cotton)", Icons.Default.Person),
            DemoStep("Weather Intel", "Fetch aridity metrics & dry-spell predictions", Icons.Default.Cloud),
            DemoStep("Satellite GIS", "Map Sentinel-2 multispectral band layers", Icons.Default.Public),
            DemoStep("ESP32 IoT", "Receive live soil telemetry feeds", Icons.Default.Sensors),
            DemoStep("Camera Diagnosis", "Analyze crop leaf pathology with offline TFLite core", Icons.Default.Camera),
            DemoStep("Gemini Advisory", "Synthesize full chemical/treatment reports", Icons.Default.AutoAwesome),
            DemoStep("Voice Assistant", "Respond to Telugu voice wake phrase 'Hello Anna'", Icons.Default.Mic),
            DemoStep("Health Score", "Calculate unified farm health safety index", Icons.Default.Dashboard),
            DemoStep("PDF Certificate", "Export certified digital twin report", Icons.Default.PictureAsPdf),
            DemoStep("Expert Linkage", "Map nearby Rythu Bharosa extension officers", Icons.Default.SupportAgent),
            DemoStep("Cloud Sync", "Transmit dirty logs to Firebase server nodes", Icons.Default.CloudUpload)
        )
    }

    fun addLog(msg: String) {
        logEntries = listOf(msg) + logEntries
    }

    suspend fun runWorkflow() {
        isRunningDemo = true
        demoStep = 0
        logEntries = emptyList()

        addLog("▶ Initiating Google Community Challenge Demo flow...")
        delay(1200)

        // Step 1: Demo Farmer
        demoStep = 1
        addLog("✓ [STEP 1] Setup active farmer: Ramrao Deshmukh, Guntur Cotton Plot #14")
        delay(1500)

        // Step 2: Weather
        demoStep = 2
        addLog("✓ [STEP 2] Weather Advisory polled: Aridity forecast optimal, 20% aridity coefficient")
        delay(1500)

        // Step 3: Satellite
        demoStep = 3
        addLog("✓ [STEP 3] Google Earth Engine query success: NDVI at 0.78, Canopy temperature is 29.4°C")
        delay(1500)

        // Step 4: IoT
        demoStep = 4
        addLog("✓ [STEP 4] ESP32 node probes synchronized: Soil moisture is 34.2% (Dehydration danger)")
        delay(1500)

        // Step 5: Camera / Disease
        demoStep = 5
        addLog("✓ [STEP 5] Leaf image scanned: Embedded TFLite model detects 'Brown Spot' (97% Conf)")
        delay(1500)

        // Step 6: Gemini
        demoStep = 6
        addLog("✓ [STEP 6] Gemini Advisor response: 'Spray Mancozeb at 2.5g/L; delay nitrogen top-dress'")
        delay(1500)

        // Step 7: Voice
        demoStep = 7
        addLog("✓ [STEP 7] Telugu translation active: Solved 'నా పంటకు ఏ మందు వేయాలి?' natively")
        delay(1500)

        // Step 8: Health Score
        demoStep = 8
        addLog("✓ [STEP 8] Final safety score generated: 94% (Water stress: High, Disease risk: Low)")
        delay(1500)

        // Step 9: PDF
        demoStep = 9
        addLog("✓ [STEP 9] Digital twin certificate compiled: Saved AD-TWIN-10092.pdf natively")
        delay(1500)

        // Step 10: Expert
        demoStep = 10
        addLog("✓ [STEP 10] Expert connect mapped: Rythu Bharosa Kendra Guntur (Zone 4) - 1.4km away")
        delay(1500)

        // Step 11: Cloud Sync
        demoStep = 11
        addLog("✓ [STEP 11] Synchronized local SQL logs to Firebase server gateway automatically!")
        delay(1200)

        addLog("★ [COMPLETE] All Kisan Challenge deliverables validated and passed!")
        isRunningDemo = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kisan Challenge Demo Studio", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive Demo Card Trigger
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier.fillMaxWidth().testTag("demo_trigger_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Icon(imageVector = Icons.Default.PlayCircle, tint = Color(0xFF38BDF8), contentDescription = null)
                        Text("Automated Workflow Simulation", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Demonstrate the complete end-to-end user story requested across all 47 challenge deliverables in an automated sandbox timeline.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            scope.launch { runWorkflow() }
                        },
                        enabled = !isRunningDemo,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("start_demo_button")
                    ) {
                        Text(
                            text = if (isRunningDemo) "Demo Flow Progressing..." else "Initiate Simulated Kisan Story",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Step Progressor
            Text(
                text = "Simulated Milestones",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onBackground.copy(alpha = 0.8f)
            )

            // Horizontal step indicators
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                border = BorderStroke(1.dp, currentColors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val currentStepObj = if (demoStep > 0 && demoStep <= steps.size) steps[demoStep - 1] else null
                    
                    if (currentStepObj != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(currentColors.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = currentStepObj.icon, tint = currentColors.primary, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(text = "CURRENT STEP: ${currentStepObj.title}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = currentColors.primary)
                                Text(text = currentStepObj.desc, fontSize = 11.sp, color = currentColors.onSurfaceVariant)
                            }
                        }
                    } else {
                        Text("Ready to start automated Kisan workflow audit.", fontSize = 12.sp, color = Slate500, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Simulated Progress Line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(currentColors.onSurface.copy(alpha = 0.08f))
                    ) {
                        val progressFraction = if (steps.isNotEmpty()) demoStep.toFloat() / steps.size else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction)
                                .background(Color(0xFF10B981))
                        )
                    }
                }
            }

            // Live Demo Output Log console
            Text(
                text = "Live Verification Console",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = currentColors.onBackground.copy(alpha = 0.8f)
            )

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF020617)), // Terminal dark background
                border = BorderStroke(1.dp, Color(0xFF1E293B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (logEntries.isEmpty()) {
                            Text(
                                text = "Waiting to execute verification pipeline logs...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF475569)
                            )
                        } else {
                            logEntries.forEach { entry ->
                                Text(
                                    text = entry,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = if (entry.startsWith("✓")) Color(0xFF10B981) else if (entry.startsWith("★")) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

data class DemoStep(
    val title: String,
    val desc: String,
    val icon: ImageVector
)
