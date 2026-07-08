package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.FarmerEntity
import com.example.ui.FarmViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFarmer by viewModel.activeFarmer.collectAsState()
    val currentColors = MaterialTheme.colorScheme

    var isEditMode by remember { mutableStateOf(false) }

    // Form inputs state
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("0") }
    var phone by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var farmName by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("0.0") }
    var crop by remember { mutableStateOf("") }
    var soilType by remember { mutableStateOf("") }
    var irrigationType by remember { mutableStateOf("") }
    var sowingDate by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }

    // Sync input fields when active farmer loads
    LaunchedEffect(activeFarmer) {
        activeFarmer?.let { farmer ->
            name = farmer.name
            age = farmer.age.toString()
            phone = farmer.phone
            village = farmer.village
            district = farmer.district
            state = farmer.state
            farmName = farmer.farmName
            area = farmer.area.toString()
            crop = farmer.crop
            soilType = farmer.soilType
            irrigationType = farmer.irrigationType
            sowingDate = farmer.sowingDate
            photoUrl = farmer.farmPhoto
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Farmer Digital Passport") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (isEditMode) {
                            // Save profile changes to DB
                            viewModel.saveFarmerProfile(
                                name = name,
                                age = age.toIntOrNull() ?: 45,
                                phone = phone,
                                village = village,
                                district = district,
                                state = state,
                                farmName = farmName,
                                area = area.toDoubleOrNull() ?: 4.0,
                                crop = crop,
                                soilType = soilType,
                                irrigationType = irrigationType,
                                sowingDate = sowingDate,
                                latitude = activeFarmer?.latitude ?: 17.3451,
                                longitude = activeFarmer?.longitude ?: 77.9812,
                                photoUrl = photoUrl
                            )
                        }
                        isEditMode = !isEditMode
                    }) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.Save else Icons.Default.Edit,
                            contentDescription = if (isEditMode) "Save" else "Edit Profile"
                        )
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
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isEditMode) {
                        // Render Beautiful Digital Passport Card with QR Code
                        DigitalFarmPassportCard(farmer = farmer)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Passport Configuration Metrics",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            color = currentColors.onBackground.copy(alpha = 0.8f)
                        )

                        // Info Display Fields
                        InfoDisplayItem(label = "Primary Sown Crop", value = farmer.crop, icon = Icons.Default.Grass)
                        InfoDisplayItem(label = "Soil Profile classification", value = farmer.soilType, icon = Icons.Default.Terrain)
                        InfoDisplayItem(label = "Sown Area (Acres)", value = "${farmer.area} Acres", icon = Icons.Default.Landscape)
                        InfoDisplayItem(label = "Irrigation Deployment", value = farmer.irrigationType, icon = Icons.Default.Water)
                        InfoDisplayItem(label = "Initial Sowing Date", value = farmer.sowingDate, icon = Icons.Default.CalendarToday)
                        InfoDisplayItem(label = "Language Preference", value = farmer.language, icon = Icons.Default.Language)

                    } else {
                        // Edit Mode Fields
                        Text(
                            text = "Modify Demographics & Farm Coordinates",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Farmer Full Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestGreenLight,
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedLabelColor = ForestGreenLight,
                                unfocusedLabelColor = Slate500,
                                focusedTextColor = Slate900,
                                unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("edit_farmer_name")
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = age,
                                onValueChange = { age = it },
                                label = { Text("Farmer Age") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone Number") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(1.5f)
                            )
                        }

                        OutlinedTextField(
                            value = farmName,
                            onValueChange = { farmName = it },
                            label = { Text("Farm / Estate Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestGreenLight,
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedLabelColor = ForestGreenLight,
                                unfocusedLabelColor = Slate500,
                                focusedTextColor = Slate900,
                                unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = village,
                                onValueChange = { village = it },
                                label = { Text("Village") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text("District") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = state,
                            onValueChange = { state = it },
                            label = { Text("State") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ForestGreenLight,
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedLabelColor = ForestGreenLight,
                                unfocusedLabelColor = Slate500,
                                focusedTextColor = Slate900,
                                unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Modify Crop & Sowing Parameters",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = crop,
                                onValueChange = { crop = it },
                                label = { Text("Active Crop") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = area,
                                onValueChange = { area = it },
                                label = { Text("Area (Acres)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                                ),
                                modifier = Modifier.weight(0.8f)
                            )
                        }

                        OutlinedTextField(
                            value = soilType,
                            onValueChange = { soilType = it },
                            label = { Text("Soil classification") },
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = irrigationType,
                            onValueChange = { irrigationType = it },
                            label = { Text("Irrigation System") },
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = sowingDate,
                            onValueChange = { sowingDate = it },
                            label = { Text("Sowing Date (YYYY-MM-DD)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = photoUrl,
                            onValueChange = { photoUrl = it },
                            label = { Text("Farmer Profile Photo URL") },
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ForestGreenLight,
                                    unfocusedBorderColor = Color(0xFFCBD5E1),
                                    focusedLabelColor = ForestGreenLight,
                                    unfocusedLabelColor = Slate500,
                                    focusedTextColor = Slate900,
                                    unfocusedTextColor = Slate900
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                viewModel.saveFarmerProfile(
                                    name = name,
                                    age = age.toIntOrNull() ?: 45,
                                    phone = phone,
                                    village = village,
                                    district = district,
                                    state = state,
                                    farmName = farmName,
                                    area = area.toDoubleOrNull() ?: 4.0,
                                    crop = crop,
                                    soilType = soilType,
                                    irrigationType = irrigationType,
                                    sowingDate = sowingDate,
                                    latitude = activeFarmer?.latitude ?: 17.3451,
                                    longitude = activeFarmer?.longitude ?: 77.9812,
                                    photoUrl = photoUrl
                                )
                                isEditMode = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreenLight, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Save Farmer Passport Changes", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
fun DigitalFarmPassportCard(farmer: FarmerEntity) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_passport_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF065F46), Color(0xFF064E3B)) // Premium Organic Green Passport style
                    )
                )
                .padding(20.dp)
        ) {
            // Background branding mark drawn via canvas
            Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                drawCircle(
                    color = Color(0x0F34D399),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.9f, size.height * 0.1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Eco, tint = Color(0xFF34D399), contentDescription = null, modifier = Modifier.size(24.dp))
                        Text(
                            text = "ANNA-DATA AI PASSPORT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF34D399),
                            letterSpacing = 1.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF34D399).copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "TWIN-ID: AD-${farmer.id}092", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF34D399))
                    }
                }

                Divider(color = Color(0x3334D399))

                // Farmer info and simulated QR code grid side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.3f)) {
                        Text(text = farmer.name, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text(text = farmer.farmName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFA7F3D0))
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "FARM LOCATION", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                        Text(text = "${farmer.village}, ${farmer.district}\n${farmer.state}, India", fontSize = 11.sp, color = Color.White)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(text = "COORDINATES", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                        Text(text = "LAT: ${farmer.latitude} | LON: ${farmer.longitude}", fontSize = 11.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Simulated Vector QR Code Matrix Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .size(100.dp)
                            .padding(top = 4.dp),
                        border = BorderStroke(1.dp, Color(0xFF34D399))
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(80.dp)) {
                                val size = size.width
                                val blockSize = size / 8f
                                
                                // Draw realistic QR matrix grids on canvas
                                drawRect(color = Color.Black, topLeft = Offset(0f, 0f), size = Size(blockSize*3, blockSize*3))
                                drawRect(color = Color.White, topLeft = Offset(blockSize, blockSize), size = Size(blockSize, blockSize))
                                
                                drawRect(color = Color.Black, topLeft = Offset(size - blockSize*3, 0f), size = Size(blockSize*3, blockSize*3))
                                drawRect(color = Color.White, topLeft = Offset(size - blockSize*2, blockSize), size = Size(blockSize, blockSize))

                                drawRect(color = Color.Black, topLeft = Offset(0f, size - blockSize*3), size = Size(blockSize*3, blockSize*3))
                                drawRect(color = Color.White, topLeft = Offset(blockSize, size - blockSize*2), size = Size(blockSize, blockSize))

                                // Random matrix points simulating unique twin encryption data
                                val randomBlocks = listOf(
                                    Pair(4, 1), Pair(5, 1), Pair(4, 2), Pair(5, 3), Pair(3, 4),
                                    Pair(4, 4), Pair(5, 4), Pair(1, 5), Pair(2, 5), Pair(3, 5),
                                    Pair(4, 5), Pair(5, 5), Pair(6, 5), Pair(5, 6), Pair(6, 6)
                                )
                                for (p in randomBlocks) {
                                    drawRect(
                                        color = Color.Black,
                                        topLeft = Offset(p.first * blockSize, p.second * blockSize),
                                        size = Size(blockSize, blockSize)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoDisplayItem(
    label: String,
    value: String,
    icon: ImageVector
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ForestGreenLight.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ForestGreenLight,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = Slate500
                )
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            }
        }
    }
}
