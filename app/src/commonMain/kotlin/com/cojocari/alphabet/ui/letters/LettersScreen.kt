package com.cojocari.alphabet.ui.letters

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSpeaker
import androidx.compose.ui.unit.TextUnit
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.RoundButton
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.stitchedRing

/**
 * Letter flash cards. One huge card per letter; tap it to hear the letter and its word,
 * swipe or press the arrows to move on. A strip at the bottom jumps to any letter.
 */
@Composable
fun LettersScreen(onHome: () -> Unit, items: List<CardItem>) {
    val speaker = LocalSpeaker.current

    var saved by rememberSaveable { mutableIntStateOf(0) }
    // The Romanian alphabet is longer, and the language can change here.
    val index = saved.coerceAtMost(items.lastIndex)
    val letter = items[index]

    fun go(delta: Int) {
        saved = (saved.coerceAtMost(items.lastIndex) + delta + items.size) % items.size
    }

    LaunchedEffect(index, items) { speaker.say(letter.spoken) }

    val strip = rememberLazyListState()
    LaunchedEffect(index) { strip.animateScrollToItem((index - 2).coerceAtLeast(0)) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(onBack = onHome) {
            RoundButton("🔊", FeltColors.Sunshine, onClick = { speaker.say(letter.spoken) }, size = 64.dp)
        }

        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it * dir } + scaleIn(initialScale = 0.8f))
                    .togetherWith(slideOutHorizontally { -it * dir })
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .pointerInput(items) {
                    var dragged = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragged = 0f },
                        onDragEnd = {
                            if (dragged < -80f) go(1) else if (dragged > 80f) go(-1)
                        },
                    ) { _, amount -> dragged += amount }
                },
            label = "card",
        ) { i ->
            val l = items[i.coerceAtMost(items.lastIndex)]
            LetterCard(l) { speaker.say(l.spoken) }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RoundButton("⬅️", FeltColors.Sky, onClick = { go(-1) }, size = 84.dp)
            RoundButton("➡️", FeltColors.Sky, onClick = { go(1) }, size = 84.dp)
        }

        LazyRow(
            state = strip,
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(items) { i, l ->
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (i == index) l.color else FeltColors.Cream)
                        .bouncyClick { saved = i }
                        .stitchedRing(color = if (i == index) FeltColors.StitchCream else l.color),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        l.chip,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = if (i == index) FeltColors.Cream else l.color,
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterCard(letter: CardItem, onTap: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Read here: inside the Column below, maxWidth/maxHeight aren't reachable
        // (scope rules). The card's contents scale with the room there is, so a
        // short landscape phone still shows letter, picture and caption, and a
        // tablet gets a bigger card instead of the same phone-sized contents.
        val scale = (minOf(maxWidth, maxHeight).value / 360f).coerceIn(0.45f, 1.35f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .shadow(12.dp, RoundedCornerShape(40.dp))
                .clip(RoundedCornerShape(40.dp))
                .background(FeltColors.Cream)
                .bouncyClick(onTap)
                .stitchedBorder(color = letter.color, corner = 40.dp, inset = 9.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text(
                text = letter.big,
                fontSize = (130f * scale).sp,
                fontWeight = FontWeight.Black,
                color = letter.color,
                lineHeight = (130f * scale).sp,
            )
            // Felt picture where one exists (letter cards); counting rows keep
            // their repeated emoji, which have no single felt icon.
            FeltPicture(
                letter.picture,
                size = (letter.pictureSize.value * 1.15f * scale).dp,
                fallbackSize = letter.pictureSize * scale,
            )
            // Caption on a linen felt label stitched in the letter's colour.
            Text(
                text = letter.caption,
                fontSize = (44f * scale).sp,
                fontWeight = FontWeight.Bold,
                color = FeltColors.Ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(FeltColors.LinenDark)
                    .stitchedBorder(color = letter.color, corner = 28.dp, inset = 5.dp)
                    .padding(horizontal = 26.dp, vertical = 10.dp),
            )
        }
    }
}

/** One flash card: a big letter or number, a picture, a caption and what to say. */
class CardItem(
    val big: String,
    val picture: String,
    val pictureSize: TextUnit,
    val caption: String,
    val spoken: String,
    val color: Color,
    /** Short label in the strip at the bottom. */
    val chip: String,
)
