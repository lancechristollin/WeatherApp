package com.example.weatherapp.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BleuCiel = Color(0xFF1E88E5)
val JauneSoleil = Color(0xFFFFB300)
val GrisNuage = Color(0xFF607D8B)

private val Clair = lightColorScheme(
    primary = BleuCiel, secondary = JauneSoleil, tertiary = GrisNuage,
    background = Color(0xFFF4F9FF), surface = Color.White
)
private val Sombre = darkColorScheme(
    primary = Color(0xFF90CAF9), secondary = Color(0xFFFFCA28), tertiary = Color(0xFFB0BEC5)
)

@Composable
fun ThemeMeteo(contenu: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Sombre else Clair, content = contenu)
