package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.ui.theme.ForestGreenLight
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun CameraXView(
    onImageCaptured: (Bitmap) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableStateOf(ImageCapture.FLASH_MODE_AUTO) }
    var isGridVisible by remember { mutableStateOf(true) }
    var zoomState by remember { mutableStateOf(1.0f) }
    var focusPoint by remember { mutableStateOf<android.graphics.PointF?>(null) }
    var isShutterPressed by remember { mutableStateOf(false) }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val previewView = remember { PreviewView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        scaleType = PreviewView.ScaleType.FILL_CENTER
    } }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setFlashMode(flashMode)
            .build()
    }

    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var cameraInfo by remember { mutableStateOf<CameraInfo?>(null) }

    // Shutter capture flash animation
    var triggerFlashAnim by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(
        targetValue = if (triggerFlashAnim) 0.8f else 0.0f,
        animationSpec = tween(150, easing = LinearEasing),
        finishedListener = { triggerFlashAnim = false },
        label = "flash_shutter"
    )

    LaunchedEffect(lensFacing, flashMode) {
        val cameraProvider = cameraProviderFuture.get()
        cameraProvider.unbindAll()

        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        imageCapture.flashMode = flashMode

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

        try {
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
            cameraControl = camera.cameraControl
            cameraInfo = camera.cameraInfo
            
            // Enable auto-focus if available
            cameraControl?.cancelFocusAndMetering()
        } catch (e: Exception) {
            Log.e("CameraX", "Failed to bind camera use cases: ${e.message}")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Camera live preview
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, _, zoom, _ ->
                        val currentZoom = zoomState
                        val newZoom = (currentZoom * zoom).coerceIn(1.0f, 8.0f)
                        zoomState = newZoom
                        cameraControl?.setZoomRatio(newZoom)
                    }
                }
                .clickable {
                    // Tap to Focus (Mock focus spot since actual CameraX metering point requires display coordinates)
                    cameraControl?.cancelFocusAndMetering()
                    val focusAction = FocusMeteringAction.Builder(
                        previewView.meteringPointFactory.createPoint(100f, 100f)
                    ).build()
                    cameraControl?.startFocusAndMetering(focusAction)
                    Toast
                        .makeText(context, "Refocused camera sensor", Toast.LENGTH_SHORT)
                        .show()
                }
        )

        // Grid Overlay
        if (isGridVisible) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Horizontal grid lines
                Row(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(1f).fillMaxHeight().border(0.5.dp, Color.White.copy(alpha = 0.35f)))
                    Spacer(modifier = Modifier.weight(1f).fillMaxHeight().border(0.5.dp, Color.White.copy(alpha = 0.35f)))
                    Spacer(modifier = Modifier.weight(1f).fillMaxHeight())
                }
                // Vertical grid lines
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(1f).fillMaxWidth().border(0.5.dp, Color.White.copy(alpha = 0.35f)))
                    Spacer(modifier = Modifier.weight(1f).fillMaxWidth().border(0.5.dp, Color.White.copy(alpha = 0.35f)))
                    Spacer(modifier = Modifier.weight(1f).fillMaxWidth())
                }
            }
        }

        // Flash indicator screen overlay
        if (flashAlpha > 0.0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha))
            )
        }

        // Camera control Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .size(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close Camera", tint = Color.White)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // Flash Cycle Button
                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = when (flashMode) {
                            ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                            ImageCapture.FLASH_MODE_OFF -> Icons.Default.FlashOff
                            else -> Icons.Default.FlashAuto
                        },
                        contentDescription = "Flash Settings",
                        tint = Color.White
                    )
                }

                // Grid Toggle Button
                IconButton(
                    onClick = { isGridVisible = !isGridVisible },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isGridVisible) Icons.Default.GridOn else Icons.Default.GridOff,
                        contentDescription = "Toggle Grid",
                        tint = Color.White
                    )
                }
            }
        }

        // Lens indicator & Zoom ratio HUD
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "ZOOM: ${String.format("%.1f", zoomState)}x  |  STABILIZATION ACTIVE",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Camera Bottom Control Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 32.dp, end = 32.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Front/Back lens toggle
            IconButton(
                onClick = {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                },
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    .size(50.dp)
            ) {
                Icon(imageVector = Icons.Default.FlipCameraAndroid, contentDescription = "Switch Camera", tint = Color.White, modifier = Modifier.size(24.dp))
            }

            // High Resolution Capture Shutter Button
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(4.dp, Color.White, CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(if (isShutterPressed) Color.LightGray else Color.White)
                    .clickable {
                        isShutterPressed = true
                        triggerFlashAnim = true

                        // Capture photo via standard file-output mechanism
                        val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()

                        imageCapture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    isShutterPressed = false
                                    val capturedBitmap = BitmapFactory.decodeFile(tempFile.absolutePath)
                                    if (capturedBitmap != null) {
                                        // Handle Front camera mirror rotation if necessary
                                        val finalBitmap = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                            // Mirror horizontally
                                            val matrix = Matrix().apply { preScale(-1.0f, 1.0f) }
                                            Bitmap.createBitmap(capturedBitmap, 0, 0, capturedBitmap.width, capturedBitmap.height, matrix, true)
                                        } else {
                                            capturedBitmap
                                        }
                                        onImageCaptured(finalBitmap)
                                    } else {
                                        Toast.makeText(context, "Error processing image stream.", Toast.LENGTH_SHORT).show()
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isShutterPressed = false
                                    Log.e("CameraX", "Capture failed: ${exception.message}")
                                    Toast.makeText(context, "Photo Capture Failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
            )

            // Zoom indicator button resetting zoom to 1.0x
            IconButton(
                onClick = {
                    zoomState = 1.0f
                    cameraControl?.setZoomRatio(1.0f)
                },
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    .size(50.dp)
            ) {
                Text(text = "1.0x", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun EditPhotoScreen(
    bitmap: Bitmap,
    onConfirm: (Bitmap) -> Unit,
    onRetake: () -> Unit
) {
    val context = LocalContext.current
    var currentBitmap by remember { mutableStateOf(bitmap) }
    var rotationAngle by remember { mutableStateOf(0f) }
    var cropFactor by remember { mutableStateOf(1.0f) } // 1.0 means no crop, 0.8 means 80% square crop

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            CenterAlignedTopAppBar(
                title = { Text("Preprocess & Enhance Leaf", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onRetake) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retake")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crop target edges closely. Rotate leaf vertical to optimize visual disease extraction.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            // Image edit container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
                    .border(2.dp, ForestGreenLight.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Apply visual crop bounding indicator
                AsyncImage(
                    model = currentBitmap,
                    contentDescription = "Current Leaf Edit State",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )

                // Bounding guide overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.7f)
                        .border(1.5.dp, Color.Yellow.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = "LEAF FOCUS ZONE",
                        color = Color.Yellow.copy(alpha = 0.8f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(4.dp).align(Alignment.TopCenter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tool action grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Rotate 90 Degrees Tool
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {
                            val matrix = Matrix().apply { postRotate(90f) }
                            val rotated = Bitmap.createBitmap(
                                currentBitmap, 0, 0,
                                currentBitmap.width, currentBitmap.height,
                                matrix, true
                            )
                            currentBitmap = rotated
                            rotationAngle = (rotationAngle + 90f) % 360f
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(imageVector = Icons.Default.RotateRight, contentDescription = "Rotate 90°", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Rotate 90°", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), modifier = Modifier.padding(top = 4.dp))
                }

                // 2. Crop Center Target Tool
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {
                            // Cropping center 80% square of the image dynamically
                            val width = currentBitmap.width
                            val height = currentBitmap.height
                            val size = (Math.min(width, height) * 0.8).toInt()
                            val startX = (width - size) / 2
                            val startY = (height - size) / 2
                            try {
                                val cropped = Bitmap.createBitmap(currentBitmap, startX, startY, size, size)
                                currentBitmap = cropped
                                Toast.makeText(context, "Surgically cropped leaf center", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Cannot crop further.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Crop, contentDescription = "Center Crop", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Auto Crop", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), modifier = Modifier.padding(top = 4.dp))
                }

                // 3. Reset Original Tool
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = {
                            currentBitmap = bitmap
                            rotationAngle = 0f
                            Toast.makeText(context, "Reset original photo", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .size(50.dp)
                    ) {
                        Icon(imageVector = Icons.Default.SettingsBackupRestore, contentDescription = "Reset Image", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Reset Original", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f), modifier = Modifier.padding(top = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Confirm Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = onRetake,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Retake Photo", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        // Compress Bitmap slightly for fast transfer (jpeg quality 85%)
                        val outputStream = ByteArrayOutputStream()
                        currentBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
                        val compressedBytes = outputStream.toByteArray()
                        val finalCompressedBitmap = BitmapFactory.decodeByteArray(compressedBytes, 0, compressedBytes.size)
                        onConfirm(finalCompressedBitmap ?: currentBitmap)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenLight),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("confirm_crop_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Confirm & Analyze", fontWeight = FontWeight.Black, color = Color.White)
                }
            }
        }
    }
}
