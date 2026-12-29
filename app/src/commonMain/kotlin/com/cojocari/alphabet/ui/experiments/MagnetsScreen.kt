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

private data class MagnetItem(
    val emoji: String,
    val nameEn: String,
    val nameRo: String,
    val magnetic: Boolean,
)

private val MagnetItems = listOf(
    MagnetItem("🔑", "key", "cheie", true),
    MagnetItem("🪙", "coin", "monedă", true),
    MagnetItem("📎", "paper clip", "agrafă", true),
    MagnetItem("🔩", "bolt", "șurub", true),
    MagnetItem("🔔", "bell", "clopoțel", true),
    MagnetItem("🪵", "wood", "lemn", false),
    MagnetItem("🧸", "teddy bear", "ursuleț", false),
    MagnetItem("📄", "paper", "hârtie", false),
    MagnetItem("🍎", "apple", "măr", false),
    MagnetItem("🧱", "brick", "cărămidă", false),
)

/**
 * Magnets: tap an object to bring the magnet near it. Metal objects stick (✓),
 * non-metal objects don't react (✗).
 */
@Composable
fun MagnetsScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val items = remember { mutableStateListOf(*MagnetItems.shuffled().take(8).toTypedArray()) }
    val results = remember { mutableStateListOf<Pair<MagnetItem, Boolean>>() }

    fun test(item: MagnetItem) {
        sfx.tap()
        items.remove(item)
        results.add(item to item.magnetic)
        val name = if (isRo) item.nameRo else item.nameEn
        if (item.magnetic) {
            speaker.say(if (isRo) "$name se lipește de magnet!" else "The $name sticks to the magnet!")
        } else {
            speaker.say(if (isRo) "$name nu se lipește." else "The $name doesn't stick.")
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expMagnets, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        ExperimentWarning(t.expWarningAdult, Color(0xFFC62828))
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val objSize = minOf(maxWidth / 5, maxHeight / 8, 80.dp)
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (items.isEmpty())
                        (if (isRo) "Bravo! Ai încercat toate!" else "Great! You tried them all!")
                    else (if (isRo) "Atinge un obiect să vezi dacă se lipește!" else "Tap an object to test the magnet!"),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                // Big magnet
                Box(
                    modifier = Modifier
                        .size(objSize * 1.5f)
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFE53935)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🧲", fontSize = (objSize.value * 0.8f).sp)
                }
                Spacer(Modifier.height(16.dp))
                // Objects to test
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.take(4).forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .size(objSize)
                                .shadow(4.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(FeltColors.Cream)
                                .bouncyClick { test(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(item.emoji, fontSize = (objSize.value * 0.5f).sp)
                        }
                    }
                }
                if (items.size > 4) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items.drop(4).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(objSize)
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FeltColors.Cream)
                                    .bouncyClick { test(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(item.emoji, fontSize = (objSize.value * 0.5f).sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Results: sticks / doesn't stick
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (isRo) "Se lipește ✓" else "Sticks ✓",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            results.filter { it.second }.forEach { (item, _) ->
                                Text(item.emoji, fontSize = 28.sp)
                            }
                        }
                    }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            if (isRo) "Nu se lipește ✗" else "Doesn't stick ✗",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            results.filter { !it.second }.forEach { (item, _) ->
                                Text(item.emoji, fontSize = 28.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
