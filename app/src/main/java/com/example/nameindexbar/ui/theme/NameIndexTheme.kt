package com.example.nameindexbar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val IndexNavy = Color(0xFF214162)
val NameBlue = Color(0xFF336598)
val HeaderBackground = Color(0xFFE0E0E0)
val HeaderText = Color(0xFF454545)
val SearchFill = Color(0xFFF3F3F3)
val DividerColor = Color(0xFFEEEEEE)
val RailPressed = Color(0x99C60000)
val BubbleTop = Color(0xFFC6EF55)
val BubbleBottom = Color(0xFF7CB518)
val BubbleStroke = Color(0xFF5C8A12)

private val LightColors = lightColorScheme(
    primary = IndexNavy,
    onPrimary = Color.White,
    background = Color.White,
    surface = Color.White,
)

@Composable
fun NameIndexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content,
    )
}
