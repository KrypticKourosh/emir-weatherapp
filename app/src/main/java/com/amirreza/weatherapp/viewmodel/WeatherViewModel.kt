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
        _weatherState.value = WeatherUiState.Loading

        viewModelScope.launch {
            try {
                val response = repository.getWeather(city, apiKey)

                _weatherState.value = WeatherUiState.Success(response, city)

            } catch (e: Exception) {
                _weatherState.value = WeatherUiState.Error("خطا در دریافت اطلاعات: ${e.message}")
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