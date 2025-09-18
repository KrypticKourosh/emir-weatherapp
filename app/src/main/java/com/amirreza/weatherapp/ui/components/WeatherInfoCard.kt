package com.amirreza.weatherapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.amirreza.weatherapp.ui.theme.persianFontFamily
import kotlin.math.roundToInt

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
        val cardShape = RoundedCornerShape(20.dp) // Define shape once to reuse

        Card(
            shape = cardShape,
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent // Keep the background transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                // This is the new border modifier
                .border(
                    width = 1.dp, // Same thickness as OutlinedTextField
                    brush = Brush.verticalGradient( // Creates the gradient effect
                        colors = listOf(
                            Color.White.copy(alpha = 0.6f), // More solid at the top
                            Color.White.copy(alpha = 0.2f)  // Fades at the bottom
                        )
                    ),
                    shape = cardShape // IMPORTANT: Border shape must match card shape
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Keep elevation at 0
        ) {
            Column(
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = city.replaceFirstChar { it.uppercase() },
                    style = TextStyle(fontFamily = persianFontFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                )
                Spacer(modifier = Modifier.height(16.dp))
                AsyncImage(
                    model = "https://openweathermap.org/img/wn/${
                        data.weather.firstOrNull()?.icon
                    }@4x.png",
                    contentDescription = "Weather Icon",
                    modifier = Modifier.size(100.dp)
                )
                Text(
                    text = "${data.main.temp.roundToInt()}°",
                    style = TextStyle(fontFamily = persianFontFamily, fontSize = 80.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = (-0.05).em)
                )
                Text(
                    text = data.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() }
                        ?: "نامشخص",
                    style = TextStyle(fontFamily = persianFontFamily, fontSize = 26.sp, color = Color.White, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(24.dp))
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
fun InfoItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = TextStyle(fontFamily = persianFontFamily, color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = TextStyle(fontFamily = persianFontFamily, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold))
    }
}