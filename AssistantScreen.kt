package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ChatMessage
import com.example.ui.FarmViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantScreen(
    viewModel: FarmViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val activeFarmer by viewModel.activeFarmer.collectAsState()

    val currentColors = MaterialTheme.colorScheme
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Voice assistant simulation states
    var isListeningVoice by remember { mutableStateOf(false) }
    var mockSpeechResultText by remember { mutableStateOf("") }

    // Audio synthesizer ripple animations
    val infiniteTransition = rememberInfiniteTransition(label = "audio_ripple")
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_scale_1"
    )

    // Scroll chat list to bottom automatically when new messages arrive
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(chatMessages.size - 1)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Anna-Data AI Assistant")
                        Text(
                            text = "Bilingual: English & తెలుగు",
                            fontSize = 11.sp,
                            color = currentColors.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    var langMenuExpanded by remember { mutableStateOf(false) }
                    val languages = listOf(
                        "English" to "English",
                        "Telugu" to "తెలుగు",
                        "Hindi" to "हिन्दी",
                        "Tamil" to "தமிழ்",
                        "Kannada" to "ಕನ್ನಡ",
                        "Malayalam" to "മലയാളം",
                        "Marathi" to "मराठी",
                        "Gujarati" to "ગુજરાતી",
                        "Punjabi" to "ਪੰਜਾਬੀ",
                        "Bengali" to "বাংলা",
                        "Odia" to "ଓଡ଼ିଆ"
                    )
                    Box {
                        TextButton(
                            onClick = { langMenuExpanded = true }
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(currentColors.primary.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(imageVector = Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(14.dp), tint = currentColors.primary)
                                    Text(
                                        text = languages.find { it.first == viewModel.preferredLanguage }?.second ?: viewModel.preferredLanguage,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = currentColors.primary
                                    )
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp), tint = currentColors.primary)
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = langMenuExpanded,
                            onDismissRequest = { langMenuExpanded = false }
                        ) {
                            languages.forEach { pair ->
                                DropdownMenuItem(
                                    text = { Text(pair.second, fontSize = 13.sp) },
                                    onClick = {
                                        viewModel.setLanguage(pair.first)
                                        langMenuExpanded = false
                                    }
                                )
                            }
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
        ) {
            // Interactive Speech Assistant Card
            AnimatedVisibility(
                visible = isListeningVoice,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                    border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
                    modifier = Modifier.fillMaxWidth().testTag("voice_assistant_panel")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Anna-Data AI Voice Mode",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenLight
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Drawing voice ripples on Compose Canvas
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color(0x3310B981),
                                    radius = size.width * 0.4f * waveScale1
                                )
                                drawCircle(
                                    color = Color(0x6610B981),
                                    radius = size.width * 0.25f
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Listening",
                                tint = currentColors.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Text(
                            text = if (mockSpeechResultText.isEmpty()) "Speaking Telugu or English..." else "\"$mockSpeechResultText\"",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        Text(
                            text = "Click microphone button again to finalize voice translation",
                            fontSize = 10.sp,
                            color = currentColors.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(chatMessages) { message ->
                    ChatBubble(message = message, onSpeakClick = { text, lang -> viewModel.speakText(text, lang) })
                }

                if (isChatLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = currentColors.primary
                            )
                            Text(
                                text = "Anna-Data is synthesizing agricultural recommendation...",
                                fontSize = 11.sp,
                                color = currentColors.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // Horizontal suggested questions
            HorizontalSuggestionsRow(
                language = viewModel.preferredLanguage,
                onSelected = { text ->
                    inputText = text
                    viewModel.sendChatMessage(text)
                    inputText = ""
                }
            )

            // Input Bar
            Surface(
                tonalElevation = 4.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speech simulation button
                    IconButton(
                        onClick = {
                            isListeningVoice = !isListeningVoice
                            if (isListeningVoice) {
                                mockSpeechResultText = ""
                                coroutineScope.launch {
                                    // Simulation delay representing Telugu voice parsing
                                    delay(1000)
                                    mockSpeechResultText = when (viewModel.preferredLanguage) {
                                        "Telugu" -> "వరి ఆకు తెగులు నివారణ ఎలా?"
                                        "Hindi" -> "आज मौसम कैसा रहेगा?"
                                        "Tamil" -> "நெல்லின் இலைக்கருகல் நோய் கட்டுப்பாடு எப்படி?"
                                        "Kannada" -> "ಭತ್ತದ ಎಲೆ ರೋಗ ತಡೆಗಟ್ಟುವುದು ಹೇಗೆ?"
                                        "Malayalam" -> "നെല്ലിലെ ഇല കരിച്ചിൽ രോഗം എങ്ങനെ തടയാം?"
                                        "Marathi" -> "भात पिकावरील करपा रोगाचे नियंत्रण कसे करावे?"
                                        "Gujarati" -> "ડાંગરના પાનમાં સુકારો રોગ નિયંત્રણ કેવી રીતે કરવું?"
                                        "Punjabi" -> "ਝੋਨੇ ਦੇ ਪੱਤਿਆਂ ਦੀ ਬਿਮਾਰੀ ਨੂੰ ਕਿਵੇਂ ਕੰਟਰੋਲ ਕਰੀਏ?"
                                        "Bengali" -> "ধানের পাতার ব্লাইট রোগ কীভাবে দমন করব?"
                                        "Odia" -> "ଧାନ ପତ୍ର ରୋଗ ନିୟନ୍ତ୍ରଣ କିପରି କରିବେ?"
                                        else -> "How to control paddy leaf blast?"
                                    }
                                }
                            } else {
                                if (mockSpeechResultText.isNotEmpty()) {
                                    viewModel.sendChatMessage(mockSpeechResultText)
                                    mockSpeechResultText = ""
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isListeningVoice) Icons.Default.StopCircle else Icons.Default.Mic,
                            contentDescription = "Voice assistant simulation",
                            tint = if (isListeningVoice) Color.Red else currentColors.primary
                        )
                    }

                    // Input Field
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (viewModel.preferredLanguage == "English") "Ask your AI Twin..." else "మీ సహాయకుడిని అడగండి..."
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank()) {
                                    viewModel.sendChatMessage(inputText)
                                    inputText = ""
                                    focusManager.clearFocus()
                                }
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreenLight,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedLabelColor = ForestGreenLight,
                            unfocusedLabelColor = Slate500,
                            focusedTextColor = Slate900,
                            unfocusedTextColor = Slate900
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .testTag("chat_input_field")
                    )

                    // Send Button
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.sendChatMessage(inputText)
                                inputText = ""
                                focusManager.clearFocus()
                            }
                        },
                        enabled = inputText.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            tint = if (inputText.isNotBlank()) ForestGreenLight else Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    onSpeakClick: (String, String) -> Unit
) {
    val currentColors = MaterialTheme.colorScheme
    val isUser = message.isUser

    // Parse language tag from response text
    val hasLanguageTag = message.text.contains("[DETECTED_LANGUAGE:")
    val detectedLang = if (hasLanguageTag) {
        message.text.substringAfter("[DETECTED_LANGUAGE:").substringBefore("]").trim()
    } else {
        ""
    }
    val cleanText = if (hasLanguageTag) {
        message.text.replace(Regex("\\[DETECTED_LANGUAGE:[^\\]]+\\]"), "").trim()
    } else {
        message.text
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (!isUser && detectedLang.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = currentColors.primary.copy(alpha = 0.08f),
                    modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(10.dp), tint = currentColors.primary)
                        Text(
                            text = "Auto-detected: $detectedLang",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = currentColors.primary
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 2.dp,
                    bottomEnd = if (isUser) 2.dp else 16.dp
                ),
                color = if (isUser) ForestGreenLight else LightSurface,
                border = if (isUser) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                tonalElevation = if (isUser) 0.dp else 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = cleanText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = if (isUser) Color.White else Slate900
                    )
                    
                    if (!isUser) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = { onSpeakClick(cleanText, detectedLang) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak text out loud",
                                    tint = currentColors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HorizontalSuggestionsRow(
    language: String,
    onSelected: (String) -> Unit
) {
    val suggestions = if (language == "English") {
        listOf(
            "How to balance Soil Nitrogen?",
            "Any pest alerts in my village?",
            "Explain Borewell Drip irrigation advantages",
            "Government schemes for organic fertilizers?"
        )
    } else {
        listOf(
            "వరి ఆకు తెగులు నివారణ ఎలా?",
            "ఈరోజు నా పొలానికి ఎంత నీరు అవసరం?",
            "మట్టి పోషక విలువలను ఎలా పెంచాలి?",
            "సేంద్రీయ ఎరువుల సబ్సిడీ పథకాలు?"
        )
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(suggestions) { text ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LightSurface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.clickable { onSelected(text) }
            ) {
                Text(
                    text = text,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = ForestGreenLight
                )
            }
        }
    }
}
