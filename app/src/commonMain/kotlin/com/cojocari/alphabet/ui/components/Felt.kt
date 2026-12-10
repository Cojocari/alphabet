package com.cojocari.alphabet.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Felt & stitching design system (Adrian's chosen direction, 2026-12-10).
 * Everything is drawn in Compose: linen background, dashed stitch borders,
 * pillow-soft solid felt colours and a hand-sewn looking Hupi with button
 * eyes and a knitted red scarf. No image assets, so it stays light/offline.
 *
 * Age 2-6 rules: strong contrast (saturated felt on light linen, dark
 * stitched outlines), huge touch targets, clear font for learning content.
 */
object FeltColors {
    val Linen = Color(0xFFF6EBD9)
    val LinenDark = Color(0xFFEAD9BE)
    val Cream = Color(0xFFFFFBF2)
    val Ink = Color(0xFF4A3226)
    val Coral = Color(0xFFE4572E)
    val Orange = Color(0xFFF28C28)
    val Sunshine = Color(0xFFF2B705)
    val Mint = Color(0xFF3FA46A)
    val Sky = Color(0xFF2E86AB)
    val Grape = Color(0xFF7B4B94)
    val Rose = Color(0xFFD64570)
    val StitchCream = Color(0xFFFFF6E5)
    val ScarfRed = Color(0xFFC1272D)
}

/**
 * Linen background with a subtle woven dot texture, drawn behind [content].
 * The dots (thousands on a tablet) are computed once per size and drawn in one call, on their own
 * layer: the app shows this behind every screen, so animations above must not redraw it every frame.
 */
@Composable
fun LinenBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.background(FeltColors.Linen)) {
        Spacer(
            Modifier
                .matchParentSize()
                .graphicsLayer {}
                .drawWithCache {
                    val step = 26f
                    val (w, h) = size
                    val dots = buildList {
                        var y = step / 2f
                        var row = 0
                        while (y < h) {
                            var x = if (row % 2 == 0) step / 2f else step
                            while (x < w) {
                                add(Offset(x, y))
                                x += step
                            }
                            y += step
                            row++
                        }
                    }
                    val dot = FeltColors.LinenDark.copy(alpha = 0.55f)
                    onDrawBehind {
                        drawPoints(dots, PointMode.Points, dot, strokeWidth = 4.4f, cap = StrokeCap.Round)
                    }
                },
        )
        content()
    }
}

/**
 * A dashed "stitched" border drawn just inside the element, like thread
 * sewn around a felt shape. [corner] should match the shape's corner radius.
 */
fun Modifier.stitchedBorder(
    color: Color = FeltColors.StitchCream,
    corner: Dp = 28.dp,
    inset: Dp = 7.dp,
): Modifier = drawWithContent {
    drawContent()
    val insetPx = inset.toPx()
    val radius = (corner.toPx() - insetPx).coerceAtLeast(4f)
    drawRoundRect(
        color = color.copy(alpha = 0.9f),
        topLeft = Offset(insetPx, insetPx),
        size = Size(size.width - insetPx * 2f, size.height - insetPx * 2f),
        cornerRadius = CornerRadius(radius, radius),
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f),
        ),
    )
}

/** A stitched ring just inside a circle (for round felt buttons). */
fun Modifier.stitchedRing(color: Color = FeltColors.StitchCream): Modifier = drawWithContent {
    drawContent()
    drawCircle(
        color = color.copy(alpha = 0.9f),
        radius = size.minDimension / 2f - 8f,
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
        ),
    )
}

/** A solid felt pillow card with soft shadow and a stitched border. */
@Composable
fun FeltCard(
    color: Color,
    modifier: Modifier = Modifier,
    corner: Dp = 32.dp,
    stitchColor: Color = FeltColors.StitchCream,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    var m = modifier
        .shadow(8.dp, shape)
        .clip(shape)
        .background(color)
    if (onClick != null) m = m.bouncyClick(onClick)
    Box(m.stitchedBorder(stitchColor, corner)) { content() }
}

/** A round felt button with a stitched ring; squishes when tapped. */
@Composable
fun FeltRoundButton(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .bouncyClick(onClick)
            .stitchedRing(),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) { content() }
}

/**
 * Hupi as a hand-sewn felt owl: chubby beige body, cream face discs, big
 * black button eyes (with stitch dots), rosy cheeks and a knitted red scarf.
 * Gently bobs and blinks. Drawn with simple shapes only.
 */
@Composable
fun FeltHupi(modifier: Modifier = Modifier) {
    val anim = rememberInfiniteTransition(label = "feltHupi")
    val bob by anim.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "bob",
    )
    val blink by anim.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 3200
                1f at 0
                1f at 2600
                0.08f at 2750
                1f at 2900
                1f at 3200
            },
        ),
        label = "blink",
    )
    Canvas(modifier.offset(y = bob.dp)) {
        val w = size.width
        val h = size.height
        val body = Color(0xFFD9B98F)
        val bodyDark = Color(0xFFC4A173)
        val face = Color(0xFFF3E3C3)
        // Feet.
        drawOval(FeltColors.Orange, topLeft = Offset(w * 0.30f, h * 0.90f), size = Size(w * 0.16f, h * 0.08f))
        drawOval(FeltColors.Orange, topLeft = Offset(w * 0.54f, h * 0.90f), size = Size(w * 0.16f, h * 0.08f))
        // Wings.
        drawOval(bodyDark, topLeft = Offset(w * 0.02f, h * 0.42f), size = Size(w * 0.24f, h * 0.42f))
        drawOval(bodyDark, topLeft = Offset(w * 0.74f, h * 0.42f), size = Size(w * 0.24f, h * 0.42f))
        // Body.
        drawOval(body, topLeft = Offset(w * 0.14f, h * 0.10f), size = Size(w * 0.72f, h * 0.84f))
        // Belly.
        drawOval(face, topLeft = Offset(w * 0.32f, h * 0.56f), size = Size(w * 0.36f, h * 0.34f))
        // Ear tufts.
        drawCircle(body, radius = w * 0.09f, center = Offset(w * 0.26f, h * 0.13f))
        drawCircle(body, radius = w * 0.09f, center = Offset(w * 0.74f, h * 0.13f))
        // Face discs.
        drawCircle(face, radius = w * 0.20f, center = Offset(w * 0.37f, h * 0.36f))
        drawCircle(face, radius = w * 0.20f, center = Offset(w * 0.63f, h * 0.36f))
        // Rosy cheeks.
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.85f), radius = w * 0.07f, center = Offset(w * 0.24f, h * 0.50f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.85f), radius = w * 0.07f, center = Offset(w * 0.76f, h * 0.50f))
        // Button eyes (blink squashes them vertically).
        listOf(0.37f, 0.63f).forEach { cx ->
            val eyeH = h * 0.17f * blink
            drawOval(
                Color(0xFF26201C),
                topLeft = Offset(w * cx - w * 0.085f, h * 0.36f - eyeH / 2f),
                size = Size(w * 0.17f, eyeH),
            )
            if (blink > 0.4f) {
                // Shiny highlight + button stitch holes.
                drawCircle(Color.White, radius = w * 0.028f, center = Offset(w * cx + w * 0.03f, h * 0.325f))
                drawCircle(Color(0xFF8A6D4F), radius = w * 0.014f, center = Offset(w * cx - w * 0.025f, h * 0.345f))
                drawCircle(Color(0xFF8A6D4F), radius = w * 0.014f, center = Offset(w * cx + w * 0.025f, h * 0.375f))
            }
        }
        // Beak.
        val beak = Path().apply {
            moveTo(w * 0.44f, h * 0.45f)
            lineTo(w * 0.56f, h * 0.45f)
            lineTo(w * 0.50f, h * 0.54f)
            close()
        }
        drawPath(beak, FeltColors.Orange)
        // Knitted scarf: band, hanging end and fringe.
        drawRoundRect(
            FeltColors.ScarfRed,
            topLeft = Offset(w * 0.20f, h * 0.56f),
            size = Size(w * 0.60f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f),
        )
        drawRoundRect(
            FeltColors.ScarfRed,
            topLeft = Offset(w * 0.56f, h * 0.62f),
            size = Size(w * 0.16f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        // Knit chevrons on the band.
        var x = w * 0.26f
        while (x < w * 0.74f) {
            drawLine(
                Color(0xFF8E1B20),
                start = Offset(x, h * 0.585f),
                end = Offset(x + w * 0.035f, h * 0.635f),
                strokeWidth = 3f,
            )
            drawLine(
                Color(0xFF8E1B20),
                start = Offset(x + w * 0.035f, h * 0.635f),
                end = Offset(x + w * 0.07f, h * 0.585f),
                strokeWidth = 3f,
            )
            x += w * 0.09f
        }
        // Fringe.
        var fx = w * 0.575f
        while (fx < w * 0.71f) {
            drawLine(
                FeltColors.ScarfRed,
                start = Offset(fx, h * 0.87f),
                end = Offset(fx, h * 0.93f),
                strokeWidth = 4f,
            )
            fx += w * 0.035f
        }
    }
}

/** A small felt fox friend. */
@Composable
fun FeltFox(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val orange = Color(0xFFE07B39)
        // Tail.
        drawOval(orange, topLeft = Offset(w * 0.62f, h * 0.55f), size = Size(w * 0.36f, h * 0.40f))
        drawOval(Color.White, topLeft = Offset(w * 0.80f, h * 0.78f), size = Size(w * 0.18f, h * 0.18f))
        // Ears.
        val earL = Path().apply { moveTo(w * 0.18f, h * 0.30f); lineTo(w * 0.26f, h * 0.04f); lineTo(w * 0.42f, h * 0.22f); close() }
        val earR = Path().apply { moveTo(w * 0.58f, h * 0.22f); lineTo(w * 0.74f, h * 0.04f); lineTo(w * 0.82f, h * 0.30f); close() }
        drawPath(earL, orange)
        drawPath(earR, orange)
        // Head and muzzle.
        drawOval(orange, topLeft = Offset(w * 0.14f, h * 0.18f), size = Size(w * 0.72f, h * 0.66f))
        drawOval(Color(0xFFFFF3E2), topLeft = Offset(w * 0.30f, h * 0.52f), size = Size(w * 0.40f, h * 0.30f))
        drawCircle(Color(0xFF26201C), radius = w * 0.045f, center = Offset(w * 0.36f, h * 0.44f))
        drawCircle(Color(0xFF26201C), radius = w * 0.045f, center = Offset(w * 0.64f, h * 0.44f))
        drawOval(Color(0xFF26201C), topLeft = Offset(w * 0.45f, h * 0.58f), size = Size(w * 0.10f, h * 0.07f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.8f), radius = w * 0.06f, center = Offset(w * 0.26f, h * 0.58f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.8f), radius = w * 0.06f, center = Offset(w * 0.74f, h * 0.58f))
    }
}

/** A small felt bunny friend. */
@Composable
fun FeltBunny(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val fur = Color(0xFFB9CBD8)
        // Ears.
        drawOval(fur, topLeft = Offset(w * 0.24f, h * 0.02f), size = Size(w * 0.18f, h * 0.42f))
        drawOval(fur, topLeft = Offset(w * 0.58f, h * 0.02f), size = Size(w * 0.18f, h * 0.42f))
        drawOval(Color(0xFFF6C6D3), topLeft = Offset(w * 0.29f, h * 0.08f), size = Size(w * 0.08f, h * 0.30f))
        drawOval(Color(0xFFF6C6D3), topLeft = Offset(w * 0.63f, h * 0.08f), size = Size(w * 0.08f, h * 0.30f))
        // Head.
        drawOval(fur, topLeft = Offset(w * 0.16f, h * 0.34f), size = Size(w * 0.68f, h * 0.58f))
        drawCircle(Color(0xFF26201C), radius = w * 0.045f, center = Offset(w * 0.38f, h * 0.60f))
        drawCircle(Color(0xFF26201C), radius = w * 0.045f, center = Offset(w * 0.62f, h * 0.60f))
        drawOval(Color(0xFFD64570), topLeft = Offset(w * 0.46f, h * 0.68f), size = Size(w * 0.08f, h * 0.05f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.8f), radius = w * 0.06f, center = Offset(w * 0.28f, h * 0.72f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.8f), radius = w * 0.06f, center = Offset(w * 0.72f, h * 0.72f))
    }
}

/** A small felt hedgehog friend. */
@Composable
fun FeltHedgehog(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        // Spiky back: overlapping circles.
        val spike = Color(0xFF8A6D4F)
        listOf(0.30f to 0.30f, 0.48f to 0.22f, 0.66f to 0.28f, 0.78f to 0.44f, 0.24f to 0.48f).forEach { (cx, cy) ->
            drawCircle(spike, radius = w * 0.20f, center = Offset(w * cx, h * cy))
        }
        drawOval(spike, topLeft = Offset(w * 0.14f, h * 0.28f), size = Size(w * 0.72f, h * 0.58f))
        // Face.
        drawOval(Color(0xFFF3E3C3), topLeft = Offset(w * 0.08f, h * 0.44f), size = Size(w * 0.44f, h * 0.42f))
        drawCircle(Color(0xFF26201C), radius = w * 0.045f, center = Offset(w * 0.34f, h * 0.60f))
        drawCircle(Color(0xFF26201C), radius = w * 0.05f, center = Offset(w * 0.13f, h * 0.68f))
        drawCircle(Color(0xFFF2A0A0).copy(alpha = 0.8f), radius = w * 0.06f, center = Offset(w * 0.30f, h * 0.74f))
    }
}
