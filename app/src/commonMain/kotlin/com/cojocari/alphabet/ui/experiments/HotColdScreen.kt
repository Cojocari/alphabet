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

private data class TempItem(val emoji: String, val nameEn: String, val nameRo: String, val hot: Boolean)

private val TempItems = listOf(
    TempItem("☀️", "sun", "soare", true),
    TempItem("🔥", "fire", "foc", true),
    TempItem("🍵", "hot tea", "ceai fierbinte", true),
    TempItem("🌋", "volcano", "vulcan", true),
    TempItem("🕯️", "candle", "lumânare", true),
    TempItem("❄️", "snowflake", "fulg de nea", false),
    TempItem("🍦", "ice cream", "înghețată", false),
    TempItem("⛄", "snowman", "om de zăpadă", false),
    TempItem("🧊", "ice cube", "cub de gheață", false),
    TempItem("🥶", "freezing", "ger", false),
)

/**
 * Hot & Cold: tap an object to sort it. It goes to the hot side (red) or cold side (blue).
 */
@Composable
fun HotColdScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val available = remember { mutableStateListOf(*TempItems.shuffled().take(8).toTypedArray()) }
    val hotPile = remember { mutableStateListOf<TempItem>() }
    val coldPile = remember { mutableStateListOf<TempItem>() }

    fun sort(item: TempItem) {
        sfx.tap()
        available.remove(item)
        val name = if (isRo) item.nameRo else item.nameEn
        if (item.hot) {
            hotPile.add(item)
            speaker.say(if (isRo) "$name e cald!" else "The $name is hot!")
        } else {
            coldPile.add(item)
            speaker.say(if (isRo) "$name e rece!" else "The $name is cold!")
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expHotCold, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        ExperimentWarning(t.expWarningAdult, Color(0xFFC62828))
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
                // Hot and cold piles
                Row(
                    Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Hot side
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFFFCDD2)),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("🔥", fontSize = 32.sp)
                            Text(
                                if (isRo) "Cald" else "Hot",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFC62828),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                hotPile.forEach { Text(it.emoji, fontSize = 28.sp) }
                            }
                        }
                    }
                    // Cold side
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFBBDEFB)),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("❄️", fontSize = 32.sp)
                            Text(
                                if (isRo) "Rece" else "Cold",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF1565C0),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                coldPile.forEach { Text(it.emoji, fontSize = 28.sp) }
                            }
                        }
                    }
                }
            }
        }
    }
}
