package com.cojocari.alphabet.data

import androidx.compose.ui.graphics.Color

/** A colour to learn, with something that has that colour. Names live in Strings.colorNames. */
class ArtColor(val color: Color, val example: String)

val ArtColors = listOf(
    ArtColor(Color(0xFFE30613), "🍎"), // red
    ArtColor(Color(0xFFFF7B00), "🍊"), // orange
    ArtColor(Color(0xFFFFC400), "🍌"), // yellow
    ArtColor(Color(0xFF00B140), "🐸"), // green
    ArtColor(Color(0xFF0066FF), "🐳"), // blue
    ArtColor(Color(0xFF7B1FA2), "🍇"), // purple
    ArtColor(Color(0xFFFF2E88), "🌸"), // pink
    ArtColor(Color(0xFF7B3F00), "🐻"), // brown
    ArtColor(Color(0xFF111111), "🎩"), // black
    ArtColor(Color(0xFFFFFFFF), "☁️"), // white
)

/** A shape to learn: how to draw it as text, and a real thing with that shape. */
class Shape(val glyph: String, val example: String)

val Shapes = listOf(
    Shape("●", "⚽"),
    Shape("■", "🎁"),
    Shape("▲", "🍕"),
    Shape("★", "⭐"),
    Shape("♥", "❤️"),
    Shape("◆", "💎"),
)
