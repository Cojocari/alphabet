package com.cojocari.alphabet.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.data.StarsPerSticker
import com.cojocari.alphabet.data.Stickers
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.patch_square
import com.cojocari.alphabet.ui.components.FeltBunny
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPatchImage
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.LinenBackground
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.FeltFox
import com.cojocari.alphabet.ui.components.FeltHedgehog
import com.cojocari.alphabet.ui.components.FeltHupi
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import kotlinx.coroutines.launch

/** The sticker album: every 5 stars from any game unlocks the next sticker. */
@Composable
fun StickersScreen(onBack: () -> Unit, onScene: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val t = LocalLanguage.current.strings
    val won = progress.stickersWon

    LaunchedEffect(Unit) { speaker.say(t.stickerBook(won)) }

    LinenBackground(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize()) {
        val compact = com.cojocari.alphabet.ui.components.isCompactWidth()
        TopBar(onBack = onBack) {
            Row(verticalAlignment = Alignment.CenterVertically) {
            // Stars towards the next sticker: ★★★☆☆ 🎁
            if (progress.starsToNextSticker > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = if (compact) 8.dp else 16.dp)) {
                    repeat(StarsPerSticker) { i ->
                        if (i < StarsPerSticker - progress.starsToNextSticker) {
                            FeltStar(Modifier.size(if (compact) 24.dp else 34.dp))
                        } else {
                            Text("☆", fontSize = if (compact) 20.sp else 30.sp, color = FeltColors.Orange, fontWeight = FontWeight.Bold)
                        }
                    }
                    FeltPicture("🎁", if (compact) 30.dp else 40.dp, Modifier.padding(start = if (compact) 4.dp else 8.dp))
                }
            }
            // Play with the stickers in a picture.
            com.cojocari.alphabet.ui.components.RoundButton("🌈", Color(0xFF7BD389), onClick = { sfx.tap(); onScene() }, size = if (compact) 56.dp else 72.dp)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            itemsIndexed(Stickers) { i, sticker ->
                val scope = rememberCoroutineScope()
                val bounce = remember { Animatable(1f) }
                val has = i < won
                val patchTints = listOf(FeltColors.Coral, FeltColors.Sunshine, FeltColors.Mint, FeltColors.Sky, FeltColors.Grape, FeltColors.Rose)
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .scale(bounce.value)
                        .shadow(if (has) 6.dp else 0.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (has) FeltColors.Cream else Color(0x22000000))
                        .stitchedBorder(if (has) patchTints[i % patchTints.size] else Color(0x33000000), corner = 48.dp, inset = 5.dp)
                        .bouncyClick {
                            if (has) {
                                sfx.pop()
                                scope.launch {
                                    bounce.snapTo(1.3f)
                                    bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (has) {
                        FeltPatchImage(Res.drawable.patch_square, patchTints[i % patchTints.size].copy(alpha = 0.18f), Modifier.fillMaxSize())
                        FeltPicture(sticker, 64.dp, fallbackSize = 54.sp)
                    } else {
                        Text("?", fontSize = 34.sp, color = Color(0x55000000), fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
    }
}

/** Big "you won a sticker!" moment, shown over any game. */
@Composable
fun NewStickerOverlay(sticker: String, onDone: () -> Unit) {
    val speaker = LocalSpeaker.current
    val feltSounds = com.cojocari.alphabet.audio.LocalFeltSounds.current
    val t = LocalLanguage.current.strings
    val childName = LocalProgress.current.childName
    val grow = remember(sticker) { Animatable(0f) }
    val visible = remember(sticker) { androidx.compose.runtime.mutableStateOf(false) }

    LaunchedEffect(sticker) {
        // Let the game's own praise finish first (games and the story wait for this overlay).
        kotlinx.coroutines.delay(1200)
        speaker.awaitQuiet(15_000)
        kotlinx.coroutines.delay(300)
        visible.value = true
        feltSounds.sparkle()
        speaker.say(t.newStickerFor(childName))
        grow.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        kotlinx.coroutines.delay(1500)
        speaker.awaitQuiet(8_000)
        kotlinx.coroutines.delay(800)
        onDone()
    }
    if (!visible.value) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .bouncyClick(onDone),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Reward moment from the felt mockup: big golden star, sticker on
            // it, Hupi and friends celebrating underneath.
            Box(
                Modifier.scale(grow.value).size(300.dp),
                contentAlignment = Alignment.Center,
            ) {
                FeltStar(Modifier.fillMaxSize())
                FeltPicture(sticker, 170.dp, fallbackSize = 120.sp)
            }
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                FeltFox(Modifier.size(84.dp))
                FeltHupi(Modifier.size(120.dp))
                FeltBunny(Modifier.size(84.dp))
                FeltHedgehog(Modifier.size(72.dp))
            }
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeltStar(Modifier.size(40.dp)); FeltStar(Modifier.size(52.dp)); FeltStar(Modifier.size(40.dp))
            }
        }
        com.cojocari.alphabet.ui.components.Celebration(trigger = 1)
    }
}
