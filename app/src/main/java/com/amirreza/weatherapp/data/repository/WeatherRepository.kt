package com.amirreza.weatherapp.data.repository

import com.amirreza.weatherapp.data.remote.WeatherApiService
import com.amirreza.weatherapp.data.model.WeatherResponse

class WeatherRepository(private val apiService: WeatherApiService) {
    suspend fun getWeather(city: String, apiKey: String): WeatherResponse {
        return apiService.getWeather(city, apiKey)
    }
}