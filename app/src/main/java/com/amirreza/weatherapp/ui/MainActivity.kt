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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amirreza.weatherapp.viewmodel.WeatherUiState
import com.amirreza.weatherapp.viewmodel.WeatherViewModel
import com.amirreza.weatherapp.ui.components.ErrorMessage
import com.amirreza.weatherapp.ui.components.InfoMessage
import com.amirreza.weatherapp.ui.components.SearchSection
import com.amirreza.weatherapp.ui.components.WeatherInfoCard
import com.amirreza.weatherapp.ui.theme.WeatherappTheme
import com.amirreza.weatherapp.ui.theme.persianFontFamily

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WeatherappTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF26A69A),
                                        Color(0xFF004D40)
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
fun WeatherScreen(viewModel: WeatherViewModel, modifier: Modifier = Modifier) {
    val weatherState by viewModel.weatherState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        SearchSection(onSearch = { city ->
            viewModel.fetchWeather(city)
        })

        AnimatedContent(
            targetState = weatherState,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            }, label = "Content Animation"
        ) { state ->
            when (state) {
                // Changed: Replaced ShimmerLoadingCard with a CircularProgressIndicator
                is WeatherUiState.Loading -> CircularProgressIndicator(color = Color.White)
                is WeatherUiState.Success -> WeatherInfoCard(data = state.data, city = state.city)
                is WeatherUiState.Error -> ErrorMessage(message = state.message)
                is WeatherUiState.Empty -> InfoMessage(message = "")
            }
        }
    }
}

// These are here because we previously deleted the StatusComposables.kt file
@Composable
fun ErrorMessage(message: String) {
    Text(
        text = message,
        color = Color(0xFFFADBD8),
        style = TextStyle(fontFamily = persianFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
fun InfoMessage(message: String) {
    Text(
        text = message,
        color = Color.White.copy(alpha = 0.8f),
        style = TextStyle(fontFamily = persianFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        modifier = Modifier.padding(16.dp)
    )
}