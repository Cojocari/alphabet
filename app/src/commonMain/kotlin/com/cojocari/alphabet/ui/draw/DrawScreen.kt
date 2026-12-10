package com.cojocari.alphabet.ui.draw

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.waitUntilSaid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.cojocari.alphabet.ui.components.DemoEnd
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.FeltRoundButton
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.RoundButton
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.isCompactWidth
import com.cojocari.alphabet.ui.components.stitchedBorder

/** Crayon colours for tracing. */
val Crayons = listOf(
    FeltColors.Coral, FeltColors.Orange, FeltColors.Sunshine,
    FeltColors.Mint, FeltColors.Sky, FeltColors.Grape,
)

/** Something to trace: a letter or number, and what to say when starting and finishing. */
class TraceItem(
    val text: String,
    val color: Color,
    val emoji: String,
    val start: String,
    val done: String,
)

/**
 * Tracing game: the child follows the numbered strokes of a big letter or number with a
 * finger ([TracePad]). Stars light up stroke by stroke; when every stroke is traced we
 * celebrate. How strict it is depends on the level.
 */
/** Letters or numbers a tracing demo offers (each traced twice: outline, then dots). */
private const val DemoTraceItems = 2

@Composable
fun DrawScreen(onHome: () -> Unit, items: List<TraceItem>) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val stars = LocalProgress.current
    val access = LocalGameAccess.current
    var demoOver by remember { mutableStateOf(false) }
    var demoDone by remember { mutableIntStateOf(0) }
    // A demo is two traced letters.
    LaunchedEffect(demoDone) {
        if (access.demo && demoDone >= DemoTraceItems) {
            speaker.waitUntilSaid(stars, minMs = 1500)
            demoOver = true
        }
    }

    // A demo offers only the first letters or numbers; the arrows stay within them, and going
    // past the last one ends the demo.
    val playable = if (access.demo) items.take(DemoTraceItems) else items
    var index by rememberSaveable { mutableIntStateOf(0) }
    val letter = playable[index.coerceAtMost(playable.lastIndex)]
    var crayon by remember { mutableStateOf(Crayons.first()) }
    val trace = remember(letter.text) { TraceState() }
    var celebrate by remember { mutableIntStateOf(0) }
    // Each letter is traced twice: first over its outline, then on dots only (round 2).
    var round by remember(letter.text) { mutableIntStateOf(1) }
    val finished = round == 2 && trace.done
    val scope = rememberCoroutineScope()
    val compact = isCompactWidth()
    val t = LocalLanguage.current.strings

    LaunchedEffect(letter.text) { speaker.say(letter.start) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            TopBar(onBack = onHome) {
                FeltPicture(
                    letter.emoji,
                    size = if (compact) 52.dp else 64.dp,
                    modifier = Modifier.bouncyClick { speaker.say(letter.start) },
                )
                // Each round fills half the stars.
                StarMeter((round - 1 + trace.progress) / 2f)
            }

            TracePad(
                text = letter.text,
                color = letter.color,
                level = access.level,
                crayon = crayon,
                state = trace,
                dotted = round == 2,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                if (round == 1) {
                    sfx.success()
                    speaker.say(t.traceAgainDots)
                    scope.launch {
                        delay(1800)
                        round = 2
                        trace.clear()
                    }
                } else {
                    celebrate++
                    demoDone++
                    sfx.fanfare()
                    stars.addStar()
                    speaker.say(letter.done)
                }
            }

            CrayonBox(crayon) { crayon = it }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundButton("⬅️", FeltColors.Sky, onClick = {
                    index = (index - 1 + playable.size) % playable.size
                }, size = 68.dp)
                EraserButton { trace.clear() }
                NextButton(pulse = finished) {
                    if (access.demo && index == playable.lastIndex) demoOver = true
                    else index = (index + 1) % playable.size
                }
            }
        }
        Celebration(trigger = celebrate)
        if (demoOver) DemoEnd(onBack = onHome)
    }
}

/** The row of felt crayons to pick from; the chosen one stands taller. */
@Composable
fun CrayonBox(selectedCrayon: Color, onPick: (Color) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        Crayons.forEach { c ->
            val selected = c == selectedCrayon
            // A wide invisible tap target around each crayon for small fingers.
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 68.dp)
                    .bouncyClick { onPick(c) },
                contentAlignment = Alignment.BottomCenter,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Crayon tip.
                    Canvas(Modifier.size(width = 26.dp, height = 14.dp)) {
                        val tip = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width / 2f, 0f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(tip, c)
                    }
                    Box(
                        Modifier
                            .width(34.dp)
                            .height(if (selected) 50.dp else 40.dp)
                            .shadow(4.dp, RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                            .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                            .background(c)
                            .stitchedBorder(
                                color = if (selected) FeltColors.StitchCream else c,
                                corner = 10.dp,
                                inset = 4.dp,
                            ),
                    ) {
                        // Paper band near the bottom of the crayon.
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 7.dp)
                                .width(34.dp)
                                .height(7.dp)
                                .background(FeltColors.Cream.copy(alpha = 0.75f)),
                        )
                    }
                }
            }
        }
    }
}

/** Clear-the-page button: a felt eraser drawn in Compose (no felt icon for it). */
@Composable
private fun EraserButton(onClick: () -> Unit) {
    FeltRoundButton(color = FeltColors.Rose, onClick = onClick, size = 68.dp) {
        Canvas(Modifier.size(40.dp)) {
            val w = size.width * 0.92f
            val h = size.height * 0.52f
            val left = (size.width - w) / 2f
            val top = (size.height - h) / 2f
            // Eraser body in cream felt with a coloured sleeve on top.
            drawRoundRect(
                color = FeltColors.Cream,
                topLeft = Offset(left, top),
                size = Size(w, h),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            drawRoundRect(
                color = FeltColors.Sky,
                topLeft = Offset(left, top),
                size = Size(w, h * 0.45f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
        }
    }
}

/** Five stars that light up as the strokes get traced. */
@Composable
fun StarMeter(progress: Float) {
    val size = if (isCompactWidth()) 28.dp else 36.dp
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { i ->
            val lit = progress >= (i + 1) / 5f - 0.001f
            // Felt stars, dim until their stroke is traced.
            FeltStar(Modifier.size(size).alpha(if (lit) 1f else 0.25f))
        }
    }
}

@Composable
private fun NextButton(pulse: Boolean, onClick: () -> Unit) {
    val anim = rememberInfiniteTransition(label = "pulse")
    val s by anim.animateFloat(1f, 1.18f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "s")
    RoundButton(
        emoji = "➡️",
        color = if (pulse) FeltColors.Mint else FeltColors.Sky,
        onClick = onClick,
        size = 68.dp,
        modifier = if (pulse) Modifier.scale(s) else Modifier,
    )
}
