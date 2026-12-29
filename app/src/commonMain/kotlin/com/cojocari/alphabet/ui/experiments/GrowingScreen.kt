package com.cojocari.alphabet.ui.experiments

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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

/** Growth stages, each with an emoji, a size multiplier, and what the voice says. */
private data class Stage(val emoji: String, val scale: Float, val msgEn: String, val msgRo: String)

private val Stages = listOf(
    Stage("🌰", 0.5f, "A little seed in the soil!", "O sămânță mică în pământ!"),
    Stage("💧", 0.6f, "Let's water it!", "Să o udăm!"),
    Stage("🌱", 0.7f, "Look! A tiny sprout!", "Uite! A ieșit un vlăstar!"),
    Stage("🌿", 0.85f, "It's growing leaves!", "Îi cresc frunze!"),
    Stage("🪴", 0.95f, "A bigger plant now!", "O plantă mai mare acum!"),
    Stage("🌻", 1.0f, "A beautiful flower! Well done!", "O floare frumoasă! Bravo!"),
)

/**
 * Growing: tap the watering can to water a seed. Each tap advances one growth stage
 * from seed → sprout → leaves → plant → flower, with the emoji scaling up smoothly.
 */
@Composable
fun GrowingScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    var stage by remember { mutableIntStateOf(0) }
    val current = Stages[stage]
    val plantScale by animateFloatAsState(
        targetValue = current.scale,
        animationSpec = tween(500),
        label = "grow",
    )

    fun water() {
        sfx.tap()
        if (stage < Stages.lastIndex) {
            stage++
        } else {
            stage = 0 // restart
        }
        val s = Stages[stage]
        speaker.say(if (isRo) s.msgRo else s.msgEn)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(t.expGrowing, fontSize = 28.sp, fontWeight = FontWeight.Black, color = FeltColors.Ink)
        }
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val plantSize = minOf(maxWidth * 0.5f, maxHeight * 0.35f, 200.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    if (stage == Stages.lastIndex)
                        (if (isRo) "Bravo! Atinge să plantezi din nou!" else "Great! Tap to plant again!")
                    else (if (isRo) "Atinge stropitoarea să uzi planta!" else "Tap the watering can!"),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                // Plant area
                Box(
                    modifier = Modifier
                        .size(plantSize)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        current.emoji,
                        fontSize = (plantSize.value * 0.45f).sp,
                        modifier = Modifier.scale(plantScale),
                    )
                }
                // Soil
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(24.dp)
                        .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                        .background(Color(0xFF795548)),
                )
                Spacer(Modifier.height(16.dp))
                // Progress dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Stages.forEachIndexed { i, s ->
                        Box(
                            modifier = Modifier
                                .size(if (i <= stage) 16.dp else 10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (i <= stage) Color(0xFF4CAF50) else Color(0xFFE0E0E0)),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                // Watering can button
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF42A5F5))
                        .bouncyClick { water() },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚿", fontSize = 40.sp)
                        Text(
                            if (isRo) "Udă!" else "Water!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
