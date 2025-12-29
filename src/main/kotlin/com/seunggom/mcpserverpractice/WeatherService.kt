package com.seunggom.mcpserverpractice

import org.springframework.ai.tool.annotation.Tool
import org.springframework.ai.tool.annotation.ToolParam
import org.springframework.stereotype.Service
import org.springframework.core.io.ClassPathResource

@Service
class WeatherService {
    private val weatherData = mutableMapOf<String, WeatherData>()

    init {
        loadWeatherData()
    }

    private fun loadWeatherData() {
        val resource = ClassPathResource("weather.csv")
        resource.inputStream.bufferedReader().use { reader ->
            // Skip header line
            reader.readLine()

            reader.forEachLine { line ->
                val columns = line.split(",")
                if (columns.size >= 4) {
                    val date = columns[0].trim()
                    val status = columns[1].trim()
                    val temperature = columns[2].trim().toDoubleOrNull() ?: 0.0
                    val humidity = columns[3].trim().toDoubleOrNull() ?: 0.0

                    weatherData[date] = WeatherData(
                        temperature = temperature,
                        humidity = humidity,
                        description = status
                    )
                }
            }
        }
    }

    @Tool(description = "Get weather information by date")
    fun getWeatherByDate(
        @ToolParam(description = "Date in YYYY-MM-DD format") date: String
    ): WeatherData? {
        return weatherData[date]
    }

    @Tool(description = "Add or update weather information for a specific date")
    fun addWeatherData(
        @ToolParam(description = "Date in YYYY-MM-DD format") date: String,
        @ToolParam(description = "Weather status (e.g., Sunny, Rainy, Cloudy)") status: String,
        @ToolParam(description = "Temperature in Celsius") temperature: Double,
        @ToolParam(description = "Humidity percentage (0-100)") humidity: Double
    ): String {
        weatherData[date] = WeatherData(
            temperature = temperature,
            humidity = humidity,
            description = status
        )
        return "Weather data for $date has been added/updated successfully"
    }

    @Tool(description = "Get all available weather dates")
    fun getAvailableDates(): List<String> {
        return weatherData.keys.sorted()
    }
}

data class WeatherData(
    val temperature: Double,
    val humidity: Double,
    val description: String
)

