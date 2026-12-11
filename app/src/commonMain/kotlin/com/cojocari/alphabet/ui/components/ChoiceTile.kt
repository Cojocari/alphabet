package com.cojocari.alphabet.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.resources.patch_square
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

/**
 * A big square felt pillow answer button with a stitched border. [right] makes it grow, [faded] dims it (wrong guess or
 * another tile won), and a wrong tap wobbles it before [onPick] is told.
 */
@Composable
fun ChoiceTile(
    text: String,
    color: Color,
    right: Boolean,
    faded: Boolean,
    isAnswer: Boolean,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 96.sp,
    plain: Boolean = false,
    content: (@Composable () -> Unit)? = null,
    onPick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val shakeX = remember { Animatable(0f) }
    val scale by animateFloatAsState(
        targetValue = if (right) 1.15f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "scale",
    )
    val fade by animateFloatAsState(if (faded) 0.25f else 1f, label = "fade")

    // Felt star that pops onto the corner as the right tile grows, riding the
    // same spring as the tile itself, so no new timing is introduced.
    val starPop = ((scale - 1f) / 0.15f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .aspectRatio(1f, matchHeightConstraintsFirst = true)
            // Wrong tap: a gentle felt wobble (sideways plus a little tilt), same
            // keyframes and 450 ms as before. Right answer: the springy grow below.
            .graphicsLayer {
                translationX = shakeX.value
                rotationZ = shakeX.value * -0.12f
            }
            .scale(scale)
            .alpha(fade)
            // Shadow shape is a share of the tile, like the patch's own rounded
            // corners, so big tablet tiles get no squarer shadow silhouette
            // behind the patch. Clip stays 32.dp so the corner star is kept.
            .then(if (plain) Modifier else Modifier.shadow(10.dp, RoundedCornerShape(percent = 30)).clip(RoundedCornerShape(32.dp)))
            .bouncyClick {
                if (!isAnswer) {
                    scope.launch {
                        shakeX.animateTo(0f, keyframes {
                            durationMillis = 450
                            -30f at 60; 30f at 140; -24f at 220; 18f at 300; -8f at 380
                        })
                    }
                }
                onPick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (plain && content != null) {
            // Free form, no square patch: the choice draws itself (colours/shapes games).
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
            if (starPop > 0f) {
                FeltStar(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(38.dp)
                        .alpha(starPop)
                        .scale(0.6f + 0.4f * starPop),
                )
            }
            return@Box
        }
        // Real felt patch; the tile colour washes over it so each answer keeps
        // its colour. Tint the patch image itself with SrcAtop, not a square
        // colour box over it: the patch corners are transparent and their
        // radius grows with the tile, so a square wash showed as a tinted
        // square behind the rounded corners on big tablet tiles. SrcAtop
        // keeps the same 0.45 wash on the felt and nothing outside it.
        Image(
            painter = painterResource(com.cojocari.alphabet.resources.Res.drawable.patch_square),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            colorFilter = ColorFilter.tint(color.copy(alpha = 0.45f), BlendMode.SrcAtop),
        )
        // Shrink longer answers so letters/words always fit inside the patch, and never let the
        // text grow past the patch's stitched edge on small tiles (four in a row on a phone).
        val lengthFactor = when {
            text.length <= 1 -> 0.8f
            text.length == 2 -> 0.62f
            text.length == 3 -> 0.5f
            else -> 0.4f
        }
        val tileFactor = when {
            text.length <= 1 -> 0.5f
            text.length == 2 -> 0.4f
            text.length == 3 -> 0.3f
            else -> 0.24f
        }
        val felt = feltIconForEmoji(text)
        if (felt != null) {
            // A picture answer (reading games, story): the felt picture instead of a phone emoji.
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(felt),
                    contentDescription = null,
                    modifier = Modifier.size(minOf(maxWidth, maxHeight) * 0.62f),
                    contentScale = ContentScale.Fit,
                )
            }
        } else BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val tileCap = with(LocalDensity.current) { (minOf(maxWidth, maxHeight) * tileFactor).toSp() }
            val fittedSize = (fontSize * lengthFactor).let { if (it.value > tileCap.value) tileCap else it }
            Text(
                text,
                fontSize = fittedSize,
                fontWeight = FontWeight.Black,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (starPop > 0f) {
            FeltStar(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(38.dp)
                    .alpha(starPop)
                    .scale(0.6f + 0.4f * starPop),
            )
        }
    }
}
