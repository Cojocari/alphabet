package com.cojocari.alphabet.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.patch_square
import org.jetbrains.compose.resources.imageResource

/*
 * Shapes cut from real felt: the inside of the patch photo (never its edge, which carries a pale
 * shadow) recoloured and clipped to any outline. No baked shadow or halo, so they sit cleanly on
 * linen and on each other at any size. Used by the home screen (design A1, 2026-12-15).
 */

/** This size as text, whatever the device's font setting: the home screen's texts are sized to their place. */
@Composable
fun Dp.asFixedSp(): TextUnit = with(LocalDensity.current) { this@asFixedSp.toSp() }

private fun Color.darker(by: Float) = Color(red * by, green * by, blue * by, alpha)

/** Keeps the photo's fibres (light and dark) and replaces its coral with [color]. */
private fun feltFilter(color: Color, contrast: Float): ColorFilter {
    val middle = 0.6f // the coral patch's average brightness
    fun row(c: Float) = floatArrayOf(
        c * contrast * 0.299f, c * contrast * 0.587f, c * contrast * 0.114f, 0f, c * (1f - middle * contrast) * 255f,
    )
    return ColorFilter.colorMatrix(
        ColorMatrix(row(color.red) + row(color.green) + row(color.blue) + floatArrayOf(0f, 0f, 0f, 1f, 0f))
    )
}

/** Draws [path] as a piece of felt in [color], with a darker cut edge of [depth] px under it. */
private fun DrawScope.drawFelt(path: Path, color: Color, texture: ImageBitmap, depth: Float, contrast: Float = 1.25f) {
    if (depth > 0f) translate(0f, depth) { drawPath(path, color.darker(0.72f)) }
    drawPath(path, color)
    if (texture.width < 16) return // still loading (iOS): plain colour for a moment
    val b = path.getBounds()
    // A square from the middle of the photo, covering the shape without stretching the fibres.
    val side = maxOf(b.width, b.height)
    val src = (minOf(texture.width, texture.height) * 0.70f).toInt()
    clipPath(path) {
        drawImage(
            image = texture,
            srcOffset = IntOffset((texture.width - src) / 2, (texture.height - src) / 2),
            srcSize = IntSize(src, src),
            dstOffset = IntOffset((b.center.x - side / 2f).toInt(), (b.center.y - side / 2f).toInt()),
            dstSize = IntSize(side.toInt() + 1, side.toInt() + 1),
            colorFilter = feltFilter(color, contrast),
        )
    }
}

private fun DrawScope.drawStitches(path: Path, color: Color, width: Float) = drawPath(
    path,
    color,
    style = Stroke(
        width = width,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(width * 3.6f, width * 3f), 0f),
    ),
)

private fun roundRect(rect: Rect, corner: Float) =
    Path().apply { addRoundRect(RoundRect(rect, CornerRadius(corner, corner))) }

/** A felt pillow of [width] × [height] with stitches along its edge; [content] sits in the middle. */
@Composable
fun FeltPillow(
    color: Color,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    roundness: Float = 0.30f,
    stitch: Color = FeltColors.StitchCream,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val texture = imageResource(Res.drawable.patch_square)
    Box(modifier.size(width, height), contentAlignment = Alignment.Center) {
        // Its own layer: drawn once, then only moved or scaled by the animations around it.
        Canvas(Modifier.matchParentSize().graphicsLayer {}) {
            val short = size.minDimension
            val depth = short * 0.03f
            val body = Rect(Offset.Zero, Size(size.width, size.height - depth))
            drawFelt(roundRect(body, short * roundness), color, texture, depth)
            val inset = short * 0.065f
            drawStitches(
                roundRect(body.deflate(inset), short * roundness - inset),
                stitch.copy(alpha = 0.95f),
                (short * 0.014f).coerceAtLeast(1.5.dp.toPx()),
            )
        }
        content()
    }
}

/** The white felt ▶ of the Play button. */
@Composable
fun FeltPlayTriangle(size: Dp, modifier: Modifier = Modifier) {
    val texture = imageResource(Res.drawable.patch_square)
    Canvas(modifier.size(size).graphicsLayer {}) {
        val s = this.size.minDimension
        fun triangle(inset: Float) = Path().apply {
            // Rounded corners: each corner is a curve between two points on its sides.
            val a = Offset(s * 0.16f + inset, s * 0.06f + inset * 1.7f)
            val b = Offset(s * 0.97f - inset * 2f, s * 0.5f)
            val c = Offset(s * 0.16f + inset, s * 0.94f - inset * 1.7f)
            val r = 0.17f
            fun between(p: Offset, q: Offset, f: Float) = Offset(p.x + (q.x - p.x) * f, p.y + (q.y - p.y) * f)
            fun corner(from: Offset, at: Offset, to: Offset, first: Boolean) {
                val start = between(at, from, r)
                val end = between(at, to, r)
                if (first) moveTo(start.x, start.y) else lineTo(start.x, start.y)
                quadraticTo(at.x, at.y, end.x, end.y)
            }
            corner(c, a, b, true)
            corner(a, b, c, false)
            corner(b, c, a, false)
            close()
        }
        drawFelt(triangle(0f), Color(0xFFFFFDF8), texture, s * 0.025f, contrast = 0.6f)
        drawStitches(triangle(s * 0.06f), Color(0xFFCDB89C), (s * 0.016f).coerceAtLeast(1.2.dp.toPx()))
    }
}

/** Three stacked felt blocks, one sign on each ("ABC" or "123"); [panels] are the colours behind the signs. */
@Composable
fun FeltBlocks(signs: String, panels: List<Color>, size: Dp, modifier: Modifier = Modifier) {
    val block = size * 0.48f
    Box(modifier.size(size)) {
        FeltBlock(signs[1], panels[1], block, Modifier.offset(0.dp, size * 0.50f))
        FeltBlock(signs[2], panels[2], block, Modifier.offset(size - block, size * 0.50f))
        FeltBlock(signs[0], panels[0], block, Modifier.offset((size - block) / 2, 0.dp))
    }
}

@Composable
private fun FeltBlock(sign: Char, panel: Color, size: Dp, modifier: Modifier) {
    val texture = imageResource(Res.drawable.patch_square)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize().graphicsLayer {}) {
            val s = this.size.minDimension
            val depth = s * 0.045f
            val body = Rect(0f, 0f, s, s - depth)
            drawFelt(roundRect(body, s * 0.17f), HomeSun, texture, depth)
            drawFelt(roundRect(body.deflate(s * 0.13f), s * 0.09f), panel, texture, 0f)
            drawStitches(roundRect(body.deflate(s * 0.065f), s * 0.12f), Color(0xFFB97A12), (s * 0.022f).coerceAtLeast(1f))
        }
        Text(
            sign.toString(),
            fontSize = (size * 0.54f).asFixedSp(),
            lineHeight = (size * 0.54f).asFixedSp(),
            fontWeight = FontWeight.Black,
            color = Color.White,
        )
    }
}

private val HomeSun = Color(0xFFFFC93C)
