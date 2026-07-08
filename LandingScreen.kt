package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.ui.theme.*


@Composable
fun LandingScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textToDisplay by remember { mutableStateOf("") }
    val fullText = "Every farm should have its own AI assistant."

    // Typewriter effect
    LaunchedEffect(Unit) {
        delay(500)
        fullText.forEach { char ->
            textToDisplay += char
            delay(40)
        }
    }

    // Leaf floating animation
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    val leafTranslationY by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leaf_float"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LightBg)
    ) {
        // Dynamic background particle elements drawn using Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            // Draw subtle background glowing radial highlights
            drawCircle(
                color = Color(0x0F059669),
                radius = canvasWidth * 0.45f,
                center = Offset(canvasWidth * 0.8f, canvasHeight * 0.2f)
            )
            drawCircle(
                color = Color(0x0A10B981),
                radius = canvasWidth * 0.35f,
                center = Offset(canvasWidth * 0.1f, canvasHeight * 0.7f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Logo Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = leafTranslationY.dp)
                        .size(96.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(ForestGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Eco,
                        contentDescription = "ANNA-DATA AI Leaf Logo",
                        modifier = Modifier.size(54.dp),
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "ANNA-DATA AI",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("landing_title")
                )

                Text(
                    text = "Your Farm's Digital Twin",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = ForestGreenLight,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Hero section typewriter effect and intro card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = LightSurface
                ),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = textToDisplay,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900,
                        textAlign = TextAlign.Center,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Predict crop disease, irrigation, pest attacks, and weather risks before problems happen. Highly trusted offline-first twin mapping for 50+ regional farmers.",
                        fontSize = 14.sp,
                        color = Slate500,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            // Stat Counter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCounterItem("50+", "Digital Twins", ForestGreenLight)
                StatCounterItem("95%", "AI Accuracy", EmeraldGreenLight)
                StatCounterItem("30%", "Water Saved", DarkGreenText)
            }

            // Primary Call to Action Button
            Button(
                onClick = onNavigateToLogin,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestGreenLight,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("get_started_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Launch Digital Twin Portal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Next Arrow",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StatCounterItem(
    value: String,
    label: String,
    accentColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = accentColor
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Slate500
        )
    }
}

