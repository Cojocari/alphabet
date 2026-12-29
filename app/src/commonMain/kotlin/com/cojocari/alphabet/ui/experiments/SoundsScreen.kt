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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.cojocari.alphabet.ui.components.FitText
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick

private data class SoundItem(
    val emoji: String,
    val nameEn: String,
    val nameRo: String,
    val soundEn: String,
    val soundRo: String,
)

private val SoundItems = listOf(
    SoundItem("🐱", "cat", "pisică", "Meow!", "Miau!"),
    SoundItem("🐶", "dog", "câine", "Woof woof!", "Ham ham!"),
    SoundItem("🐮", "cow", "vacă", "Moo!", "Muuuu!"),
    SoundItem("🐓", "rooster", "cocoș", "Cock-a-doodle-doo!", "Cucuriguu!"),
    SoundItem("🌧️", "rain", "ploaie", "Pitter patter!", "Pic pic pic!"),
    SoundItem("⛈️", "thunder", "tunet", "Boom rumble!", "Bubuitură!"),
    SoundItem("🐝", "bee", "albină", "Bzzzz!", "Bâzâââit!"),
    SoundItem("🐸", "frog", "broască", "Ribbit ribbit!", "Oac oac!"),
    SoundItem("🦁", "lion", "leu", "Roar!", "Rrraaau!"),
    SoundItem("🐑", "sheep", "oaie", "Baa baa!", "Beee beee!"),
    SoundItem("🚗", "car", "mașină", "Vroom vroom!", "Vrum vrum!"),
    SoundItem("🚂", "train", "tren", "Choo choo!", "Ciuf ciuf!"),
)

/**
 * Sounds: tap an object to hear the voice say the sound it makes. A speech bubble
 * shows the onomatopoeia.
 */
@Composable
fun SoundsScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    val items = remember { SoundItems.shuffled().take(8) }
    var lastSound by remember { mutableStateOf<String?>(null) }

    fun play(item: SoundItem) {
        sfx.tap()
        val sound = if (isRo) item.soundRo else item.soundEn
        val name = if (isRo) item.nameRo else item.nameEn
        lastSound = sound
        speaker.say(
            if (isRo) "$name face $sound" else "The $name goes $sound"
        )
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expSounds, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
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
                    if (isRo) "Atinge ca să auzi ce sunet face!" else "Tap to hear the sound!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                // Speech bubble
                if (lastSound != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFFFF3E0))
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                    ) {
                        FitText(
                            lastSound!!,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFE65100),
                        )
                    }
                } else {
                    Spacer(Modifier.height(56.dp))
                }
                Spacer(Modifier.height(8.dp))
                items.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .size(tileSize)
                                    .shadow(4.dp, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(FeltColors.Cream)
                                    .bouncyClick { play(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(item.emoji, fontSize = (tileSize.value * 0.4f).sp)
                                    Text(
                                        if (isRo) item.nameRo else item.nameEn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FeltColors.Ink,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
