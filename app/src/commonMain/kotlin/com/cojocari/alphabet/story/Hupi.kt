package com.cojocari.alphabet.story

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.hupi
import com.cojocari.alphabet.ui.components.FeltColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.random.Random

/** Hupi's face. */
enum class Mood { Normal, Happy, Puzzled, Surprised, Sleepy }

/** Colours the child can pick for Hupi's scarf. */
val ScarfColors = listOf(
    Color(0xFFE63946), Color(0xFFF77F00), Color(0xFFFFB703), Color(0xFF43AA8B), Color(0xFF219EBC), Color(0xFF8338EC),
)

private val Ink = Color(0xFF2B2118)
private val Cream = Color(0xFFFFF6E5)
private val BellyFelt = Color(0xFFE8DCC8)
private val Beak = Color(0xFFF28C28)
private val CapDark = Color(0xFF2B2D42)
private val Gold = Color(0xFFF2B705)

/**
 * Hupi the felt owl (the same felt Hupi as home), growing through the story.
 * [stage] is the number of chapters finished: 0 is a fluffy chick (smaller,
 * no scarf, head tuft); then he gets a scarf (1, in the child's chosen
 * [scarf] colour), backpack (2), glasses (3), book (4), purse (5),
 * pencil (6) and the graduation cap (7). Accessories and mood faces are
 * felt-style overlays drawn over the felt base image. He breathes, blinks,
 * flaps when happy and hops when tapped; timings unchanged.
 */
@Composable
fun Hupi(
    stage: Int,
    mood: Mood,
    modifier: Modifier = Modifier,
    scarf: Color = ScarfColors[0],
    onTap: (() -> Unit)? = null,
) {
    val anim = rememberInfiniteTransition(label = "hupi")
    val breathe by anim.animateFloat(-1.2f, 1.2f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "breathe")
    val flap by anim.animateFloat(-14f, 10f, infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "flap")
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2200, 4500))
            blink = true
            delay(140)
            blink = false
        }
    }
    val hop = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val shownMood = if (blink && mood != Mood.Happy) Mood.Sleepy else mood

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = -hop.value + breathe * 1.5f
                if (mood == Mood.Happy) {
                    rotationZ = flap * 0.18f
                    scaleX = 1f + flap * 0.002f
                    scaleY = 1f - flap * 0.002f
                }
            }
            .then(
                if (onTap == null) Modifier
                else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    scope.launch {
                        hop.animateTo(40f, tween(140))
                        hop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                    onTap()
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Behind the body: backpack and pencil.
        Canvas(Modifier.fillMaxSize()) { drawBehind(stage) }
        Image(
            painter = painterResource(Res.drawable.hupi),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val s = if (stage == 0) 0.8f else 1f
                scaleX = s
                scaleY = s
                translationY = if (stage == 0) size.height * 0.06f else 0f
            },
            contentScale = ContentScale.Fit,
        )
        // In front: scarf or chick belly, book, purse, mood face, glasses, cap.
        Canvas(Modifier.fillMaxSize()) { drawFront(stage, shownMood, scarf) }
        // "?" or "💤" just above his right ear.
        val mark = when (mood) { Mood.Puzzled -> "?"; Mood.Sleepy -> "💤"; else -> null }
        if (mark != null) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val side = minOf(maxWidth, maxHeight)
                Text(
                    mark,
                    fontSize = (side.value * 0.16f).coerceIn(14f, 48f).sp,
                    color = Color(0xFF8338EC),
                    modifier = Modifier.align(Alignment.Center).offset(x = side * 0.28f, y = -side * 0.3f),
                )
            }
        }
    }
}

private fun path(block: Path.() -> Unit) = Path().apply(block)

/** Dashed stitch stroke, like thread around a felt shape. */
private fun stitch(width: Float) = Stroke(
    width = width,
    cap = StrokeCap.Round,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(width * 3.2f, width * 2.4f), 0f),
)

/**
 * Overlay coordinates are fractions of the square box. The felt base image
 * (855 x 900) is fitted centred, so the owl spans roughly x 0.06-0.94,
 * eyes at (0.415, 0.30) and (0.66, 0.30), beak (0.54, 0.37),
 * baked scarf y 0.45-0.78, feet y 0.95. Stage 0 shrinks the image to
 * 0.8 around the centre, so overlays shrink with it via [k].
 */
private class Geo(val w: Float, val h: Float, val stage: Int) {
    val k = if (stage == 0) 0.8f else 1f
    fun x(f: Float) = w * (0.5f + (f - 0.5f) * k)
    fun y(f: Float) = h * (0.5f + (f - 0.5f) * k) + if (stage == 0) h * 0.06f else 0f
    fun u(f: Float) = minOf(w, h) * f * k
    fun p(fx: Float, fy: Float) = Offset(x(fx), y(fy))
}

private fun DrawScope.drawBehind(stage: Int) {
    val g = Geo(size.width, size.height, stage)
    if (stage >= 2) {
        // Felt backpack peeking out on his left, stitched flap.
        val topLeft = g.p(0.10f, 0.55f)
        val sz = Size(g.u(0.20f), g.u(0.30f))
        drawRoundRect(Color(0xFFE4572E), topLeft, sz, CornerRadius(g.u(0.05f)))
        drawRoundRect(Color(0xFFC7431F), topLeft, Size(sz.width, sz.height * 0.34f), CornerRadius(g.u(0.05f)))
        drawRoundRect(Cream, topLeft, sz, CornerRadius(g.u(0.05f)), style = stitch(g.u(0.008f)))
        drawCircle(Gold, g.u(0.022f), g.p(0.20f, 0.68f))
    }
    if (stage == 6) {
        // Pencil tucked behind his head (put away once he wears the cap).
        rotate(38f, pivot = g.p(0.78f, 0.22f)) {
            drawRect(Gold, g.p(0.755f, 0.04f), Size(g.u(0.05f), g.u(0.26f)))
            drawRect(Color(0xFFFF8FA3), g.p(0.755f, 0.015f), Size(g.u(0.05f), g.u(0.035f)))
            drawPath(
                path {
                    moveTo(g.x(0.755f), g.y(0.30f)); lineTo(g.x(0.805f), g.y(0.30f)); lineTo(g.x(0.78f), g.y(0.37f)); close()
                },
                Color(0xFFF4D7A1),
            )
            drawPath(
                path {
                    moveTo(g.x(0.772f), g.y(0.345f)); lineTo(g.x(0.788f), g.y(0.345f)); lineTo(g.x(0.78f), g.y(0.37f)); close()
                },
                Ink,
            )
        }
    }
}

private fun DrawScope.drawFront(stage: Int, mood: Mood, scarf: Color) {
    val g = Geo(size.width, size.height, stage)
    if (stage == 0) {
        // Chick: felt belly patch sewn over the baked scarf, fluffy tuft.
        drawOval(BellyFelt, g.p(0.27f, 0.46f), Size(g.u(0.50f), g.u(0.44f)))
        drawOval(Color(0xFFC9B391), g.p(0.27f, 0.46f), Size(g.u(0.50f), g.u(0.44f)), style = stitch(g.u(0.009f)))
        drawPath(
            path {
                moveTo(g.x(0.48f), g.y(0.075f)); lineTo(g.x(0.50f), g.y(0.005f))
                moveTo(g.x(0.54f), g.y(0.07f)); lineTo(g.x(0.56f), g.y(0.0f))
                moveTo(g.x(0.60f), g.y(0.075f)); lineTo(g.x(0.63f), g.y(0.01f))
            },
            Color(0xFFC9B391),
            style = Stroke(g.u(0.016f), cap = StrokeCap.Round),
        )
    } else {
        // Scarf recoloured to the child's chosen colour, stitched edges,
        // crossed tails with fringe like the felt original.
        val band = path {
            moveTo(g.x(0.24f), g.y(0.455f))
            quadraticTo(g.x(0.52f), g.y(0.54f), g.x(0.82f), g.y(0.445f))
            lineTo(g.x(0.83f), g.y(0.545f))
            quadraticTo(g.x(0.52f), g.y(0.64f), g.x(0.23f), g.y(0.555f))
            close()
        }
        drawPath(band, scarf)
        drawPath(band, Cream, style = stitch(g.u(0.008f)))
        val tailL = path {
            moveTo(g.x(0.38f), g.y(0.56f)); lineTo(g.x(0.50f), g.y(0.60f))
            lineTo(g.x(0.43f), g.y(0.79f)); lineTo(g.x(0.31f), g.y(0.74f)); close()
        }
        val tailR = path {
            moveTo(g.x(0.56f), g.y(0.60f)); lineTo(g.x(0.68f), g.y(0.55f))
            lineTo(g.x(0.76f), g.y(0.73f)); lineTo(g.x(0.64f), g.y(0.79f)); close()
        }
        drawPath(tailL, scarf); drawPath(tailR, scarf)
        drawPath(tailL, Cream, style = stitch(g.u(0.008f)))
        drawPath(tailR, Cream, style = stitch(g.u(0.008f)))
        for (i in 0..3) {
            val fx = 0.33f + i * 0.03f
            drawLine(scarf, g.p(fx, 0.755f), g.p(fx - 0.012f, 0.815f), g.u(0.012f), StrokeCap.Round)
            val rx = 0.66f + i * 0.03f
            drawLine(scarf, g.p(rx, 0.775f), g.p(rx + 0.012f, 0.835f), g.u(0.012f), StrokeCap.Round)
        }
    }
    if (stage >= 4) {
        // Open felt book held in front of the belly.
        val cover = path {
            moveTo(g.x(0.38f), g.y(0.78f)); quadraticTo(g.x(0.46f), g.y(0.75f), g.x(0.52f), g.y(0.78f))
            quadraticTo(g.x(0.58f), g.y(0.75f), g.x(0.66f), g.y(0.78f))
            lineTo(g.x(0.66f), g.y(0.91f)); quadraticTo(g.x(0.58f), g.y(0.88f), g.x(0.52f), g.y(0.91f))
            quadraticTo(g.x(0.46f), g.y(0.88f), g.x(0.38f), g.y(0.91f)); close()
        }
        drawPath(cover, FeltColors.Sky)
        drawPath(cover, Cream, style = stitch(g.u(0.008f)))
        drawLine(Cream, g.p(0.52f, 0.785f), g.p(0.52f, 0.905f), g.u(0.01f), StrokeCap.Round)
        drawLine(Cream, g.p(0.42f, 0.815f), g.p(0.49f, 0.80f), g.u(0.008f), StrokeCap.Round)
        drawLine(Cream, g.p(0.55f, 0.80f), g.p(0.62f, 0.815f), g.u(0.008f), StrokeCap.Round)
    }
    if (stage >= 5) {
        // Felt purse at his right hip, gold clasp.
        drawLine(Color(0xFF9C6644), g.p(0.72f, 0.62f), g.p(0.80f, 0.74f), g.u(0.012f), StrokeCap.Round)
        drawCircle(Color(0xFFF28C28), g.u(0.055f), g.p(0.815f, 0.79f))
        drawCircle(Color(0xFFF28C28), g.u(0.055f), g.p(0.815f, 0.79f))
        drawArc(Cream, 0f, 360f, false, g.p(0.76f, 0.735f), Size(g.u(0.11f), g.u(0.11f)), style = stitch(g.u(0.008f)))
        drawCircle(Gold, g.u(0.018f), g.p(0.815f, 0.79f))
    }

    // Mood face over the button eyes.
    val eyeL = g.p(0.415f, 0.30f)
    val eyeR = g.p(0.66f, 0.30f)
    when (mood) {
        Mood.Happy -> listOf(eyeL, eyeR).forEach { c ->
            drawCircle(Cream, g.u(0.085f), c)
            drawPath(
                path {
                    moveTo(c.x - g.u(0.045f), c.y + g.u(0.02f))
                    quadraticTo(c.x, c.y - g.u(0.055f), c.x + g.u(0.045f), c.y + g.u(0.02f))
                },
                Ink, style = Stroke(g.u(0.016f), cap = StrokeCap.Round),
            )
        }
        Mood.Sleepy -> listOf(eyeL, eyeR).forEach { c ->
            drawCircle(Cream, g.u(0.085f), c)
            drawPath(
                path {
                    moveTo(c.x - g.u(0.045f), c.y)
                    quadraticTo(c.x, c.y + g.u(0.025f), c.x + g.u(0.045f), c.y)
                },
                Ink, style = Stroke(g.u(0.015f), cap = StrokeCap.Round),
            )
        }
        Mood.Surprised -> {
            listOf(eyeL, eyeR).forEach { c ->
                drawCircle(Color.White, g.u(0.062f), c)
                drawCircle(Ink, g.u(0.034f), c)
                drawCircle(Color.White, g.u(0.012f), Offset(c.x + g.u(0.014f), c.y - g.u(0.014f)))
            }
            drawOval(Beak, g.p(0.505f, 0.385f), Size(g.u(0.07f), g.u(0.055f)))
            drawOval(Ink, g.p(0.522f, 0.398f), Size(g.u(0.036f), g.u(0.03f)))
        }
        Mood.Puzzled -> {
            drawLine(Ink, g.p(0.36f, 0.205f), g.p(0.46f, 0.235f), g.u(0.014f), StrokeCap.Round)
            drawLine(Ink, g.p(0.61f, 0.235f), g.p(0.71f, 0.20f), g.u(0.014f), StrokeCap.Round)
        }
        Mood.Normal -> Unit
    }
    if (stage >= 3) {
        // Round felt glasses over the button eyes.
        drawCircle(CapDark, g.u(0.098f), eyeL, style = Stroke(g.u(0.014f)))
        drawCircle(CapDark, g.u(0.098f), eyeR, style = Stroke(g.u(0.014f)))
        drawLine(CapDark, Offset(eyeL.x + g.u(0.098f), eyeL.y - g.u(0.02f)), Offset(eyeR.x - g.u(0.098f), eyeR.y - g.u(0.02f)), g.u(0.014f), StrokeCap.Round)
    }
    if (stage >= 7) {
        // Graduation cap with gold tassel, stitched edge.
        drawPath(
            path {
                moveTo(g.x(0.38f), g.y(0.10f)); lineTo(g.x(0.38f), g.y(0.155f))
                quadraticTo(g.x(0.54f), g.y(0.19f), g.x(0.70f), g.y(0.155f))
                lineTo(g.x(0.70f), g.y(0.10f)); lineTo(g.x(0.54f), g.y(0.14f)); close()
            },
            Color(0xFF1F2033),
        )
        val board = path {
            moveTo(g.x(0.54f), g.y(0.015f)); lineTo(g.x(0.78f), g.y(0.085f))
            lineTo(g.x(0.54f), g.y(0.155f)); lineTo(g.x(0.30f), g.y(0.085f)); close()
        }
        drawPath(board, CapDark)
        drawPath(board, Cream, style = stitch(g.u(0.007f)))
        drawPath(
            path { moveTo(g.x(0.54f), g.y(0.085f)); lineTo(g.x(0.74f), g.y(0.11f)); lineTo(g.x(0.74f), g.y(0.20f)) },
            Gold, style = Stroke(g.u(0.012f), cap = StrokeCap.Round),
        )
        drawCircle(Gold, g.u(0.016f), g.p(0.54f, 0.085f))
        drawPath(
            path {
                moveTo(g.x(0.72f), g.y(0.195f)); lineTo(g.x(0.76f), g.y(0.195f))
                lineTo(g.x(0.765f), g.y(0.255f)); lineTo(g.x(0.715f), g.y(0.255f)); close()
            },
            Gold,
        )
    }
}

/** The felt egg Hupi hatches from, with stitched cracks after each tap (0-3). */
@Composable
fun Egg(cracks: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        fun p(fx: Float, fy: Float) = Offset(w * fx, h * fy)
        // Soft felt shadow, speckled cream shell, dashed stitch outline.
        drawOval(Color(0xFF4A3226).copy(alpha = 0.14f), p(0.24f, 0.86f), Size(w * 0.52f, h * 0.09f))
        drawOval(Color(0xFFFFF4E0), p(0.26f, 0.13f), Size(w * 0.48f, h * 0.70f))
        drawOval(Color(0xFFE8C9A0), p(0.26f, 0.13f), Size(w * 0.48f, h * 0.70f), style = stitch(minOf(w, h) * 0.012f))
        listOf(p(0.40f, 0.36f), p(0.60f, 0.30f), p(0.50f, 0.60f), p(0.38f, 0.68f), p(0.63f, 0.55f)).forEach {
            drawCircle(Color(0xFFE8C9A0), minOf(w, h) * 0.028f, it)
        }
        val crack = Color(0xFF8B5A3C)
        val cs = Stroke(minOf(w, h) * 0.016f, cap = StrokeCap.Round)
        if (cracks >= 1) drawPath(path { moveTo(w * 0.34f, h * 0.46f); lineTo(w * 0.42f, h * 0.42f); lineTo(w * 0.46f, h * 0.49f); lineTo(w * 0.53f, h * 0.43f) }, crack, style = cs)
        if (cracks >= 2) drawPath(path { moveTo(w * 0.53f, h * 0.43f); lineTo(w * 0.59f, h * 0.50f); lineTo(w * 0.64f, h * 0.44f); lineTo(w * 0.70f, h * 0.48f) }, crack, style = cs)
        if (cracks >= 3) drawPath(path { moveTo(w * 0.46f, h * 0.49f); lineTo(w * 0.45f, h * 0.58f); moveTo(w * 0.59f, h * 0.50f); lineTo(w * 0.61f, h * 0.59f) }, crack, style = cs)
    }
}
