package com.cojocari.alphabet.ui.experiments

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick

private data class FloatItem(
    val emoji: String,
    val nameEn: String,
    val nameRo: String,
    val floats: Boolean,
)

private val Items = listOf(
    FloatItem("🪵", "wood", "lemn", true),
    FloatItem("🏀", "ball", "minge", true),
    FloatItem("🍎", "apple", "măr", true),
    FloatItem("🧸", "teddy bear", "ursuleț", true),
    FloatItem("🍂", "leaf", "frunză", true),
    FloatItem("🪨", "rock", "piatră", false),
    FloatItem("🔑", "key", "cheie", false),
    FloatItem("🪙", "coin", "monedă", false),
    FloatItem("🔩", "bolt", "șurub", false),
    FloatItem("🧱", "brick", "cărămidă", false),
)

/**
 * Float or Sink: objects sit above the water line. Tap one to drop it in — it either
 * floats near the surface or sinks to the bottom, with a splash sound.
 */
@Composable
fun FloatSinkScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val available = remember { mutableStateListOf(*Items.shuffled().take(6).toTypedArray()) }
    val tested = remember { mutableStateListOf<Pair<FloatItem, Boolean>>() }

    fun drop(item: FloatItem) {
        sfx.tap()
        available.remove(item)
        tested.add(item to item.floats)
        val name = if (isRo) item.nameRo else item.nameEn
        if (item.floats) {
            speaker.say(if (isRo) "$name plutește!" else "The $name floats!")
        } else {
            speaker.say(if (isRo) "$name se scufundă!" else "The $name sinks!")
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expFloatSink, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        ExperimentWarning(t.expWarningMessy, Color(0xFFE65100))
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val wide = maxWidth > maxHeight
            val objSize = minOf(maxWidth / 7, maxHeight / 7, 72.dp)

            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (available.isEmpty())
                        (if (isRo) "Bravo! Ai încercat toate!" else "Great! You tried them all!")
                    else t.expTryIt,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                // Objects to drop
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    available.forEach { item ->
                        Box(
                            modifier = Modifier
                                .size(objSize)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(FeltColors.Cream)
                                .bouncyClick { drop(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(item.emoji, fontSize = (objSize.value * 0.55f).sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Water area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF81D4FA), Color(0xFF0288D1)),
                            )
                        ),
                ) {
                    // Floating items near the top, sinking items near the bottom
                    val floaters = tested.filter { it.second }
                    val sinkers = tested.filter { !it.second }
                    Column(Modifier.fillMaxSize().padding(12.dp)) {
                        // Float zone
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            floaters.forEach { (item, _) ->
                                Text(item.emoji, fontSize = (objSize.value * 0.5f).sp)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        // Sink zone
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        ) {
                            sinkers.forEach { (item, _) ->
                                Text(item.emoji, fontSize = (objSize.value * 0.5f).sp)
                            }
                        }
                    }
                    // Wave line
                    Text(
                        "~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 18.sp,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
