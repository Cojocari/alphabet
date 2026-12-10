package com.cojocari.alphabet.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.icon_balloon
import com.cojocari.alphabet.resources.shape_heart
import com.cojocari.alphabet.resources.shape_star
import com.cojocari.alphabet.resources.star
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.resources.painterResource

/** The felt pieces that rain down: stars, hearts, pompoms and the odd balloon. */
private enum class ConfettiKind { Star, ToyStar, Heart, Pompom, Balloon }

private val PompomColors = listOf(
    FeltColors.Coral,
    FeltColors.Orange,
    FeltColors.Sunshine,
    FeltColors.Mint,
    FeltColors.Sky,
    FeltColors.Grape,
    FeltColors.Rose,
)

private data class Piece(
    val kind: ConfettiKind,
    val color: Color,
    val x: Float,
    val delay: Float,
    val spin: Float,
    val sway: Float,
    val size: Int,
)

/**
 * A shower of felt confetti falling over the screen: felt stars, hearts and
 * pompoms (and the odd felt balloon), never phone emoji. Shown whenever the
 * child finishes something; it runs once each time [trigger] changes and
 * then fades away. The fall, count and 2200 ms timing are unchanged; the
 * pieces only flutter gently sideways as they drop, like felt, instead of
 * spinning fast.
 */
@Composable
fun Celebration(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger == 0) return
    val progress = remember(trigger) { Animatable(0f) }
    val pieces = remember(trigger) {
        List(28) {
            Piece(
                kind = ConfettiKind.entries.random(),
                color = PompomColors.random(),
                x = Random.nextFloat(),
                delay = Random.nextFloat() * 0.35f,
                spin = Random.nextFloat() * 240f - 120f,
                sway = Random.nextFloat() * 6.28f,
                size = Random.nextInt(28, 52),
            )
        }
    }
    LaunchedEffect(trigger) {
        progress.animateTo(1f, tween(durationMillis = 2200, easing = LinearEasing))
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val p = progress.value
        if (p >= 1f) return@BoxWithConstraints
        pieces.forEach { piece ->
            val local = ((p - piece.delay) / (1f - piece.delay)).coerceIn(0f, 1f)
            if (local > 0f) {
                Box(
                    Modifier
                        .offset(
                            x = w * piece.x - 20.dp + (sin(local * 6.28f + piece.sway) * 10f).dp,
                            y = (h + 80.dp) * local - 60.dp,
                        )
                        .rotate(piece.spin * local)
                        .alpha(if (local > 0.8f) (1f - local) * 5f else 1f),
                ) {
                    val pieceModifier = Modifier.size(piece.size.dp)
                    when (piece.kind) {
                        ConfettiKind.Star -> Image(
                            painter = painterResource(Res.drawable.star),
                            contentDescription = null,
                            modifier = pieceModifier,
                            contentScale = ContentScale.Fit,
                        )
                        ConfettiKind.ToyStar -> Image(
                            painter = painterResource(Res.drawable.shape_star),
                            contentDescription = null,
                            modifier = pieceModifier,
                            contentScale = ContentScale.Fit,
                        )
                        ConfettiKind.Heart -> Image(
                            painter = painterResource(Res.drawable.shape_heart),
                            contentDescription = null,
                            modifier = pieceModifier,
                            contentScale = ContentScale.Fit,
                        )
                        ConfettiKind.Balloon -> Image(
                            painter = painterResource(Res.drawable.icon_balloon),
                            contentDescription = null,
                            modifier = pieceModifier,
                            contentScale = ContentScale.Fit,
                        )
                        ConfettiKind.Pompom -> FeltPompom(piece.color, pieceModifier)
                    }
                }
            }
        }
    }
}
