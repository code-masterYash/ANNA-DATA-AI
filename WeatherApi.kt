package com.example.network

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar

data class WeatherData(
    val temp: Double,
    val humidity: Int,
    val windSpeed: Double,
    val rainPrediction: String, // "High", "Moderate", "None"
    val isRainingTomorrow: Boolean,
    val sunrise: String,
    val sunset: String,
    val forecast7Days: List<ForecastDay>
)

data class ForecastDay(
    val dayOfWeek: String,
    val temp: Double,
    val weatherCondition: String, // "Sunny", "Cloudy", "Rainy", "Thunderstorm"
    val iconResName: String
)

object WeatherService {

    // Helper to generate realistic simulated weather for Indian locations if API is not active
    fun getSimulatedWeather(latitude: Double, longitude: Double): WeatherData {
        // Base values on latitude/longitude (Southern/Central India is warmer, Punjab/North is moderate)
        val isNorth = latitude > 25.0
        val baseTemp = if (isNorth) 32.0 else 30.0
        val isRainySeason = true // July is peak monsoon in India!
        
        val rainPrediction = if (isRainySeason && (longitude.toInt() % 2 == 0)) "High" else "Moderate"
        val isRainingTomorrow = rainPrediction == "High"
        
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val currentDayIndex = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1 // 0-indexed starting Sunday in calendar, adjust.
        
        val forecast = mutableListOf<ForecastDay>()
        for (i in 0 until 7) {
            val dayName = days[(currentDayIndex + i) % 7]
            val tempOffset = (i * 0.7 - 2.0) % 3.0
            val condition = when ((i + latitude.toInt()) % 4) {
                0 -> "Sunny"
                1 -> "Cloudy"
                2 -> "Rainy"
                else -> "Thunderstorm"
            }
            forecast.add(
                ForecastDay(
                    dayOfWeek = dayName,
                    temp = Math.round((baseTemp + tempOffset) * 10) / 10.0,
                    weatherCondition = condition,
                    iconResName = when (condition) {
                        "Sunny" -> "wb_sunny"
                        "Cloudy" -> "cloud"
                        "Rainy" -> "umbrella"
                        else -> "thunderstorm"
                    }
                )
            )
        }

        return WeatherData(
            temp = baseTemp + 1.2,
            humidity = if (isRainySeason) 82 else 45,
            windSpeed = 14.5,
            rainPrediction = rainPrediction,
            isRainingTomorrow = isRainingTomorrow,
            sunrise = "05:42 AM",
            sunset = "06:51 PM",
            forecast7Days = forecast
        )
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): WeatherData = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.OPENWEATHER_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_OPENWEATHER_API_KEY" || apiKey == "OPENWEATHER_API_KEY") {
            return@withContext getSimulatedWeather(latitude, longitude)
        }

        try {
            // Fetch real OpenWeather
            val urlString = "https://api.openweathermap.org/data/2.5/weather?lat=$latitude&lon=$longitude&appid=$apiKey&units=metric"
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 3000
            connection.readTimeout = 3000
            
            if (connection.responseCode == 200) {
                val responseString = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseString)
                val main = json.getJSONObject("main")
                val wind = json.getJSONObject("wind")
                val sys = json.getJSONObject("sys")
                
                val temp = main.getDouble("temp")
                val humidity = main.getInt("humidity")
                val windSpeed = wind.getDouble("speed")
                
                // Fetch simulated forecast to combine for simple 7-day since Free OpenWeather key only has current weather
                val simulated = getSimulatedWeather(latitude, longitude)
                
                val isRaining = json.getJSONArray("weather").getJSONObject(0).getString("main").contains("Rain", ignoreCase = true)

                WeatherData(
                    temp = temp,
                    humidity = humidity,
                    windSpeed = windSpeed,
                    rainPrediction = if (isRaining) "High" else "Moderate",
                    isRainingTomorrow = isRaining || simulated.isRainingTomorrow,
                    sunrise = simulated.sunrise,
                    sunset = simulated.sunset,
                    forecast7Days = simulated.forecast7Days
                )
            } else {
                getSimulatedWeather(latitude, longitude)
            }
        } catch (e: Exception) {
            getSimulatedWeather(latitude, longitude)
        }
    }
}
