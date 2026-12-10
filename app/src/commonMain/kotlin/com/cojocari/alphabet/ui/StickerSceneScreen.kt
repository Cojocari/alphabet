package com.cojocari.alphabet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.data.PlacedSticker
import com.cojocari.alphabet.data.Stickers
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.LinenBackground
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.stitchedRing
import com.cojocari.alphabet.ui.components.bouncyClick
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** The three backgrounds: meadow, sea and space. */
private val SceneIcons = listOf("🌸", "🐳", "🚀") // meadow flower, sea whale, space rocket (felt pictures)

private const val StickerDp = 76

/**
 * Sticker play scene: tap a won sticker to drop it into the picture, drag it anywhere,
 * drag it onto the bin to remove it. Everything is remembered.
 */
@Composable
fun StickerSceneScreen(onBack: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val t = LocalLanguage.current.strings
    val density = LocalDensity.current

    var scene by rememberSaveable { mutableIntStateOf(0) }
    val items = remember { mutableStateListOf<PlacedSticker>().apply { addAll(progress.placed) } }
    val won = Stickers.take(progress.stickersWon)

    LaunchedEffect(Unit) { speaker.say(if (won.isEmpty()) t.stickerBook(0) else t.sceneStart) }

    fun save() = progress.updatePlaced(items.toList())

    LinenBackground(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SceneIcons.forEachIndexed { i, icon ->
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(if (i == scene) FeltColors.Cream else FeltColors.LinenDark.copy(alpha = 0.55f))
                            .border(if (i == scene) 4.dp else 0.dp, FeltColors.Sky, CircleShape)
                            .stitchedRing(if (i == scene) FeltColors.LinenDark else FeltColors.StitchCream)
                            .bouncyClick { scene = i; sfx.tap() },
                        contentAlignment = Alignment.Center,
                    ) { FeltPicture(icon, 42.dp, fallbackSize = 30.sp) }
                }
            }
        }

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(10.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .stitchedBorder(FeltColors.StitchCream, corner = 28.dp, inset = 6.dp)
        ) {
            val wPx = with(density) { maxWidth.toPx() }
            val hPx = with(density) { maxHeight.toPx() }
            val stickerPx = with(density) { StickerDp.dp.toPx() }
            Canvas(Modifier.fillMaxSize()) { drawScene(scene) }

            // Bin in the bottom-right corner.
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp)
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(FeltColors.Cream.copy(alpha = 0.92f))
                    .stitchedRing(FeltColors.LinenDark),
                contentAlignment = Alignment.Center,
            ) { Text("🗑️", fontSize = 34.sp) }

            items.forEachIndexed { index, item ->
                if (item.scene != scene) return@forEachIndexed
                key(item.hashCode(), index) {
                    var drag by remember { mutableStateOf(Offset.Zero) }
                    FeltPicture(
                        item.emoji,
                        StickerDp.dp,
                        fallbackSize = (StickerDp * 0.8f).sp,
                        modifier = Modifier
                            .offset {
                                androidx.compose.ui.unit.IntOffset(
                                    (item.x * wPx - stickerPx / 2 + drag.x).roundToInt(),
                                    (item.y * hPx - stickerPx / 2 + drag.y).roundToInt(),
                                )
                            }
                            .pointerInput(item) {
                                detectDragGestures(
                                    onDragStart = { sfx.tap() },
                                    onDragEnd = {
                                        val x = (item.x + drag.x / wPx).coerceIn(0f, 1f)
                                        val y = (item.y + drag.y / hPx).coerceIn(0f, 1f)
                                        drag = Offset.Zero
                                        val i = items.indexOf(item)
                                        if (i < 0) return@detectDragGestures
                                        // Dropped on the bin?
                                        if (x > 1f - 140f / (wPx / density.density) && y > 1f - 140f / (hPx / density.density)) {
                                            items.removeAt(i)
                                            sfx.pop()
                                        } else {
                                            items[i] = item.copy(x = x, y = y)
                                        }
                                        save()
                                    },
                                ) { change, amount ->
                                    change.consume()
                                    drag += amount
                                }
                            },
                    )
                }
            }
        }

        // Tray of won stickers.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (won.isEmpty()) Row(verticalAlignment = Alignment.CenterVertically) { FeltStar(Modifier.size(40.dp)); Text(" → ", fontSize = 30.sp, color = FeltColors.Ink); FeltPicture("🌈", 44.dp) }
            won.forEach { s ->
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(FeltColors.Cream)
                        .stitchedBorder(FeltColors.Orange, corner = 32.dp, inset = 4.dp)
                        .bouncyClick {
                            items += PlacedSticker(scene, s, Random.nextFloat() * 0.6f + 0.2f, Random.nextFloat() * 0.6f + 0.2f)
                            sfx.pop()
                            save()
                        },
                    contentAlignment = Alignment.Center,
                ) { FeltPicture(s, 48.dp, fallbackSize = 38.sp) }
            }
        }
    }
    }
}

/**
 * Solid felt scenery: layered felt patches in flat vivid colours with dashed
 * stitched edges and tiny fibre flecks. No gradients anywhere. Decorations
 * scale from the smaller side, so portrait phones, landscape phones and
 * tablets all keep the same proportions, and the busy detail sits near the
 * edges so placed stickers stay clear in the middle.
 */
private fun DrawScope.drawScene(scene: Int) {
    val w = size.width
    val h = size.height
    val u = size.minDimension
    val stitch = stitchStroke()
    when (scene) {
        0 -> { // Meadow: felt sky, rayed sun, stitched clouds, layered hills.
            drawRect(Color(0xFF7FC9E8))
            feltSpeckles(seed = 11, count = 60, color = FeltColors.StitchCream.copy(alpha = 0.10f), yTo = 0.62f)

            // Sun with felt triangle rays, stitched ring and a button face.
            val sunC = Offset(w * 0.86f, h * 0.17f)
            val sunR = u * 0.105f
            repeat(8) { i ->
                val a = i * 0.7854f + 0.3927f
                val dir = Offset(cos(a), sin(a))
                val side = Offset(-dir.y, dir.x)
                val ray = Path().apply {
                    moveTo(sunC.x + dir.x * sunR * 1.08f + side.x * sunR * 0.30f, sunC.y + dir.y * sunR * 1.08f + side.y * sunR * 0.30f)
                    lineTo(sunC.x + dir.x * sunR * 1.52f, sunC.y + dir.y * sunR * 1.52f)
                    lineTo(sunC.x + dir.x * sunR * 1.08f - side.x * sunR * 0.30f, sunC.y + dir.y * sunR * 1.08f - side.y * sunR * 0.30f)
                    close()
                }
                drawPath(ray, if (i % 2 == 0) FeltColors.Orange else FeltColors.Sunshine)
            }
            drawCircle(FeltColors.Sunshine, radius = sunR, center = sunC)
            drawCircle(FeltColors.StitchCream, radius = sunR - 9f, center = sunC, style = stitch)
            drawCircle(FeltColors.Ink, radius = sunR * 0.07f, center = Offset(sunC.x - sunR * 0.32f, sunC.y - sunR * 0.12f))
            drawCircle(FeltColors.Ink, radius = sunR * 0.07f, center = Offset(sunC.x + sunR * 0.32f, sunC.y - sunR * 0.12f))
            drawCircle(FeltColors.Rose.copy(alpha = 0.45f), radius = sunR * 0.16f, center = Offset(sunC.x - sunR * 0.55f, sunC.y + sunR * 0.22f))
            drawCircle(FeltColors.Rose.copy(alpha = 0.45f), radius = sunR * 0.16f, center = Offset(sunC.x + sunR * 0.55f, sunC.y + sunR * 0.22f))
            val smile = Path().apply {
                moveTo(sunC.x - sunR * 0.34f, sunC.y + sunR * 0.18f)
                quadraticBezierTo(sunC.x, sunC.y + sunR * 0.58f, sunC.x + sunR * 0.34f, sunC.y + sunR * 0.18f)
            }
            drawPath(smile, FeltColors.Ink, style = Stroke(width = (sunR * 0.07f).coerceAtLeast(3f), cap = StrokeCap.Round))

            feltCloud(w * 0.20f, h * 0.14f, u * 0.16f)
            feltCloud(w * 0.53f, h * 0.09f, u * 0.115f)
            if (w > h * 1.15f) feltCloud(w * 0.67f, h * 0.24f, u * 0.095f)
            feltBird(w * 0.38f, h * 0.24f, u * 0.028f)
            feltBird(w * 0.46f, h * 0.29f, u * 0.022f)

            // Three overlapping felt hills, each with a stitched top edge.
            drawPath(hillPath(w, h, h * 0.68f, w * 0.28f, h * 0.50f, h * 0.64f), Color(0xFF8ED081))
            drawPath(hillStitchPath(w, h * 0.68f, w * 0.28f, h * 0.50f, h * 0.64f), FeltColors.StitchCream.copy(alpha = 0.85f), style = stitch)
            drawPath(hillPath(w, h, h * 0.80f, w * 0.82f, h * 0.62f, h * 0.74f), FeltColors.Mint)
            drawPath(hillStitchPath(w, h * 0.80f, w * 0.82f, h * 0.62f, h * 0.74f), FeltColors.StitchCream.copy(alpha = 0.85f), style = stitch)
            drawPath(hillPath(w, h, h * 0.76f, w * 0.16f, h * 0.64f, h * 0.88f), Color(0xFF57B96B))
            drawPath(hillStitchPath(w, h * 0.76f, w * 0.16f, h * 0.64f, h * 0.88f), FeltColors.StitchCream.copy(alpha = 0.85f), style = stitch)
            feltSpeckles(seed = 12, count = 55, color = Color(0xFF1E6B3C).copy(alpha = 0.10f), yFrom = 0.66f)

            // Felt tree on the left hill: trapezoid trunk, scalloped canopy.
            val treeX = w * 0.09f
            val trunkTop = h * 0.60f
            val trunkBase = h * 0.82f
            val trunk = Path().apply {
                moveTo(treeX - u * 0.020f, trunkTop)
                lineTo(treeX + u * 0.020f, trunkTop)
                lineTo(treeX + u * 0.034f, trunkBase)
                lineTo(treeX - u * 0.034f, trunkBase)
                close()
            }
            drawPath(trunk, Color(0xFF7A4A2B))
            drawCircle(Color(0xFF2F8F57), radius = u * 0.068f, center = Offset(treeX - u * 0.062f, trunkTop - u * 0.045f))
            drawCircle(Color(0xFF2F8F57), radius = u * 0.068f, center = Offset(treeX + u * 0.062f, trunkTop - u * 0.045f))
            drawCircle(Color(0xFF35A05F), radius = u * 0.088f, center = Offset(treeX, trunkTop - u * 0.10f))
            drawCircle(FeltColors.StitchCream.copy(alpha = 0.8f), radius = u * 0.088f - 9f, center = Offset(treeX, trunkTop - u * 0.10f), style = stitch)
            listOf(-0.045f to -0.13f, 0.05f to -0.085f, -0.01f to -0.045f).forEach { (dx, dy) ->
                drawCircle(FeltColors.Coral, radius = u * 0.014f, center = Offset(treeX + u * dx, trunkTop + u * dy))
            }

            // Cream stepping stones winding toward the bottom edge.
            listOf(Triple(0.40f, 0.88f, 0.055f), Triple(0.51f, 0.93f, 0.065f), Triple(0.63f, 0.98f, 0.075f)).forEach { (fx, fy, fr) ->
                drawOval(FeltColors.Cream.copy(alpha = 0.85f), Offset(w * fx - u * fr, h * fy - u * fr * 0.42f), Size(u * fr * 2f, u * fr * 0.84f))
            }
            val flowerColors = listOf(FeltColors.Rose, FeltColors.Coral, FeltColors.Sunshine, FeltColors.Grape, FeltColors.Rose, FeltColors.Orange)
            listOf(0.20f to 0.86f, 0.30f to 0.93f, 0.70f to 0.86f, 0.78f to 0.93f, 0.24f to 0.97f, 0.58f to 0.84f).forEachIndexed { i, (fx, fy) ->
                feltFlower(w * fx, h * fy, u * 0.020f, flowerColors[i % flowerColors.size])
            }
            listOf(0.16f to 0.92f, 0.36f to 0.84f, 0.66f to 0.95f, 0.82f to 0.84f).forEach { (fx, fy) ->
                grassTuft(w * fx, h * fy, u * 0.045f)
            }
        }
        1 -> { // Sea: scalloped felt wave bands, foam, fish, sand and coral.
            drawRect(Color(0xFF1E6F94))
            val bands = listOf(Color(0xFF3FA7C4), Color(0xFF2E86AB), Color(0xFF256F92), Color(0xFF1E5F80))
            bands.forEachIndexed { i, color ->
                val topY = h * (0.14f + i * 0.185f)
                val phase = if (i % 2 == 0) 0f else u * 0.11f
                drawPath(scallopBandPath(w, topY, u * 0.028f, h, phase), color)
                drawPath(scallopStitchPath(w, topY, u * 0.028f, phase), FeltColors.StitchCream.copy(alpha = 0.65f), style = stitch)
            }
            // Felt sky above the waterline (no plain white band): sky,
            // stitched sun and clouds, then a thin foam scallop where
            // sky meets sea.
            drawRect(FeltColors.Sky, size = Size(w, h * 0.14f))
            drawCircle(FeltColors.Sunshine, radius = u * 0.045f, center = Offset(w * 0.88f, h * 0.065f))
            drawCircle(FeltColors.StitchCream, radius = u * 0.045f - 7f, center = Offset(w * 0.88f, h * 0.065f), style = stitch)
            feltCloud(w * 0.18f, h * 0.07f, u * 0.11f)
            feltCloud(w * 0.52f, h * 0.05f, u * 0.085f)
            drawPath(scallopBandPath(w, h * 0.125f, u * 0.018f, h * 0.155f, u * 0.06f), FeltColors.Cream)
            drawPath(scallopStitchPath(w, h * 0.15f, u * 0.010f, u * 0.06f), FeltColors.Sky.copy(alpha = 0.6f), style = stitch)
            feltSpeckles(seed = 21, count = 55, color = FeltColors.StitchCream.copy(alpha = 0.08f), yFrom = 0.10f, yTo = 0.86f)

            // Stitched bubbles rising through the water.
            val bubbles = Random(23)
            repeat(22) {
                val cx = w * (0.05f + bubbles.nextFloat() * 0.90f)
                val cy = h * (0.16f + bubbles.nextFloat() * 0.62f)
                val r = 4f + bubbles.nextFloat() * u * 0.018f
                drawCircle(FeltColors.StitchCream.copy(alpha = 0.55f), radius = r, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                drawCircle(FeltColors.StitchCream.copy(alpha = 0.8f), radius = r * 0.22f, center = Offset(cx - r * 0.35f, cy - r * 0.35f))
            }

            feltFish(w * 0.17f, h * 0.32f, u * 0.085f, FeltColors.Sunshine, 1f)
            feltFish(w * 0.84f, h * 0.44f, u * 0.072f, FeltColors.Coral, -1f)
            if (w > h * 1.15f) feltFish(w * 0.60f, h * 0.26f, u * 0.058f, FeltColors.Rose, 1f)

            // Sandy felt floor with a stitched scalloped edge.
            drawPath(scallopBandPath(w, h * 0.885f, u * 0.022f, h, 0f), Color(0xFFF3D9A4))
            drawPath(scallopStitchPath(w, h * 0.885f, u * 0.022f, 0f), FeltColors.LinenDark, style = stitch)
            feltSpeckles(seed = 24, count = 36, color = Color(0xFFB98A4A).copy(alpha = 0.16f), yFrom = 0.90f)

            seaweed(w * 0.055f, h * 0.97f, h * 0.30f, u * 0.05f)
            seaweed(w * 0.945f, h * 0.97f, h * 0.24f, u * 0.042f)
            coral(w * 0.15f, h * 0.97f, u * 0.075f)
            drawStarfish(w * 0.34f, h * 0.945f, u * 0.034f)
            listOf(Triple(0.50f, 0.95f, FeltColors.Rose), Triple(0.66f, 0.965f, FeltColors.Grape), Triple(0.78f, 0.94f, FeltColors.Coral)).forEach { (fx, fy, color) ->
                drawOval(color, Offset(w * fx - u * 0.026f, h * fy - u * 0.016f), Size(u * 0.052f, u * 0.032f))
                drawOval(FeltColors.StitchCream.copy(alpha = 0.8f), Offset(w * fx - u * 0.026f + 6f, h * fy - u * 0.016f + 5f), Size((u * 0.052f - 12f).coerceAtLeast(2f), (u * 0.032f - 10f).coerceAtLeast(2f)), style = stitchStroke(2.5f))
            }
        }
        else -> { // Space: night felt, nebula patches, ringed planet, moon.
            val night = Color(0xFF241D3D)
            drawRect(night)
            // Solid felt nebula patches with stitched oval edges.
            drawOval(FeltColors.Grape.copy(alpha = 0.50f), Offset(-w * 0.12f, h * 0.04f), Size(w * 0.68f, h * 0.40f))
            drawOval(FeltColors.StitchCream.copy(alpha = 0.35f), Offset(-w * 0.12f + 12f, h * 0.04f + 12f), Size(w * 0.68f - 24f, h * 0.40f - 24f), style = stitch)
            drawOval(FeltColors.Sky.copy(alpha = 0.30f), Offset(w * 0.42f, h * 0.40f), Size(w * 0.72f, h * 0.44f))
            drawOval(FeltColors.StitchCream.copy(alpha = 0.28f), Offset(w * 0.42f + 12f, h * 0.40f + 12f), Size(w * 0.72f - 24f, h * 0.44f - 24f), style = stitch)
            drawOval(FeltColors.Rose.copy(alpha = 0.20f), Offset(w * 0.02f, h * 0.56f), Size(w * 0.56f, h * 0.36f))
            feltSpeckles(seed = 31, count = 45, color = FeltColors.StitchCream.copy(alpha = 0.07f))

            // Sparkle stars and dot stars, fixed seed so they never jump.
            val rnd = Random(7)
            repeat(56) {
                val cx = rnd.nextFloat() * w
                val cy = rnd.nextFloat() * h * 0.86f
                val r = rnd.nextFloat() * u * 0.016f + u * 0.008f
                if (it % 3 == 2) {
                    drawCircle(FeltColors.StitchCream.copy(alpha = 0.85f), radius = r * 0.32f, center = Offset(cx, cy))
                } else {
                    drawPath(sparklePath(cx, cy, r), if (it % 3 == 0) FeltColors.Sunshine else FeltColors.StitchCream)
                }
            }
            // A little stitched constellation across the top.
            val constellation = listOf(0.34f to 0.18f, 0.43f to 0.11f, 0.52f to 0.19f, 0.60f to 0.13f)
            for (i in 0 until constellation.size - 1) {
                drawLine(
                    FeltColors.StitchCream.copy(alpha = 0.55f),
                    Offset(w * constellation[i].first, h * constellation[i].second),
                    Offset(w * constellation[i + 1].first, h * constellation[i + 1].second),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                )
            }
            constellation.forEach { (fx, fy) ->
                drawPath(sparklePath(w * fx, h * fy, u * 0.022f), FeltColors.Sunshine)
            }

            // Crescent moon: stitch ring first, night patch cuts the crescent.
            val moonC = Offset(w * 0.15f, h * 0.19f)
            val moonR = u * 0.090f
            drawCircle(FeltColors.Cream, radius = moonR, center = moonC)
            drawCircle(FeltColors.LinenDark, radius = moonR - 9f, center = moonC, style = stitch)
            drawCircle(night, radius = moonR * 0.84f, center = Offset(moonC.x + moonR * 0.52f, moonC.y - moonR * 0.34f))
            drawCircle(FeltColors.Ink, radius = moonR * 0.07f, center = Offset(moonC.x - moonR * 0.52f, moonC.y - moonR * 0.10f))

            // Ringed felt planet: back ring, banded ball, front ring sweep.
            val planetC = Offset(w * 0.82f, h * 0.26f)
            val planetR = u * 0.110f
            drawOval(
                FeltColors.Sunshine,
                Offset(planetC.x - planetR * 1.65f, planetC.y - planetR * 0.42f),
                Size(planetR * 3.3f, planetR * 0.84f),
                style = Stroke(width = u * 0.020f),
            )
            drawCircle(FeltColors.Rose, radius = planetR, center = planetC)
            listOf(-0.38f to 0.88f, 0.02f to 1.0f, 0.42f to 0.86f).forEach { (dy, half) ->
                val band = Path().apply {
                    moveTo(planetC.x - planetR * half, planetC.y + planetR * dy)
                    quadraticBezierTo(planetC.x, planetC.y + planetR * (dy + 0.30f), planetC.x + planetR * half, planetC.y + planetR * dy)
                }
                drawPath(band, Color(0xFFE88CA0).copy(alpha = 0.75f), style = Stroke(width = planetR * 0.17f, cap = StrokeCap.Round))
            }
            drawCircle(FeltColors.StitchCream, radius = planetR - 9f, center = planetC, style = stitch)
            val frontRing = Path().apply {
                moveTo(planetC.x - planetR * 1.65f, planetC.y)
                quadraticBezierTo(planetC.x, planetC.y + planetR * 0.86f, planetC.x + planetR * 1.65f, planetC.y)
            }
            drawPath(frontRing, FeltColors.Sunshine, style = Stroke(width = u * 0.020f, cap = StrokeCap.Round))
            drawPath(frontRing, FeltColors.StitchCream.copy(alpha = 0.85f), style = stitchStroke(2.5f))

            // Small mint planet with stitched craters.
            val smallC = Offset(w * 0.17f, h * 0.62f)
            val smallR = u * 0.055f
            drawCircle(FeltColors.Mint, radius = smallR, center = smallC)
            drawCircle(FeltColors.StitchCream.copy(alpha = 0.85f), radius = smallR - 8f, center = smallC, style = stitch)
            drawCircle(Color(0xFF2F8F57), radius = smallR * 0.20f, center = Offset(smallC.x - smallR * 0.35f, smallC.y - smallR * 0.20f))
            drawCircle(Color(0xFF2F8F57), radius = smallR * 0.14f, center = Offset(smallC.x + smallR * 0.38f, smallC.y + smallR * 0.32f))

            // Felt planet ground along the bottom, with craters and a flag.
            drawPath(hillPath(w, h, h * 0.88f, w * 0.30f, h * 0.78f, h * 0.86f), Color(0xFF4A3566))
            drawPath(hillStitchPath(w, h * 0.88f, w * 0.30f, h * 0.78f, h * 0.86f), FeltColors.StitchCream.copy(alpha = 0.7f), style = stitch)
            listOf(Triple(0.34f, 0.93f, 0.045f), Triple(0.58f, 0.96f, 0.058f), Triple(0.76f, 0.92f, 0.036f)).forEach { (fx, fy, fr) ->
                drawOval(Color(0xFF38284F), Offset(w * fx - u * fr, h * fy - u * fr * 0.38f), Size(u * fr * 2f, u * fr * 0.76f))
                drawOval(FeltColors.StitchCream.copy(alpha = 0.45f), Offset(w * fx - u * fr + 7f, h * fy - u * fr * 0.38f + 5f), Size((u * fr * 2f - 14f).coerceAtLeast(2f), (u * fr * 0.76f - 10f).coerceAtLeast(2f)), style = stitchStroke(2.5f))
            }
            val flagX = w * 0.12f
            val flagBase = h * 0.93f
            drawLine(FeltColors.Cream, Offset(flagX, flagBase), Offset(flagX, flagBase - u * 0.11f), strokeWidth = 4f, cap = StrokeCap.Round)
            val flag = Path().apply {
                moveTo(flagX, flagBase - u * 0.11f)
                lineTo(flagX + u * 0.075f, flagBase - u * 0.085f)
                lineTo(flagX, flagBase - u * 0.06f)
                close()
            }
            drawPath(flag, FeltColors.Coral)
        }
    }
}

/** Dashed thread stroke used for every stitched felt edge in the scenes. */
private fun stitchStroke(width: Float = 3.5f): Stroke =
    Stroke(width = width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f))

/** Tiny fixed-seed fibre flecks so flat felt patches do not look printed. */
private fun DrawScope.feltSpeckles(seed: Int, count: Int, color: Color, yFrom: Float = 0f, yTo: Float = 1f) {
    val rnd = Random(seed)
    repeat(count) {
        val x = rnd.nextFloat() * size.width
        val y = (yFrom + rnd.nextFloat() * (yTo - yFrom)) * size.height
        val len = 5f + rnd.nextFloat() * 7f
        drawLine(color, Offset(x, y), Offset(x + len, y + len * 0.25f), strokeWidth = 2f, cap = StrokeCap.Round)
    }
}

/** Cream felt cloud patch with a dashed stitched outline. */
private fun DrawScope.feltCloud(cx: Float, cy: Float, s: Float) {
    val cloud = Path().apply {
        moveTo(cx - s, cy + s * 0.32f)
        quadraticBezierTo(cx - s, cy - s * 0.25f, cx - s * 0.55f, cy - s * 0.28f)
        quadraticBezierTo(cx - s * 0.45f, cy - s * 0.75f, cx - s * 0.05f, cy - s * 0.62f)
        quadraticBezierTo(cx + s * 0.25f, cy - s * 0.95f, cx + s * 0.55f, cy - s * 0.45f)
        quadraticBezierTo(cx + s * 1.02f, cy - s * 0.35f, cx + s * 0.95f, cy + s * 0.32f)
        quadraticBezierTo(cx + s * 0.50f, cy + s * 0.52f, cx, cy + s * 0.38f)
        quadraticBezierTo(cx - s * 0.55f, cy + s * 0.52f, cx - s, cy + s * 0.32f)
        close()
    }
    drawPath(cloud, FeltColors.Cream)
    drawPath(cloud, FeltColors.Sky.copy(alpha = 0.55f), style = stitchStroke())
}

/** Two little stitched-look bird arcs in the meadow sky. */
private fun DrawScope.feltBird(cx: Float, cy: Float, s: Float) {
    val bird = Path().apply {
        moveTo(cx - s, cy)
        quadraticBezierTo(cx - s * 0.5f, cy - s * 0.8f, cx, cy)
        quadraticBezierTo(cx + s * 0.5f, cy - s * 0.8f, cx + s, cy)
    }
    drawPath(bird, FeltColors.Ink.copy(alpha = 0.60f), style = Stroke(width = 3f, cap = StrokeCap.Round))
}

/** Filled hill patch: curved top edge, straight sides down to the bottom. */
private fun hillPath(w: Float, h: Float, leftY: Float, peakX: Float, peakY: Float, rightY: Float): Path =
    Path().apply {
        moveTo(0f, h)
        lineTo(0f, leftY)
        quadraticBezierTo(peakX, peakY, w, rightY)
        lineTo(w, h)
        close()
    }

/** The same hill top edge dropped a little, for the dashed stitch line. */
private fun hillStitchPath(w: Float, leftY: Float, peakX: Float, peakY: Float, rightY: Float): Path =
    Path().apply {
        moveTo(0f, leftY + 12f)
        quadraticBezierTo(peakX, peakY + 12f, w, rightY + 12f)
    }

/** Scallop-topped felt band (wave layer, foam, sand) down to [bottom]. */
private fun DrawScope.scallopBandPath(w: Float, topY: Float, amp: Float, bottom: Float, phase: Float): Path {
    val step = (size.minDimension * 0.22f).coerceAtLeast(48f)
    var x = -step + phase
    return Path().apply {
        moveTo(x, bottom)
        lineTo(x, topY)
        while (x < w + step) {
            quadraticBezierTo(x + step * 0.5f, topY - amp * 2f, x + step, topY)
            x += step
        }
        lineTo(x, bottom)
        close()
    }
}

/** Dashed stitch line following a scalloped band edge, dropped inside it. */
private fun DrawScope.scallopStitchPath(w: Float, topY: Float, amp: Float, phase: Float): Path {
    val step = (size.minDimension * 0.22f).coerceAtLeast(48f)
    var x = -step + phase
    return Path().apply {
        moveTo(x, topY + 12f)
        while (x < w + step) {
            quadraticBezierTo(x + step * 0.5f, topY - amp * 2f + 12f, x + step, topY + 12f)
            x += step
        }
    }
}

/** Five-petal felt flower with a cream button centre. */
private fun DrawScope.feltFlower(cx: Float, cy: Float, r: Float, color: Color) {
    repeat(5) { i ->
        val a = i * 1.2566f - 1.5708f
        drawCircle(color, radius = r * 0.72f, center = Offset(cx + cos(a) * r, cy + sin(a) * r))
    }
    drawCircle(FeltColors.Cream, radius = r * 0.55f, center = Offset(cx, cy))
    drawCircle(FeltColors.Ink.copy(alpha = 0.7f), radius = r * 0.18f, center = Offset(cx, cy))
}

/** Three felt grass blades fanning up from one point. */
private fun DrawScope.grassTuft(cx: Float, cy: Float, s: Float) {
    val blade = Stroke(width = 3.5f, cap = StrokeCap.Round)
    listOf(-0.55f, 0f, 0.55f).forEach { lean ->
        val path = Path().apply {
            moveTo(cx, cy)
            quadraticBezierTo(cx + s * lean * 0.4f, cy - s * 0.6f, cx + s * lean, cy - s)
        }
        drawPath(path, Color(0xFF2F8F57), style = blade)
    }
}

/** Felt fish patch: triangle tail, oval body, stitched edge, button eye. */
private fun DrawScope.feltFish(cx: Float, cy: Float, s: Float, color: Color, dir: Float) {
    val tail = Path().apply {
        moveTo(cx - dir * s * 0.80f, cy)
        lineTo(cx - dir * s * 1.38f, cy - s * 0.58f)
        lineTo(cx - dir * s * 1.38f, cy + s * 0.58f)
        close()
    }
    drawPath(tail, color)
    drawOval(color, Offset(cx - s, cy - s * 0.46f), Size(s * 2f, s * 0.92f))
    drawOval(FeltColors.StitchCream.copy(alpha = 0.85f), Offset(cx - s + 8f, cy - s * 0.46f + 7f), Size((s * 2f - 16f).coerceAtLeast(2f), (s * 0.92f - 14f).coerceAtLeast(2f)), style = stitchStroke(2.5f))
    drawCircle(FeltColors.Ink, radius = s * 0.09f, center = Offset(cx + dir * s * 0.55f, cy - s * 0.12f))
    drawCircle(FeltColors.StitchCream, radius = s * 0.035f, center = Offset(cx + dir * s * 0.58f, cy - s * 0.16f))
}

/** Wavy felt seaweed strand with oval leaves. */
private fun DrawScope.seaweed(x: Float, baseY: Float, height: Float, s: Float) {
    val strand = Path().apply {
        moveTo(x, baseY)
        quadraticBezierTo(x - s * 0.7f, baseY - height * 0.35f, x + s * 0.2f, baseY - height * 0.62f)
        quadraticBezierTo(x + s * 0.8f, baseY - height * 0.85f, x, baseY - height)
    }
    drawPath(strand, FeltColors.Mint, style = Stroke(width = s * 0.34f, cap = StrokeCap.Round))
    listOf(0.30f to -1f, 0.55f to 1f, 0.80f to -1f).forEach { (fy, side) ->
        drawOval(
            Color(0xFF57B96B),
            Offset(x + side * s * 0.55f - s * 0.42f, baseY - height * fy - s * 0.20f),
            Size(s * 0.84f, s * 0.40f),
        )
    }
}

/** Branching felt coral with rose tips. */
private fun DrawScope.coral(x: Float, baseY: Float, s: Float) {
    val branch = Stroke(width = s * 0.20f, cap = StrokeCap.Round)
    listOf(-0.75f to 0.72f, -0.25f to 1.0f, 0.35f to 0.88f, 0.80f to 0.60f).forEach { (lean, tall) ->
        drawLine(FeltColors.Coral, Offset(x, baseY), Offset(x + s * lean, baseY - s * tall), strokeWidth = branch.width, cap = StrokeCap.Round)
        drawCircle(FeltColors.Rose, radius = s * 0.13f, center = Offset(x + s * lean, baseY - s * tall))
    }
    drawCircle(FeltColors.Coral, radius = s * 0.22f, center = Offset(x, baseY - s * 0.08f))
}

/** Five-point felt starfish with cream stitch dots. */
private fun DrawScope.drawStarfish(cx: Float, cy: Float, r: Float) {
    val star = Path()
    repeat(10) { i ->
        val a = i * 0.6283f - 1.5708f
        val rad = if (i % 2 == 0) r else r * 0.48f
        val px = cx + cos(a) * rad
        val py = cy + sin(a) * rad
        if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
    }
    star.close()
    drawPath(star, FeltColors.Orange)
    drawCircle(FeltColors.StitchCream.copy(alpha = 0.9f), radius = r * 0.14f, center = Offset(cx, cy))
}

/** Four-point sparkle star, the classic felt appliqué shape. */
private fun sparklePath(cx: Float, cy: Float, r: Float): Path = Path().apply {
    moveTo(cx, cy - r)
    lineTo(cx + r * 0.30f, cy - r * 0.30f)
    lineTo(cx + r, cy)
    lineTo(cx + r * 0.30f, cy + r * 0.30f)
    lineTo(cx, cy + r)
    lineTo(cx - r * 0.30f, cy + r * 0.30f)
    lineTo(cx - r, cy)
    lineTo(cx - r * 0.30f, cy - r * 0.30f)
    close()
}
