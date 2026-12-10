package com.cojocari.alphabet.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltHupi
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.stitchedBorder
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

/**
 * Shown over everything when today's play time (set by a parent) is used up.
 * A sleepy owl says goodnight; grown-ups can add 15 minutes through the parental gate.
 */
@Composable
fun RestOverlay(onMoreTime: () -> Unit) {
    val speaker = LocalSpeaker.current
    val progress = LocalProgress.current
    val t = LocalLanguage.current.strings
    val breathe by rememberInfiniteTransition(label = "rest")
        .animateFloat(0.92f, 1.08f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "breathe")

    LaunchedEffect(Unit) { speaker.say(t.restSay(progress.childName)) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF23204D))
            // Block every tap on the game underneath.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center,
    ) {
        // Fit short screens (a phone held sideways is about 400 dp tall): Hupi shrinks with the height and
        // the gaps tighten, so the grown-ups' "more time" button at the bottom always shows; scrolling is the
        // last resort.
        // Quiet felt stars in the corners of the solid night felt.
        FeltStar(Modifier.align(Alignment.TopStart).padding(28.dp).size(30.dp).alpha(0.8f))
        FeltStar(Modifier.align(Alignment.TopEnd).padding(40.dp).size(22.dp).alpha(0.6f))
        FeltStar(Modifier.align(Alignment.BottomStart).padding(44.dp).size(20.dp).alpha(0.5f))
        FeltStar(Modifier.align(Alignment.BottomEnd).padding(30.dp).size(28.dp).alpha(0.7f))
        val short = maxHeight < 560.dp
        val hupiSize = (maxHeight - 330.dp).coerceIn(96.dp, 220.dp)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (short) 8.dp else 20.dp),
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(if (short) 12.dp else 24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                FeltPicture("🌙", if (short) 40.dp else 56.dp)
                FeltStar(Modifier.size(44.dp))
                FeltStar(Modifier.size(32.dp))
            }
            FeltHupi(Modifier.size(hupiSize).scale(breathe))
            Text(t.restTitle, fontSize = if (short) 30.sp else 40.sp, fontWeight = FontWeight.Black, color = Color.White, textAlign = TextAlign.Center)
            Text(
                t.restMore,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .padding(top = if (short) 6.dp else 30.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .stitchedBorder(Color.White.copy(alpha = 0.7f), corner = 20.dp, inset = 4.dp)
                    .clickable(onClick = onMoreTime)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
