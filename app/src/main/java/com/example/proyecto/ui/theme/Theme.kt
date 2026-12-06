package com.example.proyecto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EcoColorScheme = lightColorScheme(
    primary = Color(0xFF0B3D2E),
    onPrimary = Color.White,
    secondary = Color(0xFF2E7D6B),
    onSecondary = Color.White,
    background = Color(0xFFF5F7F6),
    onBackground = Color(0xFF1A1C1B),
    surface = Color(0xFFF5F7F6),
    onSurface = Color(0xFF1A1C1B)
)

@Composable
fun ProyectoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EcoColorScheme,
        typography = Typography,
        content = content
    )
}