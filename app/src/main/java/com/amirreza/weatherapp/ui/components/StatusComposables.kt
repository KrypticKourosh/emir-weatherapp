package com.amirreza.weatherapp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.amirreza.weatherapp.ui.theme.persianFontFamily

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