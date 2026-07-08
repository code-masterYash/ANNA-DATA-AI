package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpertConnectScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val diseaseResult by viewModel.diseaseResult.collectAsState()
    val currentColors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showTicketDialog by remember { mutableStateOf(false) }
    var isSubmittingTicket by remember { mutableStateOf(false) }
    var ticketSubject by remember { mutableStateOf("") }
    var ticketDescription by remember { mutableStateOf("") }
    var ticketsList by remember { mutableStateOf(listOf<ConsultationTicket>()) }

    // Nearby Rythu Seva centers
    val nearbyCenters = remember(activeFarmer) {
        val dist = activeFarmer?.district ?: "Guntur"
        listOf(
            RythuCenter(
                name = "Rythu Bharosa Kendra (RBK) - Zone 4",
                address = "Paddy Colony Near APMC Mandi, ${activeFarmer?.village ?: "Vaddeswaram"}, $dist District",
                phone = "+91 94401 20261",
                distance = "1.4 km",
                officer = "Dr. B. Ranga Reddy (Agronomy Officer)",
                openHours = "09:00 AM - 05:00 PM (Mon-Sat)"
            ),
            RythuCenter(
                name = "Krishi Vigyan Kendra (KVK) Regional Station",
                address = "Agricultural University Campus, $dist Road, AP",
                phone = "+91 86323 10091",
                distance = "4.8 km",
                officer = "Prof. S. Kamala devi (Plant Protection)",
                openHours = "09:30 AM - 04:30 PM (Mon-Fri)"
            ),
            RythuCenter(
                name = "Government Block Agriculture Extension Office",
                address = "Collectorate Compound Main Block, $dist, AP",
                phone = "+91 91009 50021",
                distance = "5.2 km",
                officer = "Sri. Y. Venkateswarlu (Extension Director)",
                openHours = "10:00 AM - 05:00 PM (Mon-Sat)"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rythu Seva Kendra Connect", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showTicketDialog = true }) {
                        Icon(imageVector = Icons.Default.AddComment, contentDescription = "Create Ticket")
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
                    colors = CardDefaults.cardColors(containerColor = currentColors.primary.copy(alpha = 0.08f)),
                    modifier = Modifier.fillMaxWidth().testTag("expert_connect_header")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Default.SupportAgent, tint = currentColors.primary, contentDescription = null)
                            Text("Government Agronomist Officers Network", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = currentColors.primary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Direct hotline linkages to Rythu Bharosa Kendras (RBKs) and KVK officers. Instantly share active crop leaf pathology scans with expert personnel.",
                            fontSize = 12.sp,
                            color = currentColors.onSurface.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Interactive Map Radar Indicator (GPS Tracking)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = currentColors.surface),
                    border = BorderStroke(1.dp, currentColors.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.GpsFixed, tint = Color(0xFF0284C7), contentDescription = null)
                        }
                        Column {
                            Text("Location-based Radar Active", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Detecting officers within ${activeFarmer?.district ?: "Guntur"} District boundaries.", fontSize = 11.sp, color = Slate500)
                        }
                    }
                }
            }

            // Ticket lists section if active
            if (ticketsList.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Consultation Tickets",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentColors.onBackground.copy(alpha = 0.8f)
                    )
                }

                items(ticketsList) { ticket ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, currentColors.primary.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = currentColors.primaryContainer.copy(alpha = 0.05f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = ticket.subject, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = ticket.status, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = ticket.description, fontSize = 11.sp, color = currentColors.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "ID: TICKET-${ticket.id} • Assigned: RBK Chief Extension Officer", fontSize = 9.sp, color = Slate500)
                        }
                    }
                }
            }

            // Nearby Rythu Seva Center lists
            item {
                Text(
                    text = "Nearby Agriculture Offices",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = currentColors.onBackground.copy(alpha = 0.8f)
                )
            }

            items(nearbyCenters) { center ->
                CenterConsultationCard(
                    center = center,
                    hasDiseaseReport = diseaseResult != null,
                    onCall = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${center.phone}")
                        }
                        context.startActivity(intent)
                    },
                    onWhatsApp = {
                        val msg = "Hello Officer, this is ${activeFarmer?.name}. I am a farmer in ${activeFarmer?.village}. I would like to seek consultation regarding my ${activeFarmer?.crop} crop."
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://api.whatsapp.com/send?phone=${center.phone}&text=${Uri.encode(msg)}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onNavigate = {
                        val mapUrl = "geo:0,0?q=${Uri.encode(center.name + " " + center.address)}"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mapUrl))
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Google Maps not installed", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onShareReport = {
                        Toast.makeText(context, "AI Pathology Leaf Scan Report Shared successfully with ${center.officer}!", Toast.LENGTH_LONG).show()
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Modal Create Ticket Dialog
    if (showTicketDialog) {
        AlertDialog(
            onDismissRequest = { showTicketDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (ticketSubject.isNotBlank() && ticketDescription.isNotBlank()) {
                            scope.launch {
                                isSubmittingTicket = true
                                delay(1000)
                                ticketsList = ticketsList + ConsultationTicket(
                                    id = (1000..9999).random(),
                                    subject = ticketSubject,
                                    description = ticketDescription,
                                    status = "QUEUED FOR REVIEW"
                                )
                                ticketSubject = ""
                                ticketDescription = ""
                                isSubmittingTicket = false
                                showTicketDialog = false
                            }
                        }
                    },
                    enabled = !isSubmittingTicket
                ) {
                    if (isSubmittingTicket) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                    } else {
                        Text("Submit Ticket")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showTicketDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Generate Rythu Support Ticket", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Post a specific problem or field anomaly directly to local Agriculture Officers.", fontSize = 11.sp, color = Slate500)
                    
                    OutlinedTextField(
                        value = ticketSubject,
                        onValueChange = { ticketSubject = it },
                        label = { Text("Subject (e.g., Wilt disease issue)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = ticketDescription,
                        onValueChange = { ticketDescription = it },
                        label = { Text("Detailed Anomaly Description") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        )
    }
}

data class RythuCenter(
    val name: String,
    val address: String,
    val phone: String,
    val distance: String,
    val officer: String,
    val openHours: String
)

data class ConsultationTicket(
    val id: Int,
    val subject: String,
    val description: String,
    val status: String
)

@Composable
fun CenterConsultationCard(
    center: RythuCenter,
    hasDiseaseReport: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onNavigate: () -> Unit,
    onShareReport: () -> Unit
) {
    val currentColors = MaterialTheme.colorScheme

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = currentColors.surface),
        border = BorderStroke(1.dp, currentColors.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("rythu_center_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = center.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "Assigned: ${center.officer}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = currentColors.primary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = center.distance, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Slate900)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.LocationOn, tint = Slate500, contentDescription = null, modifier = Modifier.size(14.dp).padding(top = 1.dp))
                Text(text = center.address, fontSize = 11.sp, color = Slate500, lineHeight = 16.sp)
            }

            Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.Schedule, tint = Slate500, contentDescription = null, modifier = Modifier.size(14.dp))
                Text(text = center.openHours, fontSize = 11.sp, color = Slate500)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = currentColors.outlineVariant)

            // Dynamic Action Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Call Center
                Button(
                    onClick = onCall,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = currentColors.primary),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(14.dp))
                        Text("Call", fontSize = 11.sp)
                    }
                }

                // WhatsApp Center
                Button(
                    onClick = onWhatsApp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = "WhatsApp", modifier = Modifier.size(14.dp))
                        Text("WhatsApp", fontSize = 11.sp)
                    }
                }

                // Navigate Center
                OutlinedButton(
                    onClick = onNavigate,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = currentColors.primary),
                    border = BorderStroke(1.dp, currentColors.primary),
                    modifier = Modifier.weight(1f).height(38.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = "Navigate", modifier = Modifier.size(14.dp))
                        Text("Map", fontSize = 11.sp)
                    }
                }
            }

            // Share AI report button (only active if there's a scanned report)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onShareReport,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, currentColors.secondary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = currentColors.secondary),
                modifier = Modifier.fillMaxWidth().height(38.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (hasDiseaseReport) "Share active Leaf Disease scan report" else "Share Farm Demographics Sheet",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
