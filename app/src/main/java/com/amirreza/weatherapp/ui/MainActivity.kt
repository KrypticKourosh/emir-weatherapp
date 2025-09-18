package com.amirreza.weatherapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.amirreza.weatherapp.data.model.WeatherResponse
import com.amirreza.weatherapp.viewmodel.WeatherUiState
import com.amirreza.weatherapp.viewmodel.WeatherViewModel
import com.amirreza.weatherapp.ui.theme.WeatherappTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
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

@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val weatherState by viewModel.weatherState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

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
                is WeatherUiState.Empty -> InfoMessage(message = " " + "نام یک شهر را جستجو کنید.")
            }
        }
    }
}

@Composable
fun SearchSection(onSearch: (String) -> Unit) {
    var city by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "اپلیکیشن آب و هوا 🌦️",
            style = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White),
            modifier = Modifier.padding(bottom = 16.dp)
        )
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("مثال: Tehran") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                cursorColor = Color.White,
                focusedLabelColor = Color.White,
                unfocusedLabelColor = Color.LightGray,
                focusedIndicatorColor = Color.White,
                unfocusedIndicatorColor = Color.LightGray,
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { if (city.isNotBlank()) onSearch(city) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF39C12)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {

            Text("جستجو", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WeatherInfoCard(data: WeatherResponse, city: String) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(500)) + slideInVertically(initialOffsetY = { it / 2 }),
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 32.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = city.replaceFirstChar { it.uppercase() },
                    style = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(16.dp))
                AsyncImage(
                    model = "https://openweathermap.org/img/wn/${data.weather.firstOrNull()?.icon}@4x.png",
                    contentDescription = "Weather Icon",
                    modifier = Modifier.size(120.dp)
                )
                Text(
                    text = "${data.main.temp.roundToInt()}°",
                    style = TextStyle(fontSize = 90.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = (-0.05).em)
                )
                Text(
                    text = data.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "نامشخص",
                    style = TextStyle(fontSize = 26.sp, color = Color.White, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    InfoItem(title = "دمای حسی", value = "${data.main.feels_like.roundToInt()}°C")
                    InfoItem(title = "رطوبت", value = "${data.main.humidity}%")
                }
            }
        }
    }
}

@Composable
fun ShimmerLoadingCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "infinite transition")
    val xShimmer = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "x shimmer"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.3f),
            Color.White.copy(alpha = 0.1f),
            Color.White.copy(alpha = 0.3f),
        ),
        start = Offset(xShimmer.value - 300f, 0f),
        end = Offset(xShimmer.value, 0f)
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(120.dp).clip(RoundedCornerShape(12.dp)).background(shimmerBrush))
            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.height(48.dp).width(120.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.height(32.dp).width(180.dp).clip(RoundedCornerShape(8.dp)).background(shimmerBrush))
        }
    }
}

@Composable
fun InfoItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = TextStyle(color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = TextStyle(color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
fun ErrorMessage(message: String) {
    Text(
        text = message,
        color = Color(0xFFFADBD8),
        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
fun InfoMessage(message: String) {
    Text(
        text = message,
        color = Color.White.copy(alpha = 0.8f),
        style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        modifier = Modifier.padding(16.dp)
    )
}