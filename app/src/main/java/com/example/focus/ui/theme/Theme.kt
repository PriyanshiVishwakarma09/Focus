package com.example.focus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// "Cozy Cocoa" palette
val Cream = Color(0xFFFFF6E9)
val Milk = Color(0xFFFFFDF8)
val Latte = Color(0xFFEBD5BC)
val Oat = Color(0xFFF3DFC3)
val Caramel = Color(0xFF9A6038)
val CaramelDark = Color(0xFF6E3F22)
val Cocoa = Color(0xFF4A2C1D)
val Mocha = Color(0xFF7A5A47)
val Blush = Color(0xFFF2B8B0)
val Matcha = Color(0xFFB7C79A)
val Butter = Color(0xFFF6D98B)

// System font (no custom font files needed)
val Fredoka: FontFamily = FontFamily.Default
val Nunito: FontFamily = FontFamily.Default

@Composable
fun FocusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Caramel, onPrimary = Milk,
            background = Cream, onBackground = Cocoa,
            surface = Milk, onSurface = Cocoa,
            secondaryContainer = Latte, onSecondaryContainer = Cocoa,
            error = Color(0xFFB3412F)
        ),
        content = content
    )
}