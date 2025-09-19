package com.amirreza.weatherapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amirreza.weatherapp.data.repository.WeatherRepository
import com.amirreza.weatherapp.data.remote.RetrofitInstance
import com.amirreza.weatherapp.data.model.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository(RetrofitInstance.api)
    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Empty)
    val weatherState: StateFlow<WeatherUiState> = _weatherState

    private val apiKey = "f45ac5892f8cecc1cd09035544542f54"

    fun fetchWeather(city: String) {
        val cleanCity = city.trim()

        if (cleanCity.isBlank()) {
            return
        }

        _weatherState.value = WeatherUiState.Loading
        viewModelScope.launch {
            try {
                val response = repository.getWeather(cleanCity, apiKey)
                _weatherState.value = WeatherUiState.Success(response, cleanCity)
            }
            // Start of the new, detailed error handling
            catch (e: HttpException) {
                // This block handles server response errors (e.g., 404, 401)
                val errorMessage = when (e.code()) {
                    404 -> "شهر مورد نظر یافت نشد."
                    401 -> "کلید API نامعتبر است."
                    else -> "خطای سرور: ${e.code()}"
                }
                _weatherState.value = WeatherUiState.Error(errorMessage)
            } catch (e: IOException) {
                // This block handles network connectivity errors (e.g., no internet)
                _weatherState.value = WeatherUiState.Error("خطای شبکه. لطفاً اتصال اینترنت خود را بررسی کنید.")
            } catch (e: Exception) {
                // This is a general catch-all for any other unexpected errors
                _weatherState.value = WeatherUiState.Error("یک خطای پیش‌بینی نشده رخ داد.")
            }
            // End of the new error handling
        }
    }
}

sealed class WeatherUiState {
    object Empty : WeatherUiState()
    object Loading : WeatherUiState()
    data class Success(val data: WeatherResponse, val city: String) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}