package com.cojocari.alphabet.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.data.Letter
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.ChoiceTile
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.DemoEnd
import com.cojocari.alphabet.ui.components.DemoRounds
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.games.ListenAgainRow
import com.cojocari.alphabet.ui.components.waitUntilSaid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class Round(val target: Letter, val choices: List<Letter>)

/** Starts easy (2 choices) and adds a choice as the child collects stars. */
private fun choicesFor(stars: Int) = when {
    stars < 5 -> 2
    stars < 12 -> 3
    else -> 4
}

private fun newRound(alphabet: List<Letter>, stars: Int, previous: Letter?, rnd: kotlin.random.Random): Round {
    val target = alphabet.filter { it != previous }.random(rnd)
    val others = alphabet.filter { it != target }.shuffled(rnd).take(stars - 1)
    return Round(target, (others + target).shuffled(rnd))
}

/**
 * "Find the letter" quiz. The app says a letter out loud; the child taps it among a few
 * big tiles. Wrong taps wobble and fade away so the child always ends up succeeding.
 */
@Composable
fun QuizScreen(onHome: () -> Unit) {
    val speaker = LocalSpeaker.current
    val scope = rememberCoroutineScope()
    val language = LocalLanguage.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val access = LocalGameAccess.current
    var demoOver by remember { mutableStateOf(false) }
    val t = language.strings

    var stars by rememberSaveable { mutableIntStateOf(0) }
    var roundNo by remember { mutableIntStateOf(0) }
    var round by remember { mutableStateOf(newRound(language.alphabet, access.level.pick(2, 3, 4), null, access.random)) }
    val wrong = remember { mutableStateListOf<Char>() }
    var solved by remember { mutableStateOf(false) }
    var celebrate by remember { mutableIntStateOf(0) }

    fun ask() = speaker.say(t.findLetter(round.target))

    LaunchedEffect(roundNo) {
        delay(300)
        ask()
    }

    fun onPick(letter: Letter, shake: suspend () -> Unit) {
        if (solved || letter.char in wrong) return
        if (letter == round.target) {
            solved = true
            stars++
            sfx.success()
            progress.addStar()
            progress.markLearned(language, letter.char)
            celebrate++
            speaker.say(t.correct(t.praise.random(), letter, superstar = stars % 5 == 0))
            scope.launch {
                speaker.waitUntilSaid(progress, minMs = 1800)
                if (access.demo && stars >= DemoRounds) {
                    demoOver = true
                    return@launch
                }
                round = newRound(language.alphabet, access.level.pick(2, 3, 4), round.target, access.random)
                wrong.clear()
                solved = false
                roundNo++
            }
        } else {
            wrong += letter.char
            sfx.wrong()
            speaker.say(t.wrong(letter, round.target))
            scope.launch { shake() }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            TopBar(onBack = onHome) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FeltStar(Modifier.size(42.dp))
                    Text(
                        "$stars",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = FeltColors.Orange,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }

            // The question on a cream felt pill; after solving it shows the
            // felt picture and its word. Listening again is the shared
            // ListenAgainRow under the tiles, like the other minigames.
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .shadow(6.dp, RoundedCornerShape(36.dp))
                    .clip(RoundedCornerShape(36.dp))
                    .background(FeltColors.Cream)
                    .stitchedBorder(color = FeltColors.LinenDark, corner = 36.dp, inset = 6.dp)
                    .padding(horizontal = 34.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (solved) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FeltPicture(round.target.emoji, size = 52.dp)
                        Text(
                            text = round.target.word,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            color = FeltColors.Ink,
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                } else {
                    Text(
                        text = t.findLetterLabel,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = FeltColors.Ink,
                    )
                }
            }

            // Answer tiles: one column for 2 choices, a 2x2 grid for 3 or 4.
            key(roundNo) {
                val rows = if (round.choices.size <= 2) round.choices.map { listOf(it) } else round.choices.chunked(2)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            row.forEach { l ->
                                AnswerTile(
                                    letter = l,
                                    isWrong = l.char in wrong,
                                    isRight = solved && l == round.target,
                                    isTarget = l == round.target,
                                    dimmed = solved && l != round.target,
                                    modifier = Modifier.weight(1f, fill = false),
                                    onPick = ::onPick,
                                )
                            }
                        }
                    }
                }
            }
            ListenAgainRow { ask() }
        }
        Celebration(trigger = celebrate)
        if (demoOver) DemoEnd(onBack = onHome)
    }
}

@Composable
private fun AnswerTile(
    letter: Letter,
    isWrong: Boolean,
    isRight: Boolean,
    isTarget: Boolean,
    dimmed: Boolean,
    modifier: Modifier,
    onPick: (Letter, suspend () -> Unit) -> Unit,
) {
    // The shared felt answer tile (patch, stitching, squish, wobble on a wrong
    // tap, grow on the right one), the same as every pick game. ChoiceTile
    // wobbles a non-answer itself, so the shake handed to onPick is a no-op;
    // the wrong/right handling in onPick is unchanged.
    ChoiceTile(
        text = letter.char.toString(),
        color = letter.color,
        right = isRight,
        faded = isWrong || dimmed,
        isAnswer = isTarget,
        modifier = modifier,
        fontSize = 140.sp,
        onPick = { onPick(letter) {} },
    )
}
