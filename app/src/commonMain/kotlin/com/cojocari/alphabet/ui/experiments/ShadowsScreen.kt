package com.cojocari.alphabet.ui.experiments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick

private data class ShadowItem(val emoji: String, val nameEn: String, val nameRo: String)

private val ShadowItems = listOf(
    ShadowItem("🐱", "cat", "pisică"),
    ShadowItem("🐶", "dog", "câine"),
    ShadowItem("🐦", "bird", "pasăre"),
    ShadowItem("🦋", "butterfly", "fluture"),
    ShadowItem("🐟", "fish", "pește"),
    ShadowItem("🌳", "tree", "copac"),
    ShadowItem("🏠", "house", "casă"),
    ShadowItem("⭐", "star", "stea"),
    ShadowItem("🚗", "car", "mașină"),
    ShadowItem("✈️", "airplane", "avion"),
)

/**
 * Shadows: tap a thing and see its shadow appear — the emoji shrinks and a dark
 * silhouette (the same emoji in dark grey) shows next to it. The voice names the object.
 */
@Composable
fun ShadowsScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val items = remember { ShadowItems.shuffled().take(8) }
    var revealed by remember { mutableIntStateOf(-1) }

    fun reveal(index: Int) {
        sfx.tap()
        revealed = index
        val item = items[index]
        val name = if (isRo) item.nameRo else item.nameEn
        speaker.say(if (isRo) "Umbra de $name!" else "A $name shadow!")
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expShadows, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        // No real-life safety warning: shadows are safe and clean.
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val tileSize = minOf(maxWidth / 4.5f, maxHeight / 5, 100.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (isRo) "Atinge un obiect să-i vezi umbra!" else "Tap to see its shadow!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                // Sun
                Text("☀️", fontSize = 48.sp)
                Spacer(Modifier.height(4.dp))
                items.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEachIndexed { j, item ->
                            val idx = items.indexOf(item)
                            val shown = idx == revealed
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // Object
                                Box(
                                    modifier = Modifier
                                        .size(tileSize)
                                        .shadow(4.dp, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFFFF8E1))
                                        .bouncyClick { reveal(idx) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(item.emoji, fontSize = (tileSize.value * 0.45f).sp)
                                }
                                Spacer(Modifier.height(4.dp))
                                // Shadow (dark silhouette)
                                Box(
                                    modifier = Modifier
                                        .size(tileSize * 0.7f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (shown) Color(0xFF37474F) else Color(0xFFE0E0E0))
                                        .alpha(if (shown) 1f else 0.3f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (shown) {
                                        Text(
                                            item.emoji,
                                            fontSize = (tileSize.value * 0.3f).sp,
                                            modifier = Modifier.alpha(0.4f),
                                        )
                                    } else {
                                        Text("?", fontSize = (tileSize.value * 0.25f).sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
