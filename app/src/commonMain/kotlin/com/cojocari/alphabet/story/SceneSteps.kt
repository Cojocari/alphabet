package com.cojocari.alphabet.story

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.AnimalSoundPlayer
import com.cojocari.alphabet.audio.rememberAnimalSoundPlayer
import com.cojocari.alphabet.platform.debugLog
import com.cojocari.alphabet.platform.isDebugBuild
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.Difficulty
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.ChoiceTile
import com.cojocari.alphabet.ui.components.GameAccess
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.LocalShowDifficulty
import com.cojocari.alphabet.ui.components.RoundButton
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.awaitSticker
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.draw.TracePad
import com.cojocari.alphabet.ui.draw.TraceState
import com.cojocari.alphabet.ui.theme.Ink
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Shared by the steps of a scene. */
// The first half of the scene steps (narrate, hatch, meet, ask, teach),
// split out of ScenePlayer.kt; same package, shared SceneContext.
@Composable
internal fun NarrateStep(step: Step.Narrate, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val friend = step.friend
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        ctx.setPrompt(step.text)
        ctx.setMood(step.mood)
        if (step.sound && friend != null) {
            delay(ctx.player.play(friend.key).coerceAtMost(AnimalSoundInScene) + 150)
        }
        speaker.sayAndWait(step.text)
        speaker.awaitQuiet()
        delay(400)
        ctx.next()
    }
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        if (friend != null) {
            Text(
                friend.emoji,
                fontSize = 130.sp,
                modifier = Modifier.bouncyClick { scope.launch { ctx.player.play(friend.key) } },
            )
        } else if (step.mood == Mood.Surprised) {
            // The magpie's news (her mischief, the clues she leaves): she flaps by.
            val flap by rememberInfiniteTransition(label = "flap").animateFloat(0f, 1f, infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "f")
            Magpie(flap, Modifier.size(200.dp))
        }
        Bubble(step.text, Modifier.bouncyClick { speaker.say(step.text) })
        NextArrow { speaker.stop(); ctx.next() }
    }
}

@Composable
internal fun HatchStep(ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val s = LocalLanguage.current.story
    var cracks by remember { mutableIntStateOf(0) }
    val hatched = cracks >= 4
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { speaker.say(s.hatchAsk) }
    LaunchedEffect(hatched) {
        if (!hatched) return@LaunchedEffect
        sfx.fanfare()
        ctx.celebrate()
        speaker.sayAndWait(s.hatchHello)
        delay(500)
        ctx.next()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (!hatched) {
            Egg(
                cracks,
                Modifier
                    .size(320.dp)
                    .rotate(shake.value)
                    .bouncyClick {
                        cracks++
                        sfx.pop()
                        if (cracks < 4) speaker.say(s.hatchCracks[(cracks - 1).coerceIn(0, s.hatchCracks.lastIndex)])
                        scope.launch {
                            for (a in listOf(-10f, 10f, -6f, 6f, 0f)) shake.animateTo(a, tween(60))
                        }
                    },
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Hupi(0, Mood.Happy, Modifier.size(300.dp))
                Bubble(s.hatchHello)
            }
        }
    }
}

@Composable
internal fun MeetStep(item: Item, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val language = LocalLanguage.current
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        ctx.setPrompt(item.meetLine(language))
        ctx.setMood(Mood.Normal)
        speaker.sayAndWait(item.meetLine(language))
        ctx.setMood(Mood.Happy)
        ready = true
        // A short look at the new thing, then on (the arrow skips ahead).
        delay(3000)
        ctx.next()
    }
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier
                .shadow(10.dp, RoundedCornerShape(36.dp))
                .clip(RoundedCornerShape(36.dp))
                .background(Color.White)
                .bouncyClick { speaker.say(item.meetLine(language)) }
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) { MeetCard(item, language) }
        if (ready) NextArrow { speaker.stop(); ctx.next() } else Box(Modifier.size(80.dp))
    }
}

/** Question tiles plus the prompt, like the main games; [hint] makes the right tile glow. */
@Composable
private fun QuestView(quest: Quest, wrong: List<Int>, solved: Boolean, hint: Boolean, onPick: (Int) -> Unit) {
    val glow by rememberInfiniteTransition(label = "hint").animateFloat(0.3f, 1f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "g")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth > maxHeight * 1.1f
        val tiles = @Composable { columns: Int, modifier: Modifier ->
            val rows = quest.choices.indices.chunked(columns)
            Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
                rows.forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { i ->
                            val c = quest.choices[i]
                            val glowing = hint && !solved && i == quest.answer
                            Box(
                                Modifier
                                    .weight(1f, fill = false)
                                    .then(if (glowing) Modifier.border(6.dp, Color(0xFFFFB703).copy(alpha = glow), RoundedCornerShape(36.dp)).padding(6.dp) else Modifier),
                            ) {
                                ChoiceTile(
                                    text = c.text,
                                    color = c.color,
                                    right = solved && i == quest.answer,
                                    faded = i in wrong || (solved && i != quest.answer),
                                    isAnswer = i == quest.answer,
                                    fontSize = c.fontSize,
                                    onPick = { onPick(i) },
                                )
                                if (glowing) Text("👆", fontSize = 54.sp, modifier = Modifier.align(Alignment.BottomEnd).offset(x = 14.dp, y = 20.dp))
                            }
                        }
                    }
                }
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) { quest.prompt(solved) }
                tiles(2, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { quest.prompt(solved) }
                tiles(quest.choices.size.coerceAtMost(4), Modifier.fillMaxWidth().height(170.dp))
            }
        }
    }
}

@Composable
internal fun AskStep(step: Step.Ask, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val story = LocalStory.current
    val language = LocalLanguage.current
    val t = language.strings
    val s = language.story
    val level = progress.difficulty
    val scope = rememberCoroutineScope()
    val together = step.mode == AskMode.Together
    val quest = remember {
        val base = if (together) level.pick(2, 3, 3) else level.pick(2, 3, 4)
        val count = (base - if (ctx.struggles() >= 2) 1 else 0).coerceAtLeast(2)
        questFor(step.item, language, level, count, Random.Default, step.firstLetter)
    }
    val wrong = remember { mutableStateListOf<Int>() }
    var solved by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf(together) }

    LaunchedEffect(Unit) {
        ctx.setMood(
            when (step.mode) {
                AskMode.Forgot -> Mood.Puzzled
                AskMode.Warmup -> Mood.Sleepy
                AskMode.Together -> Mood.Happy
                AskMode.Normal -> Mood.Normal
            }
        )
        val intro = when (step.mode) {
            AskMode.Together -> s.together(step.item.name(language))
            AskMode.Forgot -> s.forgot(step.item.name(language))
            else -> null
        }
        if (isDebugBuild) debugLog("StoryTest", "ask ${step.item.id} answer=${quest.answer} of ${quest.choices.size}")
        ctx.setPrompt(quest.ask)
        if (intro != null && step.item.kind != Kind.Math) speaker.sayAndWait(intro)
        speaker.say(quest.ask)
    }

    fun pick(i: Int) {
        if (solved || i in wrong) return
        if (i == quest.answer) {
            solved = true
            val firstTry = wrong.isEmpty()
            if (!together) story.record(step.item, firstTry)
            if (firstTry) progress.addStar()
            sfx.success()
            ctx.celebrate()
            ctx.setMood(Mood.Happy)
            // One right answer in three (the child's own, not the ones done together), Hupi cheers too.
            val cheer = if (!together && Random.nextInt(3) == 0) " " + s.hupiCheers.random() else ""
            speaker.say(quest.right(t.praise.random()) + cheer)
            scope.launch {
                // Counting answers ("one, two, … ten!") can be long: never cut them off.
                delay(1500)
                speaker.awaitQuiet(15_000)
                ctx.next()
            }
        } else {
            wrong += i
            ctx.struggled()
            sfx.wrong()
            ctx.setMood(Mood.Puzzled)
            speaker.say(quest.wrong(i))
            // Easy: the right tile glows after one mistake; otherwise after two.
            if (wrong.size >= level.pick(1, 2, 2)) hint = true
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) { QuestView(quest, wrong, solved, hint, ::pick) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            RoundButton("🔊", Color(0xFFFFB703), onClick = { speaker.say(quest.ask) }, size = 60.dp)
        }
    }
}

@Composable
internal fun TeachStep(step: Step.Teach, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val story = LocalStory.current
    val language = LocalLanguage.current
    val t = language.strings
    val s = language.story
    val scope = rememberCoroutineScope()
    val quest = remember { questFor(step.item, language, progress.difficulty, progress.difficulty.pick(2, 3, 3), Random.Default, step.firstLetter) }
    // Hupi guesses wrong about two times in three: catching him is the fun part.
    val hupiRight = remember { Random.nextFloat() < 0.35f }
    val guess = remember { if (hupiRight) quest.answer else quest.choices.indices.filter { it != quest.answer }.random() }
    var fixing by remember { mutableStateOf(false) }
    var caught by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val wrong = remember { mutableStateListOf<Int>() }
    var solved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (isDebugBuild) debugLog("StoryTest", "teach ${step.item.id} hupiRight=$hupiRight answer=${quest.answer}")
        ctx.setMood(Mood.Puzzled)
        speaker.sayAndWait(s.teachAsk(quest.names[guess]))
    }
    // Once Hupi was caught, what's asked is to show him the right one.
    LaunchedEffect(fixing) { ctx.setPrompt(if (fixing) quest.ask else s.teachAsk(quest.names[guess])) }

    fun finish(text: String) {
        busy = true
        scope.launch {
            ctx.setMood(Mood.Happy)
            speaker.sayAndWait(text)
            delay(400)
            ctx.next()
        }
    }

    fun judge(yes: Boolean) {
        if (busy || fixing) return
        when {
            yes && hupiRight -> {
                story.record(step.item, true); progress.addStar(); sfx.success(); ctx.celebrate()
                finish(s.teachYesRight)
            }
            !yes && !hupiRight -> {
                caught = true; sfx.success(); fixing = true; wrong += guess
                speaker.say(s.teachCaught)
            }
            yes -> {
                story.record(step.item, false); sfx.wrong(); fixing = true; wrong += guess
                speaker.say(s.teachMissedWrong(quest.names[guess]))
            }
            else -> {
                story.record(step.item, false); sfx.wrong()
                finish(s.teachMissedRight(quest.names[quest.answer]))
            }
        }
    }

    fun pick(i: Int) {
        if (solved || i in wrong) return
        if (i == quest.answer) {
            solved = true
            val firstTry = wrong.size <= 1
            if (caught) {
                story.record(step.item, firstTry)
                if (firstTry) progress.addStar()
            }
            sfx.success(); ctx.celebrate()
            finish(s.teachThanks(quest.names[quest.answer]))
        } else {
            wrong += i; ctx.struggled(); sfx.wrong()
            speaker.say(quest.wrong(i))
        }
    }

    if (fixing) {
        // [wrong] starts with Hupi's guess: Easy glows after one mistake of the child's, others after two.
        QuestView(quest, wrong, solved, hint = wrong.size >= 1 + progress.difficulty.pick(1, 2, 2), onPick = ::pick)
        return
    }
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        // The picture matters when the question is about it (sums, words, first letters).
        val showPrompt = step.item.kind == Kind.Math || step.item.kind == Kind.Word || step.firstLetter
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            if (showPrompt) Box(Modifier.heightIn(max = 280.dp).widthIn(max = 420.dp), contentAlignment = Alignment.Center) { quest.prompt(false) }
            Text("💭", fontSize = 56.sp)
            val c = quest.choices[guess]
            Box(Modifier.size(180.dp)) {
                ChoiceTile(text = c.text, color = c.color, right = false, faded = false, isAnswer = false, fontSize = c.fontSize, onPick = {})
            }
            Text("?", fontSize = 72.sp, fontWeight = FontWeight.Black, color = Color(0xFF8338EC))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
            RoundButton("👍", Color(0xFF95D5B2), onClick = { judge(true) }, size = 110.dp)
            RoundButton("👎", Color(0xFFFFADAD), onClick = { judge(false) }, size = 110.dp)
        }
        Text(" ", fontSize = 4.sp)
        RoundButton("🔊", Color(0xFFFFB703), onClick = { speaker.say(s.teachAsk(quest.names[guess])) }, size = 56.dp)
    }
}

