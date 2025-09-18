package com.amirreza.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amirreza.weatherapp.data.repository.WeatherRepository
import com.amirreza.weatherapp.data.remote.RetrofitInstance
import com.amirreza.weatherapp.data.model.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository(RetrofitInstance.api)
    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val weatherState: StateFlow<WeatherUiState> = _weatherState

    private val apiKey = "f45ac5892f8cecc1cd09035544542f54"

    fun fetchWeather(city: String) {
        // 1. Trim whitespace from the input city string.
        val cleanCity = city.trim()

        // 2. Perform the blank check here instead of in the UI.
        if (cleanCity.isBlank()) {
            return
        }

        _weatherState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                // 3. Use the cleaned city name for the API call.
                val response = repository.getWeather(cleanCity, apiKey)
                // 4. Use the cleaned city name for the success state.
                _weatherState.value = WeatherUiState.Success(response, cleanCity)
            } catch (e: Exception) {
                _weatherState.value = WeatherUiState.Error("Failed to fetch data: ${e.message}")
            }
        }
    }
}

sealed class WeatherUiState {
    object Empty : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val data: WeatherResponse, val city: String) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}