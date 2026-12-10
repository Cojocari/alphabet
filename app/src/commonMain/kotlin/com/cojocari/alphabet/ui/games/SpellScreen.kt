package com.cojocari.alphabet.ui.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.FunColors
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.DemoEnd
import com.cojocari.alphabet.ui.components.DemoRounds
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.StarCounter
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.waitUntilSaid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class Tile(val id: Int, val char: Char) {
    var used by mutableStateOf(false)
}

/**
 * Word builder: a picture and empty boxes; the child taps letters in the right order to
 * spell the word. Short words first, longer ones as stars add up.
 */
@Composable
fun SpellScreen(onHome: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val language = LocalLanguage.current
    val t = language.strings
    val scope = rememberCoroutineScope()

    var level by rememberSaveable { mutableIntStateOf(0) }
    var roundNo by remember { mutableIntStateOf(0) }
    val access = LocalGameAccess.current
    var demoOver by remember { mutableStateOf(false) }
    val word = remember(roundNo, language) {
        // Easy: 3-letter words, Medium: up to 4, Hard: up to 6.
        val maxLen = access.level.pick(3, 4, 6)
        language.words.filter { it.text.length <= maxLen }.ifEmpty { language.words }.random(access.random)
    }
    val letters = word.text.uppercase()
    val tiles = remember(word) {
        // The word's letters plus two extra ones to choose from.
        val extras = language.alphabet.map { it.char }.filter { it !in letters }.shuffled(access.random).take(access.level.pick(1, 2, 3))
        (letters.toList() + extras).mapIndexed { i, c -> Tile(i, c) }.shuffled(access.random)
    }
    val placed = remember(word) { mutableStateListOf<Char>() }
    var celebrate by remember { mutableIntStateOf(0) }

    fun nameOf(c: Char) = language.alphabet.firstOrNull { it.char == c }?.name
        ?: com.cojocari.alphabet.data.RomanianDiacriticNames[c] ?: c.toString()

    LaunchedEffect(word) {
        delay(350)
        speaker.say(t.spellAsk(word.text))
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Read here: inside the Column below, maxHeight isn't reachable (scope rules).
        // Short landscape phones get a smaller picture and slots so the letter
        // tiles and the listen-again button stay on screen.
        val short = maxHeight < 560.dp
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            TopBar(onBack = onHome) { StarCounter(level) }
            Box(
                Modifier.weight(1f, fill = false).padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                FeltPicture(word.emoji, size = if (short) 84.dp else 150.dp)
            }

            key(word) {
                BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    val slot = min(if (short) 68.dp else 110.dp, (maxWidth - 10.dp * letters.length) / letters.length)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        letters.forEachIndexed { i, c ->
                            val filled = i < placed.size
                            val slotColor = FunColors[i % FunColors.size]
                            Box(
                                modifier = Modifier
                                    .size(slot)
                                    .shadow(5.dp, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    // Empty slot: cream felt stitched in its colour.
                                    // Filled: solid felt with cream stitching.
                                    .background(if (filled) slotColor else FeltColors.Cream)
                                    .stitchedBorder(
                                        color = if (filled) FeltColors.StitchCream else slotColor,
                                        corner = 18.dp,
                                        inset = 5.dp,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (filled) "$c" else "",
                                    fontSize = (slot.value * 0.55f).sp,
                                    fontWeight = FontWeight.Black,
                                    // Ink on the yellow slot, cream on the rest.
                                    color = if (slotColor == Color(0xFFFFB703)) FeltColors.Ink else FeltColors.Cream,
                                )
                            }
                        }
                    }
                }

                BoxWithConstraints(Modifier.fillMaxWidth().padding(16.dp).weight(1f), contentAlignment = Alignment.Center) {
                    val perRow = if (tiles.size > 6) (tiles.size + 1) / 2 else tiles.size
                    val rows = (tiles.size + perRow - 1) / perRow
                    // Fit the tiles to the height left as well as the width, so
                    // landscape phones shrink them instead of pushing them off.
                    val size = min(
                        min(120.dp, (maxWidth - 12.dp * perRow) / perRow),
                        (maxHeight - 12.dp * (rows - 1)) / rows,
                    ).coerceAtLeast(48.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        tiles.chunked(perRow).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { tile ->
                                    LetterButton(tile, size.value) {
                                        if (tile.used || placed.size >= letters.length) return@LetterButton true
                                        val next = letters[placed.size]
                                        if (tile.char == next) {
                                            tile.used = true
                                            placed += tile.char
                                            sfx.tap()
                                            speaker.say(nameOf(tile.char))
                                            if (placed.size == letters.length) {
                                                level++
                                                celebrate++
                                                sfx.fanfare()
                                                progress.addStar()
                                                speaker.say(t.spellDone(t.praise.random(), word.text))
                                                scope.launch {
                                                    speaker.waitUntilSaid(progress)
                                                    // A demo is three words.
                                                    if (access.demo && level >= 3) demoOver = true else roundNo++
                                                }
                                            }
                                            true
                                        } else {
                                            sfx.wrong()
                                            speaker.say(nameOf(tile.char))
                                            false
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            ListenAgainRow { speaker.say(t.spellAsk(word.text)) }
        }
        Celebration(trigger = celebrate)
        if (demoOver) DemoEnd(onBack = onHome)
    }
}

/** A letter button that wobbles when [onTap] returns false (not the next letter). */
@Composable
private fun LetterButton(tile: Tile, size: Float, onTap: () -> Boolean) {
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    // Each tile its own felt colour; the colour is by tile id, so it never
    // hints at the right letter.
    val tileColor = listOf(
        FeltColors.Coral, FeltColors.Orange, FeltColors.Mint,
        FeltColors.Sky, FeltColors.Grape, FeltColors.Rose,
    )[tile.id % 6]
    Box(
        modifier = Modifier
            .size(size.dp)
            .graphicsLayer { translationX = shake.value }
            .alpha(if (tile.used) 0.2f else 1f)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(tileColor)
            .bouncyClick {
                if (!onTap()) scope.launch {
                    shake.animateTo(0f, keyframes {
                        durationMillis = 400
                        -24f at 60; 24f at 140; -16f at 220; 10f at 300
                    })
                }
            }
            .stitchedBorder(corner = 20.dp, inset = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("${tile.char}", fontSize = (size * 0.5f).sp, fontWeight = FontWeight.Black, color = FeltColors.Cream)
    }
}
