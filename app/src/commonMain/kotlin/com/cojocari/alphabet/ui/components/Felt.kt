package com.cojocari.alphabet.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.bunny
import com.cojocari.alphabet.resources.fox
import com.cojocari.alphabet.resources.hedgehog
import com.cojocari.alphabet.resources.hupi
import com.cojocari.alphabet.resources.linen
import com.cojocari.alphabet.resources.scene_home
import com.cojocari.alphabet.resources.scene_home_wide
import com.cojocari.alphabet.resources.star
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Felt & stitching design system (Adrian's chosen direction, 2026-12-10).
 * Real felt image assets (composeResources, see docs/felt-design.md) for the
 * characters, linen/scene backgrounds, speech bubble and button patches,
 * plus dashed stitch borders and pillow-soft felt colours drawn in Compose.
 * Text always stays live over the images, never baked into them.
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
 * Real linen fabric photo behind [content], cropped to fill. Drawn once as a
 * static image on its own layer, so animations above never redraw it.
 */
@Composable
fun LinenBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.background(FeltColors.Linen)) {
        Image(
            painter = painterResource(Res.drawable.linen),
            contentDescription = null,
            modifier = Modifier.matchParentSize().graphicsLayer {},
            contentScale = ContentScale.Crop,
        )
        content()
    }
}

/**
 * The felt landscape scene (hills, trees, sun) as a full-bleed home
 * background. Portrait screens use the tall scene, wide screens (landscape
 * tablets, iPad) the wide one, so neither is badly cropped or stretched.
 */
@Composable
fun FeltSceneBackground(modifier: Modifier = Modifier, wide: Boolean = false) {
    Image(
        painter = painterResource(if (wide) Res.drawable.scene_home_wide else Res.drawable.scene_home),
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alignment = Alignment.TopCenter,
    )
}

/** A felt icon (book, pencil, paw…) replacing an emoji on tiles and headers. */
@Composable
fun FeltIcon(resource: DrawableResource, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

/** A felt image asset filling its box (cropped); [tint] washes colour over it. */
@Composable
fun FeltPatchImage(resource: DrawableResource, tint: Color? = null, modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(resource),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        if (tint != null) {
            Box(Modifier.matchParentSize().background(tint))
        }
    }
}

/**
 * A felt speech bubble drawn in Compose: cream rounded shape with a stitched
 * border and a small tail, sized by its content. Drawn, not the photo asset,
 * so it never stretches into a flat oval at wide aspect ratios. The tail
 * points down-right, toward Hupi standing beside the bubble.
 */
@Composable
fun FeltSpeechBubble(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.padding(end = 16.dp, bottom = 14.dp)) {
        Box(
            Modifier
                .shadow(6.dp, RoundedCornerShape(36.dp))
                .clip(RoundedCornerShape(36.dp))
                .background(FeltColors.Cream)
                .stitchedBorder(color = FeltColors.LinenDark, corner = 36.dp, inset = 6.dp),
            contentAlignment = Alignment.Center,
        ) { content() }
        // Tail: cream triangle with a dashed stitch edge, tip toward Hupi.
        Canvas(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 14.dp, y = 13.dp)
                .size(width = 44.dp, height = 30.dp),
        ) {
            val tail = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.55f, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(tail, FeltColors.Cream)
            drawPath(
                tail,
                FeltColors.LinenDark,
                style = Stroke(
                    width = 3.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                ),
            )
        }
    }
}

/** The golden felt star (star counter / reward). */
@Composable
fun FeltStar(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.star),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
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

/**
 * A felt pompom: a solid felt ball with a fluffy scalloped edge and a cream
 * stitched ring, drawn in Compose so it can be any felt colour. Used as
 * confetti in the celebration; no gradient, just flat felt.
 */
@Composable
fun FeltPompom(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val centre = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f
        // Fluffy edge: small felt bumps all the way round the ball.
        for (i in 0 until 10) {
            val angle = i * 6.2832f / 10f
            drawCircle(
                color = color,
                radius = radius * 0.34f,
                center = Offset(
                    centre.x + kotlin.math.cos(angle) * radius * 0.66f,
                    centre.y + kotlin.math.sin(angle) * radius * 0.66f,
                ),
            )
        }
        drawCircle(color = color, radius = radius * 0.82f, center = centre)
        // Cream stitching sewn round the pompom.
        drawCircle(
            color = FeltColors.StitchCream.copy(alpha = 0.9f),
            radius = radius * 0.58f,
            center = centre,
            style = Stroke(
                width = 3.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
            ),
        )
        drawCircle(
            color = FeltColors.StitchCream.copy(alpha = 0.55f),
            radius = radius * 0.16f,
            center = Offset(centre.x - radius * 0.28f, centre.y - radius * 0.3f),
        )
    }
}

/**
 * The hint glow around the right tile, in felt: a soft solid sunshine halo
 * with a dashed stitched ring over it, pulsing with [alpha] (the caller's
 * existing animation drives it, so the timing is unchanged). No gradient.
 */
fun Modifier.feltHintGlow(alpha: Float, corner: Dp = 36.dp): Modifier = drawWithContent {
    val glow = alpha.coerceIn(0f, 1f)
    val haloInset = 3.dp.toPx()
    drawRoundRect(
        color = Color(0xFFFFB703).copy(alpha = 0.28f * glow),
        topLeft = Offset(haloInset, haloInset),
        size = Size(size.width - haloInset * 2f, size.height - haloInset * 2f),
        cornerRadius = CornerRadius((corner.toPx() - haloInset).coerceAtLeast(4f)),
        style = Stroke(width = 10.dp.toPx()),
    )
    drawContent()
    val stitchInset = 3.dp.toPx()
    drawRoundRect(
        color = Color(0xFFFFB703).copy(alpha = glow),
        topLeft = Offset(stitchInset, stitchInset),
        size = Size(size.width - stitchInset * 2f, size.height - stitchInset * 2f),
        cornerRadius = CornerRadius((corner.toPx() - stitchInset).coerceAtLeast(4f)),
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f),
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

/** Gentle idle bob shared by the felt characters. */
@Composable
private fun rememberBob(label: String, amount: Float = 3f, millis: Int = 1100): Float {
    val anim = rememberInfiniteTransition(label = label)
    val bob by anim.animateFloat(
        initialValue = -amount,
        targetValue = amount,
        animationSpec = infiniteRepeatable(tween(millis), RepeatMode.Reverse),
        label = "bob",
    )
    return bob
}

/**
 * Hupi the felt owl (real felt asset, ear tufts, button eyes, red scarf),
 * gently bobbing. The grown-up stage/scarf version drawn in code still
 * lives in story/Hupi.kt and is used on the story map.
 */
@Composable
fun FeltHupi(modifier: Modifier = Modifier, outline: Shape = RectangleShape) {
    val bob = rememberBob("feltHupi")
    Image(
        painter = painterResource(Res.drawable.hupi),
        contentDescription = null,
        modifier = modifier.offset(y = bob.dp).clip(outline),
        contentScale = ContentScale.Fit,
    )
}

/** The felt fox friend, gently bobbing. */
@Composable
fun FeltFox(modifier: Modifier = Modifier) {
    val bob = rememberBob("feltFox", amount = 2f, millis = 1300)
    Image(
        painter = painterResource(Res.drawable.fox),
        contentDescription = null,
        modifier = modifier.offset(y = bob.dp),
        contentScale = ContentScale.Fit,
    )
}

/** The felt bunny friend, gently bobbing. */
@Composable
fun FeltBunny(modifier: Modifier = Modifier) {
    val bob = rememberBob("feltBunny", amount = 2.5f, millis = 1000)
    Image(
        painter = painterResource(Res.drawable.bunny),
        contentDescription = null,
        modifier = modifier.offset(y = bob.dp),
        contentScale = ContentScale.Fit,
    )
}

/** The felt hedgehog friend, gently bobbing. */
@Composable
fun FeltHedgehog(modifier: Modifier = Modifier) {
    val bob = rememberBob("feltHedgehog", amount = 2f, millis = 1500)
    Image(
        painter = painterResource(Res.drawable.hedgehog),
        contentDescription = null,
        modifier = modifier.offset(y = bob.dp),
        contentScale = ContentScale.Fit,
    )
}
