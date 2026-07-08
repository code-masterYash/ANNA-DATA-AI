package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AlertEntity
import com.example.data.AppDatabase
import com.example.data.FarmerEntity
import com.example.data.FarmerRepository
import com.example.network.RetrofitClient
import com.example.network.WeatherData
import com.example.network.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class FarmViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = FarmerRepository(database.farmerDao())
    private val classifier = com.example.ml.CropDiseaseClassifier(application)

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getApplication<Application>().getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
        val activeNetwork = connectivityManager?.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // 1. Reactive streams from DB
    val farmers: StateFlow<List<FarmerEntity>> = repository.allFarmers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val alerts: StateFlow<List<AlertEntity>> = repository.allAlerts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 2. Active Session States
    private val _selectedFarmerId = MutableStateFlow<Int>(1) // Defaults to farmer #1 (Ramesh Rao)
    val selectedFarmerId = _selectedFarmerId.asStateFlow()

    private val _activeFarmer = MutableStateFlow<FarmerEntity?>(null)
    val activeFarmer = _activeFarmer.asStateFlow()

    private val _weatherData = MutableStateFlow<WeatherData?>(null)
    val weatherData = _weatherData.asStateFlow()

    private val _isWeatherLoading = MutableStateFlow(false)
    val isWeatherLoading = _isWeatherLoading.asStateFlow()

    // 3. User Preferences
    var isDarkTheme by mutableStateOf(false)
        private set

    var preferredLanguage by mutableStateOf("English") // "English" or "Telugu"
        private set

    // 4. Gemini Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Hello Farmer! I am your Anna-Data AI Assistant. Ask me anything in English or Telugu.", false)
        )
    )
    val chatMessages = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    // 5. Crop Disease State
    private val _diseaseResult = MutableStateFlow<String?>(null)
    val diseaseResult = _diseaseResult.asStateFlow()

    private val _isDiseaseLoading = MutableStateFlow(false)
    val isDiseaseLoading = _isDiseaseLoading.asStateFlow()

    init {
        // Observe farmer list updates and initialize the active farmer
        viewModelScope.launch {
            farmers.collect { list ->
                if (list.isNotEmpty()) {
                    val currentId = _selectedFarmerId.value
                    val active = list.find { it.id == currentId } ?: list.first()
                    _activeFarmer.value = active
                    fetchWeatherForFarmer(active)
                }
            }
        }
    }

    fun toggleTheme() {
        isDarkTheme = !isDarkTheme
    }

    fun setLanguage(lang: String) {
        preferredLanguage = lang
    }

    fun selectFarmer(id: Int) {
        _selectedFarmerId.value = id
        viewModelScope.launch {
            val list = farmers.value
            val active = list.find { it.id == id }
            if (active != null) {
                _activeFarmer.value = active
                fetchWeatherForFarmer(active)
            }
        }
    }

    private fun fetchWeatherForFarmer(farmer: FarmerEntity) {
        viewModelScope.launch {
            _isWeatherLoading.value = true
            try {
                val data = WeatherService.fetchWeather(farmer.latitude, farmer.longitude)
                _weatherData.value = data
            } catch (e: Exception) {
                _weatherData.value = WeatherService.getSimulatedWeather(farmer.latitude, farmer.longitude)
            } finally {
                _isWeatherLoading.value = false
            }
        }
    }

    // 6. DB Operations
    fun saveFarmerProfile(
        name: String, age: Int, phone: String, village: String, district: String, state: String,
        farmName: String, area: Double, crop: String, soilType: String, irrigationType: String,
        sowingDate: String, latitude: Double, longitude: Double, photoUrl: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val active = _activeFarmer.value
            val newEntity = FarmerEntity(
                id = active?.id ?: 0, // overwrite if exists, or auto-generate
                name = name,
                age = age,
                phone = phone,
                village = village,
                district = district,
                state = state,
                language = preferredLanguage,
                farmName = farmName,
                latitude = latitude,
                longitude = longitude,
                area = area,
                crop = crop,
                soilType = soilType,
                irrigationType = irrigationType,
                sowingDate = sowingDate,
                weatherHistory = active?.weatherHistory ?: "Stable sunshine",
                waterStatus = active?.waterStatus ?: "Optimum",
                healthScore = active?.healthScore ?: 90,
                diseaseHistory = active?.diseaseHistory ?: "",
                communityAlerts = active?.communityAlerts ?: "",
                aiRecommendations = active?.aiRecommendations ?: "Analyze soil moisture; maintain composting timeline.",
                timelineEventsJson = active?.timelineEventsJson ?: "[]",
                farmPhoto = if (photoUrl.isNotEmpty()) photoUrl else "https://images.unsplash.com/photo-1500937386664-56d1dfef3854?w=400&q=80",
                isUserCreated = true
            )
            val insertedId = repository.insertFarmer(newEntity)
            if (active == null) {
                _selectedFarmerId.value = insertedId.toInt()
            }
        }
    }

    fun submitCommunityAlert(title: String, description: String, crop: String, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val active = _activeFarmer.value
            val alert = AlertEntity(
                title = title,
                location = "${active?.village ?: "Local"}, ${active?.district ?: "Region"}",
                crop = crop,
                status = status.uppercase(),
                time = "Just now",
                description = description,
                reporterName = active?.name ?: "Anonymous Farmer"
            )
            repository.insertAlert(alert)
        }
    }

    // 7. Gemini Chat Interface with Auto Language Detection and Voice TTS
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage(text, true)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val contextText = """
                You are Anna-Data AI, the state-of-the-art agricultural digital twin assistant for the farm named "${_activeFarmer.value?.farmName}" of farmer "${_activeFarmer.value?.name}".
                Farm profile details: Crop: ${_activeFarmer.value?.crop}, Soil: ${_activeFarmer.value?.soilType}, Area: ${_activeFarmer.value?.area} acres, Village: ${_activeFarmer.value?.village}, State: ${_activeFarmer.value?.state}, Irrigation: ${_activeFarmer.value?.irrigationType}.
                
                Mandatory Multi-Language & Voice requirement:
                - Detect the language of the user's input. The user might type in Telugu, Hindi, Tamil, Kannada, Malayalam, Marathi, Gujarati, Punjabi, Bengali, Odia, or English (including natural voice transcripts or transliteration like "aaj barish hogi kya" or "వరి పంట తెగులు").
                - Always respond natively in the exact language detected (using high-quality localized native script).
                - Prepend your response with a meta tag indicating the auto-detected language of the format: `[DETECTED_LANGUAGE: LanguageName]` (e.g., `[DETECTED_LANGUAGE: Telugu]` or `[DETECTED_LANGUAGE: Hindi]`).
                - Ensure the advice contains actionable, professional intelligence covering: Cause/Reason, Solution/Treatment, Prevention, Government Schemes/Subsidies, and Market Price advice.
            """.trimIndent()

            val response = withContext(Dispatchers.IO) {
                RetrofitClient.generateAiResponse(text, contextText)
            }
            
            _chatMessages.value = _chatMessages.value + ChatMessage(response, false)
            _isChatLoading.value = false

            // Auto-speak the AI's response for voice-enabled farmers!
            val detectedLang = if (response.contains("[DETECTED_LANGUAGE:")) {
                response.substringAfter("[DETECTED_LANGUAGE:").substringBefore("]").trim()
            } else {
                preferredLanguage
            }
            speakText(response, detectedLang)
        }
    }

    // 8. Crop & Soil Scanner AI (Supports multiple photo types)
    private val _scanPhotoType = MutableStateFlow("Leaf")
    val scanPhotoType = _scanPhotoType.asStateFlow()

    fun setScanPhotoType(type: String) {
        _scanPhotoType.value = type
    }

    fun appendDiseaseToHistory(diseaseName: String) {
        val active = _activeFarmer.value ?: return
        val currentHistory = active.diseaseHistory
        val cleanName = diseaseName.trim().replace(",", " / ")
        val newHistory = if (currentHistory.isBlank()) {
            cleanName
        } else {
            val list = currentHistory.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            if (!list.contains(cleanName)) {
                list.add(cleanName)
            }
            list.joinToString(",")
        }
        viewModelScope.launch(Dispatchers.IO) {
            val updated = active.copy(diseaseHistory = newHistory)
            repository.insertFarmer(updated)
        }
    }

    fun analyzeCropImage(base64Image: String, photoType: String, useSearch: Boolean = false) {
        _isDiseaseLoading.value = true
        _diseaseResult.value = null
        _scanPhotoType.value = photoType

        viewModelScope.launch {
            val offlinePrediction = withContext(Dispatchers.Default) {
                try {
                    val decodedBytes = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT)
                    val bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                    if (bitmap != null) {
                        classifier.analyzeImageOffline(bitmap, photoType)
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            }

            val hasInternet = withContext(Dispatchers.IO) { isNetworkAvailable() }
            val apiKey = com.example.BuildConfig.GEMINI_API_KEY

            val finalResponse = if (hasInternet && apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                withContext(Dispatchers.IO) {
                    try {
                        val response = RetrofitClient.analyzeCropImage(base64Image, photoType, useSearch = useSearch)
                        if (response.startsWith("API Connection Error")) {
                            offlinePrediction?.toFormattedReport(photoType) ?: "Offline report generation failed."
                        } else {
                            response
                        }
                    } catch (e: Exception) {
                        offlinePrediction?.toFormattedReport(photoType) ?: "Offline report generation failed."
                    }
                }
            } else {
                offlinePrediction?.toFormattedReport(photoType) ?: "Offline report generation failed."
            }

            _diseaseResult.value = finalResponse
            _isDiseaseLoading.value = false

            // Extract and save diagnosed disease or soil class to Digital Twin history
            val extractedName = if (finalResponse.contains("DISEASE NAME:")) {
                finalResponse.substringAfter("DISEASE NAME:").substringBefore("\n").trim()
            } else if (finalResponse.contains("SOIL TYPE:")) {
                finalResponse.substringAfter("SOIL TYPE:").substringBefore("\n").trim()
            } else if (finalResponse.contains("DOCUMENT TYPE:")) {
                finalResponse.substringAfter("DOCUMENT TYPE:").substringBefore("\n").trim()
            } else {
                ""
            }

            if (extractedName.isNotEmpty() && !extractedName.startsWith("(") && !extractedName.contains("Not available", ignoreCase = true)) {
                appendDiseaseToHistory(extractedName)
            }
        }
    }

    fun analyzeLeafImage(base64Image: String) {
        analyzeCropImage(base64Image, "Leaf", useSearch = false)
    }

    fun resetDiseaseAnalysis() {
        _diseaseResult.value = null
    }

    // 9. Text To Speech (TTS) System
    private var textToSpeech: android.speech.tts.TextToSpeech? = null
    private var isTtsInitialized = false

    fun initTts() {
        if (textToSpeech != null) return
        textToSpeech = android.speech.tts.TextToSpeech(getApplication()) { status ->
            if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                isTtsInitialized = true
            }
        }
    }

    fun speakText(text: String, languageName: String = "") {
        if (!isTtsInitialized) {
            initTts()
        }
        viewModelScope.launch {
            for (i in 1..10) {
                if (isTtsInitialized) break
                kotlinx.coroutines.delay(200)
            }
            if (isTtsInitialized) {
                val locale = when (languageName.lowercase()) {
                    "telugu", "te" -> java.util.Locale("te", "IN")
                    "hindi", "hi" -> java.util.Locale("hi", "IN")
                    "tamil", "ta" -> java.util.Locale("ta", "IN")
                    "kannada", "kn" -> java.util.Locale("kn", "IN")
                    "malayalam", "ml" -> java.util.Locale("ml", "IN")
                    "marathi", "mr" -> java.util.Locale("mr", "IN")
                    "gujarati", "gu" -> java.util.Locale("gu", "IN")
                    "punjabi", "pa" -> java.util.Locale("pa", "IN")
                    "bengali", "bn" -> java.util.Locale("bn", "IN")
                    "odia", "or" -> java.util.Locale("or", "IN")
                    else -> java.util.Locale.US
                }
                textToSpeech?.language = locale
                
                val cleanText = text
                    .replace(Regex("\\[[^\\]]+\\]"), "")
                    .replace("*", "")
                    .replace("#", "")
                    .trim()
                
                textToSpeech?.speak(cleanText, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "AnnaDataTTS")
            }
        }
    }

    fun stopTts() {
        textToSpeech?.stop()
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
    }
}
