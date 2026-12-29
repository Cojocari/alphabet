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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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

private data class DayNightItem(
    val emoji: String,
    val nameEn: String,
    val nameRo: String,
    val isDay: Boolean,
)

private val DayNightItems = listOf(
    DayNightItem("☀️", "sun", "soare", true),
    DayNightItem("🐓", "rooster", "cocoș", true),
    DayNightItem("🦋", "butterfly", "fluture", true),
    DayNightItem("🌻", "sunflower", "floarea-soarelui", true),
    DayNightItem("🐝", "bee", "albină", true),
    DayNightItem("🌈", "rainbow", "curcubeu", true),
    DayNightItem("🌙", "moon", "lună", false),
    DayNightItem("⭐", "stars", "stele", false),
    DayNightItem("🦉", "owl", "bufniță", false),
    DayNightItem("🦇", "bat", "liliac", false),
    DayNightItem("🌜", "crescent", "semilună", false),
    DayNightItem("🦔", "hedgehog", "arici", false),
)

/**
 * Day & Night: tap an object to sort it into daytime or night-time. The day side
 * has a sunny sky gradient and the night side has a dark blue one.
 */
@Composable
fun DayNightScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val available = remember { mutableStateListOf(*DayNightItems.shuffled().take(8).toTypedArray()) }
    val dayPile = remember { mutableStateListOf<DayNightItem>() }
    val nightPile = remember { mutableStateListOf<DayNightItem>() }

    fun sort(item: DayNightItem) {
        sfx.tap()
        available.remove(item)
        val name = if (isRo) item.nameRo else item.nameEn
        if (item.isDay) {
            dayPile.add(item)
            speaker.say(if (isRo) "$name apare ziua!" else "The $name is during the day!")
        } else {
            nightPile.add(item)
            speaker.say(if (isRo) "$name apare noaptea!" else "The $name is at night!")
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expDayNight, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val objSize = minOf(maxWidth / 5, maxHeight / 7, 72.dp)
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (available.isEmpty())
                        (if (isRo) "Bravo! Ai sortat toate!" else "Great! You sorted them all!")
                    else t.expTryIt,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                // Objects to sort
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    available.forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .size(objSize)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(FeltColors.Cream)
                                .bouncyClick { sort(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(item.emoji, fontSize = (objSize.value * 0.5f).sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Day and Night zones
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Day side
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF81D4FA), Color(0xFFE1F5FE)),
                                )
                            ),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("☀️", fontSize = 32.sp)
                            Text(
                                if (isRo) "Zi" else "Day",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFE65100),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                dayPile.forEach { Text(it.emoji, fontSize = 28.sp) }
                            }
                        }
                    }
                    // Night side
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1A237E), Color(0xFF283593)),
                                )
                            ),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("🌙", fontSize = 32.sp)
                            Text(
                                if (isRo) "Noapte" else "Night",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFFD54F),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                nightPile.forEach { Text(it.emoji, fontSize = 28.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}
