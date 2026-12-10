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
import com.cojocari.alphabet.ui.components.stitchedBorder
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
// The second half of the scene steps (catch, trace, show, magpie, reward,
// diploma) plus the place backgrounds, split out of ScenePlayer.kt.
@Composable
internal fun CatchStep(item: Item, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val story = LocalStory.current
    val language = LocalLanguage.current
    val s = language.story
    val level = progress.difficulty
    val scope = rememberCoroutineScope()

    class Tile(val item: Item, val target: Boolean, val x: Float, val y: Float, val phase: Float, val speed: Float)
    val tiles = remember {
        val targets = level.pick(2, 3, 3)
        val others = item.lookalikes(language, level).shuffled().take(level.pick(3, 5, 6))
        val faces = (List(targets) { item to true } + others.map { it to false }).shuffled()
        // A loose grid so tiles don't overlap; each drifts gently.
        val cols = 4
        val cells = (0 until 12).shuffled().take(faces.size)
        faces.mapIndexed { k, (it, isTarget) ->
            val c = cells[k]
            Tile(it, isTarget, (c % cols + 0.5f) / cols, (c / cols + 0.5f) / 3f, Random.nextFloat() * 6.28f, 0.6f + Random.nextFloat() * 0.8f)
        }
    }
    val caught = remember { mutableStateListOf<Int>() }
    var mistakes by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    val kindLabel = when (item.kind) { Kind.Letter -> "letter"; Kind.Number -> "number"; else -> "color" }
    val ask = s.catchAsk(kindLabel, item.short(language))
    LaunchedEffect(Unit) {
        ctx.setPrompt(ask)
        ctx.setMood(Mood.Normal)
        speaker.say(ask)
    }
    val time by rememberInfiniteTransition(label = "drift").animateFloat(0f, 2f * PI.toFloat(), infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "t")

    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val tileSize = (minOf(maxWidth / 4, maxHeight / 3) * 0.8f).coerceAtMost(130.dp)
            tiles.forEachIndexed { i, tile ->
                if (i in caught) return@forEachIndexed
                val dx = sin(time * tile.speed + tile.phase) * 14f
                val dy = sin(time * tile.speed * 0.8f + tile.phase * 1.7f) * 12f
                Box(
                    Modifier
                        .offset(
                            x = maxWidth * tile.x - tileSize / 2 + dx.dp,
                            y = maxHeight * tile.y - tileSize / 2 + dy.dp,
                        )
                        .size(tileSize)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        // Cream felt bubble with a stitched edge, like the minigames' felt pieces.
                        .background(com.cojocari.alphabet.ui.components.FeltColors.Cream)
                        .stitchedBorder(com.cojocari.alphabet.ui.components.FeltColors.Ink.copy(alpha = 0.3f), corner = tileSize / 2, inset = 5.dp)
                        .bouncyClick {
                            if (done) return@bouncyClick
                            if (tile.target) {
                                caught += i
                                sfx.pop()
                                if (tiles.indices.filter { tiles[it].target }.all { it in caught }) {
                                    done = true
                                    story.record(item, mistakes == 0)
                                    if (mistakes == 0) progress.addStar()
                                    ctx.celebrate()
                                    ctx.setMood(Mood.Happy)
                                    scope.launch {
                                        speaker.sayAndWait(s.catchDone)
                                        delay(300)
                                        ctx.next()
                                    }
                                }
                            } else {
                                mistakes++
                                ctx.struggled()
                                sfx.wrong()
                                ctx.setMood(Mood.Puzzled)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) { CatchFace(tile.item, language, tileSize.value.toInt()) }
            }
        }
    }
}

@Composable
internal fun TraceStep(item: Item, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val language = LocalLanguage.current
    val t = language.strings
    val scope = rememberCoroutineScope()
    val letter = item.letter(language)
    val n = item.key.toIntOrNull() ?: 0
    val text = letter?.char?.toString() ?: "$n"
    val color = letter?.color ?: com.cojocari.alphabet.data.numberColor(n)
    val start = if (letter != null) t.drawStart(letter) else t.drawNumberStart(n)
    val done = if (letter != null) t.drawDone(letter) else t.drawNumberDone(n)
    val trace = remember { TraceState() }
    LaunchedEffect(Unit) {
        ctx.setPrompt(start)
        ctx.setMood(Mood.Normal)
        speaker.say(start)
    }
    Column(Modifier.fillMaxSize()) {
        TracePad(
            text = text,
            color = color,
            level = progress.difficulty,
            crayon = color,
            state = trace,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            sfx.fanfare()
            progress.addStar()
            ctx.celebrate()
            ctx.setMood(Mood.Happy)
            scope.launch {
                speaker.sayAndWait(done)
                delay(400)
                ctx.next()
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundButton("🧽", Color(0xFFFFD6E0), onClick = { trace.clear() }, size = 60.dp)
            com.cojocari.alphabet.ui.draw.StarMeter(trace.progress)
        }
    }
}

@Composable
internal fun ShowOffStep(items: List<Item>, ctx: SceneContext, stage: Int) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val language = LocalLanguage.current
    val story = LocalStory.current
    val s = language.story
    var shown by remember { mutableIntStateOf(-1) }
    var bow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(400)
        items.forEachIndexed { i, item ->
            shown = i
            sfx.pop()
            speaker.sayAndWait(item.short(language).ifEmpty { item.name(language) } + "!")
            delay(250)
        }
        bow = true
        sfx.fanfare()
        ctx.celebrate()
        speaker.sayAndWait(s.showApplause)
        delay(500)
        ctx.next()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth > maxHeight
        val hupiSize = minOf(maxWidth, maxHeight) * 0.55f
        val card = @Composable {
            AnimatedContent(
                targetState = shown,
                transitionSpec = { (scaleIn() + fadeIn()) togetherWith fadeOut() },
                label = "show",
            ) { i ->
                items.getOrNull(i)?.let { item ->
                    Box(
                        Modifier
                            .shadow(10.dp, RoundedCornerShape(36.dp))
                            .clip(RoundedCornerShape(36.dp))
                            .background(Color.White)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) { Box(Modifier.scale(0.75f)) { MeetCard(item, language) } }
                }
            }
        }
        val hupi = @Composable {
            Box(contentAlignment = Alignment.BottomCenter) {
                Text("🎉", fontSize = 60.sp, modifier = Modifier.alpha(if (bow) 1f else 0f))
                Hupi(stage, if (bow) Mood.Happy else Mood.Normal, Modifier.size(hupiSize), ScarfColors[story.scarf])
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                hupi()
                card()
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly) {
                card()
                hupi()
            }
        }
    }
}

/**
 * The magpie flies around in a loop with something shiny in her beak. Each tap makes her
 * squawk; after a few she drops it (one of today's things) and flies away.
 */
@Composable
internal fun MagpieStep(item: Item, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val language = LocalLanguage.current
    val level = LocalProgress.current.difficulty
    val s = language.story
    val needed = level.pick(2, 3, 4)
    var hits by remember { mutableIntStateOf(0) }
    val done = hits >= needed
    val shake = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // Where she was when she dropped it (fractions of the play area).
    var dropAt by remember { mutableStateOf(Offset(0.5f, 0.4f)) }

    LaunchedEffect(Unit) {
        ctx.setPrompt(s.magpieAppears)
        ctx.setMood(Mood.Surprised)
        speaker.say(s.magpieAppears)
    }
    LaunchedEffect(done) {
        if (!done) return@LaunchedEffect
        sfx.fanfare()
        ctx.celebrate()
        ctx.setMood(Mood.Happy)
        launch { leave.animateTo(1f, tween(1600)) }
        speaker.sayAndWait(s.magpieGone)
        delay(1800)
        ctx.next()
    }
    val time by rememberInfiniteTransition(label = "fly").animateFloat(
        0f, 2f * PI.toFloat(), infiniteRepeatable(tween(level.pick(16000, 12000, 9000), easing = LinearEasing)), label = "t",
    )
    val flap by rememberInfiniteTransition(label = "flap").animateFloat(0f, 1f, infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "f")

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val bird = (minOf(maxWidth, maxHeight) * 0.42f).coerceIn(120.dp, 230.dp)
        // A figure of eight across the play area.
        val fx = 0.5f + 0.34f * sin(time)
        val fy = 0.42f + 0.26f * sin(2 * time + 0.6f)
        val right = kotlin.math.cos(time) > 0
        if (!done) {
            Box(
                Modifier
                    .offset(x = maxWidth * fx - bird / 2, y = maxHeight * fy - bird / 2)
                    .size(bird)
                    .rotate(shake.value)
                    .bouncyClick {
                        if (hits >= needed) return@bouncyClick
                        dropAt = Offset(fx, fy)
                        hits++
                        sfx.pop()
                        if (hits < needed) speaker.say(s.magpieHits[(hits - 1) % s.magpieHits.size])
                        scope.launch { for (a in listOf(-18f, 18f, -10f, 10f, 0f)) shake.animateTo(a, tween(50)) }
                    },
            ) { Magpie(flap, Modifier.fillMaxSize().scale(scaleX = if (right) 1f else -1f, scaleY = 1f)) }
        } else {
            // She flies off to the top right without the shiny thing…
            Box(
                Modifier
                    .offset(
                        x = maxWidth * (dropAt.x + (1.2f - dropAt.x) * leave.value) - bird / 2,
                        y = maxHeight * (dropAt.y - (dropAt.y + 0.5f) * leave.value) - bird / 2,
                    )
                    .size(bird),
            ) { Magpie(flap, Modifier.fillMaxSize(), shiny = false) }
            // …and what she took lands in the middle.
            Box(
                Modifier
                    .offset(
                        x = maxWidth * (dropAt.x + (0.5f - dropAt.x) * leave.value) - 110.dp,
                        y = maxHeight * (dropAt.y + (0.5f - dropAt.y) * leave.value) - 110.dp,
                    )
                    .size(220.dp)
                    .scale(0.3f + 0.7f * leave.value)
                    .shadow(10.dp, RoundedCornerShape(36.dp))
                    .clip(RoundedCornerShape(36.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.scale(0.6f)) { MeetCard(item, language) } }
        }
        // How many taps are still needed: one feather each.
        Row(Modifier.align(Alignment.BottomCenter), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(needed) { i -> Text("🪶", fontSize = 36.sp, modifier = Modifier.alpha(if (i < hits) 1f else 0.25f)) }
        }
    }
}

/**
 * The end of a scene. A lesson: the friend says thank you and gives a treasure chest; the
 * child taps it open and the treasure goes to Hupi's house. A show: Hupi grows up and gets
 * his new thing while the chapter's friends dance around him.
 */
@Composable
internal fun RewardStep(step: Step.Reward, ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val language = LocalLanguage.current
    val story = LocalStory.current
    val level = LocalProgress.current.difficulty
    val s = language.story
    val friend = step.friend
    val treasure = step.treasure
    var grown by remember { mutableStateOf(false) }
    // 0 = thanks, 1 = the chest waits to be tapped, 2 = open.
    var phase by remember { mutableIntStateOf(0) }
    var taps by remember { mutableIntStateOf(0) }
    val tapsNeeded = level.pick(2, 3, 3)
    val shake = remember { Animatable(0f) }
    val lid = remember { Animatable(0f) }
    val rise = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val bounce by rememberInfiniteTransition(label = "dance").animateFloat(0f, 2f * PI.toFloat(), infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "b")

    LaunchedEffect(Unit) {
        ctx.setMood(Mood.Happy)
        if (friend != null) {
            delay(ctx.player.play(friend.key).coerceAtMost(AnimalSoundInScene) + 100)
            speaker.sayAndWait(s.friendThanks(s.friendName(friend)))
        }
        sfx.fanfare()
        ctx.celebrate()
        step.stage?.let {
            delay(600)
            grown = true
            ctx.setStage(it)
            ctx.celebrate()
            launch { repeat(3) { delay(900); ctx.celebrate() } }
            speaker.sayAndWait(s.gotItem(it))
            delay(1200)
        }
        if (treasure != null) {
            phase = 1
            ctx.setPrompt(s.chestAsk)
            speaker.say(s.chestAsk)
            return@LaunchedEffect
        }
        delay(600)
        ctx.next()
    }
    LaunchedEffect(phase) {
        if (phase != 2) return@LaunchedEffect
        sfx.fanfare()
        ctx.celebrate()
        lid.animateTo(1f, tween(450))
        rise.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 90f))
        speaker.sayAndWait(s.treasureFound)
        delay(2500)
        ctx.next()
    }

    fun tapChest() {
        if (phase != 1) return
        taps++
        sfx.pop()
        scope.launch { for (a in listOf(-8f, 8f, -5f, 5f, 0f)) shake.animateTo(a, tween(55)) }
        if (taps >= tapsNeeded) phase = 2
    }

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        if (friend != null) com.cojocari.alphabet.ui.components.FeltAnimalPicture(friend.key, friend.emoji, if (phase == 0) 150.dp else 80.dp, fallbackSize = if (phase == 0) 120.sp else 64.sp)
        val stage = step.stage
        if (stage != null) {
            Box(contentAlignment = Alignment.Center) {
                Hupi(if (grown) stage else stage - 1, Mood.Happy, Modifier.size(280.dp), ScarfColors[story.scarf])
                if (grown) Text("✨", fontSize = 70.sp, modifier = Modifier.align(Alignment.TopStart))
                if (grown) Text("✨", fontSize = 56.sp, modifier = Modifier.align(Alignment.BottomEnd))
            }
            // The chapter's friends dance for Hupi.
            if (grown) {
                com.cojocari.alphabet.ui.components.ScaleToFit {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 14.dp)) {
                        castOf(stage - 1).forEachIndexed { i, a ->
                            com.cojocari.alphabet.ui.components.FeltAnimalPicture(a.key, a.emoji, 56.dp, modifier = Modifier.offset(y = (-14 * kotlin.math.abs(sin(bounce + i * 0.8f))).dp), fallbackSize = 44.sp)
                        }
                    }
                }
            }
        }
        if (treasure != null && phase > 0) {
            BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val chest = (minOf(maxWidth, maxHeight) * 0.62f).coerceIn(150.dp, 300.dp)
                Box(Modifier.size(chest), contentAlignment = Alignment.Center) {
                    TreasureChest(lid.value, Modifier.fillMaxSize().rotate(shake.value).bouncyClick { tapChest() })
                    if (phase == 2) {
                        Text(
                            treasure,
                            fontSize = (chest.value * 0.42f).sp,
                            modifier = Modifier
                                .offset(y = -chest * 0.32f * rise.value)
                                .scale(0.2f + 0.9f * rise.value)
                                .rotate(360f * (1f - rise.value)),
                        )
                    }
                }
            }
            if (phase == 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(tapsNeeded) { i -> Text("👆", fontSize = 30.sp, modifier = Modifier.alpha(if (i < taps) 0.25f else 1f)) }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) { com.cojocari.alphabet.ui.components.FeltStar(Modifier.size(64.dp)) }
            }
        }
        if (treasure == null || phase == 2) NextArrow { speaker.stop(); ctx.next() } else Box(Modifier.size(80.dp))
    }
}

@Composable
internal fun DiplomaStep(ctx: SceneContext) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val language = LocalLanguage.current
    val story = LocalStory.current
    val s = language.story
    val text = s.diploma(progress.childName)
    LaunchedEffect(Unit) {
        sfx.fanfare()
        ctx.celebrate()
        // Recordings can't say the child's name: they say the version without it.
        speaker.sayAndWait(if (speaker.usesRecordings) s.diploma("") else text)
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .widthIn(max = 640.dp)
                .shadow(14.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3))))
                .border(6.dp, Color(0xFFFFB703), RoundedCornerShape(24.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("🎓 ${s.diplomaTitle} 🎓", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Color(0xFF8D5524))
            Hupi(7, Mood.Happy, Modifier.size(200.dp), ScarfColors[story.scarf])
            Text(text, fontSize = 24.sp, color = Ink, textAlign = TextAlign.Center)
            Text(com.cojocari.alphabet.platform.todayIsoDate(), fontSize = 16.sp, color = Ink.copy(alpha = 0.6f))
            NextArrow { speaker.stop(); ctx.next() }
        }
    }
}

// ---------------------------------------------------------------- scenery

private class Scenery(val sky: List<Color>, val ground: Color, val decor: List<String>)

private val Sceneries = listOf(
    Scenery(listOf(Color(0xFFBDE0FE), Color(0xFFE2F0CB)), Color(0xFF95D5B2), listOf("🌳", "🌲", "🍄", "🌼", "🌳")),
    Scenery(listOf(Color(0xFFCAF0F8), Color(0xFFFFF3B0)), Color(0xFFB7E4C7), listOf("🏡", "🌾", "🚜", "🌻", "🌾")),
    Scenery(listOf(Color(0xFFA9DEF9), Color(0xFFE4F9F5)), Color(0xFF8ED1FC), listOf("🌿", "🪨", "🐟", "🌿", "🌊")),
    Scenery(listOf(Color(0xFFFFE5D9), Color(0xFFFFF1E6)), Color(0xFFDDB892), listOf("📚", "🕯️", "📖", "🪑", "📚")),
    Scenery(listOf(Color(0xFFFFD6A5), Color(0xFFFDFFB6)), Color(0xFFE9C46A), listOf("🍎", "🧺", "🍐", "🍉", "🧺")),
    Scenery(listOf(Color(0xFFCDB4DB), Color(0xFFF1FAEE)), Color(0xFFFFFFFF), listOf("🏔️", "❄️", "🌲", "⛄", "❄️")),
    Scenery(listOf(Color(0xFFB9FBC0), Color(0xFFFBF8CC)), Color(0xFF90BE6D), listOf("🏫", "🎒", "✏️", "📏", "🎒")),
)

/** Soft sky, a rolling hill (or water, snow…) and a few faint props for each chapter's place. */
@Composable
fun PlaceBackground(chapter: Int) {
    val sc = Sceneries[chapter.coerceIn(0, Sceneries.lastIndex)]
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(sc.sky))
            drawOval(sc.ground.copy(alpha = 0.7f), topLeft = Offset(-size.width * 0.2f, size.height * 0.78f), size = Size(size.width * 1.4f, size.height * 0.5f))
            drawCircle(Color.White.copy(alpha = 0.5f), radius = size.minDimension * 0.07f, center = Offset(size.width * 0.12f, size.height * 0.12f))
            drawCircle(Color.White.copy(alpha = 0.4f), radius = size.minDimension * 0.05f, center = Offset(size.width * 0.2f, size.height * 0.1f))
        }
        val spots = listOf(0.05f to 0.82f, 0.25f to 0.9f, 0.5f to 0.86f, 0.75f to 0.9f, 0.93f to 0.8f)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            sc.decor.forEachIndexed { i, d ->
                val (x, y) = spots[i % spots.size]
                Text(d, fontSize = 44.sp, modifier = Modifier.offset(x = maxWidth * x - 22.dp, y = maxHeight * y - 30.dp).alpha(0.55f))
            }
        }
    }
}
