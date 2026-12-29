package com.cojocari.alphabet.ui.experiments

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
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
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.stitchedBorder

/** Paint-tube colours children can pick from: the six primaries and secondaries. */
private data class PaintColor(val color: Color, val nameEn: String, val nameRo: String)

private val Paints = listOf(
    PaintColor(Color(0xFFE53935), "red", "roșu"),
    PaintColor(Color(0xFFFFB300), "yellow", "galben"),
    PaintColor(Color(0xFF1E88E5), "blue", "albastru"),
    PaintColor(Color(0xFFFFFFFF), "white", "alb"),
)

/** What you get when you mix two colours. Order-independent. */
private val Mixes = mapOf(
    setOf("red", "yellow") to PaintColor(Color(0xFFFF6D00), "orange", "portocaliu"),
    setOf("red", "blue") to PaintColor(Color(0xFF8E24AA), "purple", "mov"),
    setOf("yellow", "blue") to PaintColor(Color(0xFF43A047), "green", "verde"),
    setOf("red", "white") to PaintColor(Color(0xFFF48FB1), "pink", "roz"),
    setOf("blue", "white") to PaintColor(Color(0xFF64B5F6), "light blue", "albastru deschis"),
    setOf("yellow", "white") to PaintColor(Color(0xFFFFF9C4), "light yellow", "galben deschis"),
)

/**
 * Mix Colors: tap two paint blobs and see what colour they make together.
 * A big result circle in the centre animates to the mixed colour.
 */
@Composable
fun MixColorsScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val lang = LocalLanguage.current
    val t = lang.strings
    val isRo = lang.code == "ro"

    var first by remember { mutableStateOf<PaintColor?>(null) }
    var result by remember { mutableStateOf<PaintColor?>(null) }
    val resultColor by animateColorAsState(
        targetValue = result?.color ?: Color(0xFFE0E0E0),
        animationSpec = tween(600),
        label = "mix",
    )

    fun pick(paint: PaintColor) {
        sfx.tap()
        if (first == null) {
            first = paint
            speaker.say(if (isRo) paint.nameRo else paint.nameEn)
        } else {
            val key = setOf(first!!.nameEn, paint.nameEn)
            val mixed = Mixes[key]
            if (mixed != null) {
                result = mixed
                val name = if (isRo) mixed.nameRo else mixed.nameEn
                speaker.say(
                    if (isRo) "Se face $name!" else "It makes $name!"
                )
            } else if (first!!.nameEn == paint.nameEn) {
                // Same colour tapped twice — just stays
                result = PaintColor(paint.color, paint.nameEn, paint.nameRo)
                speaker.say(if (isRo) paint.nameRo else paint.nameEn)
            } else {
                result = PaintColor(Color(0xFF795548), "brown", "maro")
                speaker.say(if (isRo) "Se face maro!" else "It makes brown!")
            }
            first = null
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Text(
                t.expMixColors,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = FeltColors.Ink,
            )
        }
        ExperimentWarning(t.expWarningMessy, Color(0xFFE65100))
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val blobSize = minOf(maxWidth / 5, maxHeight / 8, 90.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Text(
                    if (first != null)
                        (if (isRo) "Alege încă o culoare!" else "Pick another color!")
                    else t.expTryIt,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = FeltColors.Ink,
                    textAlign = TextAlign.Center,
                )
                // Result circle
                Box(
                    modifier = Modifier
                        .size(blobSize * 2.4f)
                        .shadow(12.dp, CircleShape)
                        .clip(CircleShape)
                        .background(resultColor),
                    contentAlignment = Alignment.Center,
                ) {
                    if (result != null) {
                        Text(
                            if (isRo) result!!.nameRo else result!!.nameEn,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (result!!.color.luminance() > 0.5f) FeltColors.Ink else Color.White,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Text("?", fontSize = 48.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                // Paint blobs to pick
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Paints.forEach { paint ->
                        val selected = first?.nameEn == paint.nameEn
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .size(blobSize)
                                .shadow(if (selected) 8.dp else 4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(paint.color)
                                .then(
                                    if (paint.color == Color.White)
                                        Modifier.stitchedBorder(color = Color.LightGray, corner = 999.dp, inset = 3.dp)
                                    else Modifier
                                )
                                .bouncyClick { pick(paint) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Text("✓", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Quick luminance check for text contrast. */
private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
