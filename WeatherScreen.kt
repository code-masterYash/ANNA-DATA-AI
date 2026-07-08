package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weatherData by viewModel.weatherData.collectAsState()
    val isWeatherLoading by viewModel.isWeatherLoading.collectAsState()
    val activeFarmer by viewModel.activeFarmer.collectAsState()

    val currentColors = MaterialTheme.colorScheme

    // Flashing animation state for rain warning
    val infiniteTransition = rememberInfiniteTransition(label = "flashing")
    val warningAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rain_warning_alpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Farming Weather Radar") },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(currentColors.background)
                .padding(innerPadding)
        ) {
            if (isWeatherLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = currentColors.primary)
                }
            } else {
                weatherData?.let { weather ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Current Weather Highlight Card
                        CurrentWeatherHeader(weather = weather, activeFarmerName = activeFarmer?.name ?: "Farmer")

                        // Critical Rain Alert Warning (Saves irrigation fuel!)
                        if (weather.isRainingTomorrow) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFEF3C7) // Soft Warning Yellow
                                ),
                                shape = RoundedCornerShape(16.dp),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFF59E0B), Color(0x00FFFFFF))
                                    )
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("irrigation_warning_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Rain alert",
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier
                                            .size(36.dp)
                                            .graphicsLayer(alpha = warningAlpha)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "ANNA-DATA AI WARNING",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF92400E)
                                        )
                                        Text(
                                            text = "Don't irrigate today! High precipitation is forecasted for tomorrow. Save your borewell fuel & water.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 18.sp,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }
                        }

                        // Auxiliary Stats Row (Sunrise, Humidity, Wind speed, etc.)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AuxWeatherItem(
                                title = "Humidity",
                                value = "${weather.humidity}%",
                                icon = Icons.Default.WaterDrop,
                                color = Color(0xFF3B82F6),
                                modifier = Modifier.weight(1f)
                            )
                            AuxWeatherItem(
                                title = "Wind Speed",
                                value = "${weather.windSpeed} km/h",
                                icon = Icons.Default.Air,
                                color = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AuxWeatherItem(
                                title = "Sunrise",
                                value = weather.sunrise,
                                icon = Icons.Default.WbTwilight,
                                color = Color(0xFFF59E0B),
                                modifier = Modifier.weight(1f)
                            )
                            AuxWeatherItem(
                                title = "Sunset",
                                value = weather.sunset,
                                icon = Icons.Default.WbSunny,
                                color = Color(0xFFEF4444),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 7-day horizontal forecast column
                        Text(
                            text = "7-Day Irrigation Forecast Radar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentColors.onBackground.copy(alpha = 0.8f),
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(weather.forecast7Days) { day ->
                                ForecastCardItem(day = day)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentWeatherHeader(weather: com.example.network.WeatherData, activeFarmerName: String) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "CURRENT WEATHER FOR $activeFarmerName".uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreenLight,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    imageVector = if (weather.isRainingTomorrow) Icons.Default.Umbrella else Icons.Default.WbSunny,
                    contentDescription = "Weather Icon",
                    tint = if (weather.isRainingTomorrow) Color(0xFF3B82F6) else Color(0xFFF59E0B),
                    modifier = Modifier.size(54.dp)
                )
                Column {
                    Text(
                        text = "${Math.round(weather.temp)}°C",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = if (weather.isRainingTomorrow) "Monsoon Rain Clouds" else "Mostly Clear Sunshine",
                        fontSize = 13.sp,
                        color = Slate500
                    )
                }
            }
        }
    }
}

@Composable
fun AuxWeatherItem(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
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
                    modifier = Modifier.size(18.dp),
                    tint = color
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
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

@Composable
fun ForecastCardItem(day: com.example.network.ForecastDay) {
    val currentColors = MaterialTheme.colorScheme
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .width(100.dp)
            .padding(vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = day.dayOfWeek,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Slate500
            )

            Icon(
                imageVector = when (day.weatherCondition) {
                    "Sunny" -> Icons.Default.WbSunny
                    "Cloudy" -> Icons.Default.Cloud
                    "Rainy" -> Icons.Default.Umbrella
                    else -> Icons.Default.ElectricBolt
                },
                contentDescription = day.weatherCondition,
                tint = when (day.weatherCondition) {
                    "Sunny" -> Color(0xFFF59E0B)
                    "Cloudy" -> Color(0xFF9CA3AF)
                    "Rainy" -> Color(0xFF3B82F6)
                    else -> Color(0xFF8B5CF6)
                },
                modifier = Modifier.size(28.dp)
            )

            Text(
                text = "${Math.round(day.temp)}°C",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            Text(
                text = day.weatherCondition,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Slate500
            )
        }
    }
}
