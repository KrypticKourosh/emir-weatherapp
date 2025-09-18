package com.amirreza.weatherapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amirreza.weatherapp.ui.theme.persianFontFamily

@OptIn(ExperimentalComposeUiApi::class) // Required for LocalSoftwareKeyboardController
@Composable
fun SearchSection(onSearch: (String) -> Unit) {
    var city by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current // Controller to hide the keyboard

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "اپلیکیشن آب و هوا 🌦️",
            style = TextStyle(
                fontFamily = persianFontFamily,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("نام شهر") },
            placeholder = { Text("مثال: تهران") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            textStyle = TextStyle(
                fontFamily = persianFontFamily,
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Right
            ),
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
            ),
            // Added: Tell the keyboard to show a "Search" button
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            // Added: Define the action to perform when the keyboard's search button is pressed
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (city.isNotBlank()) {
                        onSearch(city)
                        keyboardController?.hide() // Hide the keyboard
                    }
                }
            ),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search Icon",
                    tint = Color.White,
                    modifier = Modifier
                        .clickable {
                            if (city.isNotBlank()) {
                                onSearch(city)
                                keyboardController?.hide() // Also hide keyboard on icon click
                            }
                        }
                        .graphicsLayer(scaleX = -1f)
                )
            }
        )
    }
}