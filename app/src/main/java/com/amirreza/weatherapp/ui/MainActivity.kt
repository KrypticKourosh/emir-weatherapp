package com.amirreza.weatherapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.amirreza.weatherapp.viewmodel.WeatherUiState
import com.amirreza.weatherapp.viewmodel.WeatherViewModel
import com.amirreza.weatherapp.ui.components.ErrorMessage
import com.amirreza.weatherapp.ui.components.InfoMessage
import com.amirreza.weatherapp.ui.components.SearchSection
import com.amirreza.weatherapp.ui.components.ShimmerLoadingCard
import com.amirreza.weatherapp.ui.components.WeatherInfoCard
import com.amirreza.weatherapp.ui.theme.WeatherappTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Set the layout direction for the entire app to Right-to-Left
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WeatherappTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF3A7BD5),
                                        Color(0xFF004E92)
                                    )
                                )
                            )
                    ) {
                        WeatherScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val weatherState by viewModel.weatherState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        SearchSection(onSearch = { city ->
            viewModel.fetchWeather(city)
        })

        Spacer(modifier = Modifier.height(32.dp))

        AnimatedContent(
            targetState = weatherState,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            }, label = "Content Animation"
        ) { state ->
            when (state) {
                is WeatherUiState.Loading -> ShimmerLoadingCard()
                is WeatherUiState.Success -> WeatherInfoCard(data = state.data, city = state.city)
                is WeatherUiState.Error -> ErrorMessage(message = state.message)
                is WeatherUiState.Empty -> InfoMessage(message = "")
            }
        }
    }
}