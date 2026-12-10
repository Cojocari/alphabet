package com.cojocari.alphabet.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.resources.patch_square
import kotlinx.coroutines.launch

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
            .then(if (plain) Modifier else Modifier.shadow(10.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)))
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
        // Real felt patch; the tile colour washes over it so each answer keeps its colour.
        FeltPatchImage(
            resource = com.cojocari.alphabet.resources.Res.drawable.patch_square,
            tint = color.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxSize(),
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
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
