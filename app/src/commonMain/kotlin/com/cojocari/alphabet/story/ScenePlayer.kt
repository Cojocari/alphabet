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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.LinenBackground
import com.cojocari.alphabet.ui.components.stitchedBorder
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

/** Scene number used for the morning warm-up. */
const val WarmupScene = -1

/** Shared by the steps of a scene. */
internal class SceneContext(
    val next: () -> Unit,
    val setMood: (Mood) -> Unit,
    val celebrate: () -> Unit,
    /** Wrong answers so far in this scene; questions get fewer tiles after two. */
    val struggles: () -> Int,
    val struggled: () -> Unit,
    val player: AnimalSoundPlayer,
    val setStage: (Int) -> Unit,
    /** What the current step asks of the child; tapping Hupi (or his 🔊) says it again. */
    val setPrompt: (String) -> Unit,
)

/** The story waits at most this long for an animal friend's sound before going on. */
internal const val AnimalSoundInScene = 1800L

/**
 * Plays one scene of Hupi's Adventure (or the morning warm-up) step by step. Hupi stays at
 * the side and reacts; the chapter's scenery is behind. The level can be changed at the top
 * at any time: the scene then starts again at that level. [onExit] is told whether the scene
 * was finished.
 */
@Composable
fun StoryScene(scene: Int, onExit: (finished: Boolean) -> Unit, startStep: Int = 0, path: List<Int>? = null) {
    val language = LocalLanguage.current
    val progress = LocalProgress.current
    val story = LocalStory.current
    val speaker = LocalSpeaker.current
    val level = progress.difficulty
    val player = rememberAnimalSoundPlayer()
    DisposableEffect(Unit) { onDispose { player.stop() } }

    val access = remember(level) { GameAccess(level = level) }
    CompositionLocalProvider(
        LocalGameAccess provides access,
        LocalShowDifficulty provides true,
    ) {
        // Kept when the language changes: a tap on the flag doesn't send the child back to the start.
        var index by remember(level) { mutableIntStateOf(startStep) }
        key(language, level) {
            val steps = remember {
                if (scene == WarmupScene) buildWarmup(language, story)
                else buildScene(scene, language, level, story, progress.premium, path = path)
            }
            // The other language's scene may be shorter.
            remember { if (index > steps.lastIndex) index = steps.lastIndex }
            val stepScope = rememberCoroutineScope()
            var mood by remember { mutableStateOf(Mood.Normal) }
            var struggles by remember { mutableIntStateOf(0) }
            var celebrate by remember { mutableIntStateOf(0) }
            var stage by remember { mutableIntStateOf(story.stage) }
            // The current step's instruction, tagged with its step so an old one is never repeated.
            var prompt by remember { mutableStateOf(-1 to "") }

            LaunchedEffect(index) {
                if (index >= steps.size) {
                    when {
                        scene == WarmupScene -> story.finishWarmup()
                        path != null -> story.finishPathScene(scene)
                        else -> story.finishScene(scene)
                    }
                    onExit(true)
                }
            }

            val chapter = if (scene == WarmupScene) chapterOf(story.done.coerceAtMost(TotalScenes - 1)) else chapterOf(scene)
            Box(Modifier.fillMaxSize()) {
                // Sewn onto the same cream linen as the minigames.
                LinenBackground(Modifier.fillMaxSize()) {}
                Column(Modifier.fillMaxSize()) {
                    TopBar(onBack = { onExit(false) }) { StepDots(index, steps.size) }
                    val step = steps.getOrNull(index)
                    if (step != null) {
                        val current = index
                        val ctx = SceneContext(
                            // A new sticker won by this step is shown and said before the next step speaks.
                            next = {
                                stepScope.launch {
                                    speaker.awaitSticker(progress)
                                    if (index == current) index = current + 1
                                }
                            },
                            setMood = { mood = it },
                            celebrate = { celebrate++ },
                            struggles = { struggles },
                            struggled = { struggles++ },
                            player = player,
                            setStage = { stage = it },
                            setPrompt = { prompt = current to it },
                        )
                        // Each step gets a fresh state; the guard above ignores double "next".
                        key(index) {
                            StageLayout(
                                showHupi = step !is Step.Hatch && step !is Step.ShowOff && step !is Step.Diploma && !(step is Step.Reward && step.stage != null),
                                hupi = { HupiRepeat(stage, mood, ScarfColors[story.scarf], prompt.second.takeIf { prompt.first == current }) },
                            ) { StepContent(step, ctx, stage) }
                        }
                    }
                }
                Celebration(trigger = celebrate)
            }
        }
    }
}

@Composable
private fun StepDots(index: Int, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(if (i == index) 14.dp else 10.dp)
                    .clip(CircleShape)
                    .background(if (i < index) Color(0xFF43AA8B) else if (i == index) Color(0xFFFFB703) else Color.White),
            )
        }
    }
}

/** Hupi at the side (wide screens) or below (tall screens), the step's content in the rest. */
@Composable
private fun StageLayout(showHupi: Boolean, hupi: @Composable () -> Unit, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)) {
        val wide = maxWidth > maxHeight
        if (!showHupi) {
            content()
        } else if (wide) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.fillMaxHeight(0.6f).weight(0.28f), contentAlignment = Alignment.Center) { hupi() }
                Box(Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
                Box(Modifier.height(130.dp).fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    // Wider than Hupi, so his speaker badge sits beside him, never over his head.
                    Box(Modifier.height(130.dp).width(130.dp + 64.dp)) { hupi() }
                }
            }
        }
    }
}

/**
 * Hupi beside the step. When the step asks something ([prompt]), a 🔊 badge sits on his
 * shoulder and gently pulses: tapping Hupi or the badge says the instruction again, for a
 * child who didn't hear it.
 */
@Composable
private fun HupiRepeat(stage: Int, mood: Mood, scarf: Color, prompt: String?) {
    val speaker = LocalSpeaker.current
    val again = prompt?.takeIf { it.isNotBlank() }?.let { { speaker.say(it) } }
    val pulse by rememberInfiniteTransition(label = "again").animateFloat(1f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "a")
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        // Hupi and the badge each have their own column, side by side: the badge sits right
        // next to Hupi's head, never on it. Hupi's hop when tapped only moves him up, his "?"
        // stays inside his own square, and [gap] leaves room for the badge's 12% pulse.
        // The badge's column is kept even when there is no badge, so Hupi never changes size
        // or place between steps.
        val badge = (minOf(maxWidth, maxHeight) * 0.32f).coerceIn(48.dp, 84.dp)
        val gap = badge * 0.1f + 4.dp
        val hupiSide = minOf(maxHeight, maxWidth - badge - gap).coerceAtLeast(48.dp)
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(hupiSide)) {
                Hupi(stage, mood, Modifier.fillMaxSize(), scarf, onTap = again)
            }
            Spacer(Modifier.width(gap))
            Box(Modifier.padding(top = hupiSide * 0.12f).size(badge)) {
                if (again != null) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .scale(pulse)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(3.dp, Color(0xFFFFB703), CircleShape)
                            .bouncyClick { again() },
                        contentAlignment = Alignment.Center,
                    ) { com.cojocari.alphabet.ui.components.FeltPicture("🔊", badge * 0.62f) }
                }
            }
        }
    }
}

@Composable
private fun StepContent(step: Step, ctx: SceneContext, stage: Int) {
    when (step) {
        is Step.Narrate -> NarrateStep(step, ctx)
        Step.Hatch -> HatchStep(ctx)
        is Step.Meet -> MeetStep(step.item, ctx)
        is Step.Ask -> AskStep(step, ctx)
        is Step.Teach -> TeachStep(step, ctx)
        is Step.Catch -> CatchStep(step.item, ctx)
        is Step.Trace -> TraceStep(step.item, ctx)
        is Step.ShowOff -> ShowOffStep(step.items, ctx, stage)
        is Step.Magpie -> MagpieStep(step.item, ctx)
        is Step.Reward -> RewardStep(step, ctx)
        Step.Diploma -> DiplomaStep(ctx)
    }
}

// ---------------------------------------------------------------- steps

/** A cream felt speech bubble with stitched edges and the narration, so grown-ups can read along. */
@Composable
internal fun Bubble(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        fontSize = 22.sp,
        color = FeltColors.Ink,
        textAlign = TextAlign.Center,
        modifier = modifier
            .widthIn(max = 620.dp)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(FeltColors.Cream)
            .stitchedBorder(FeltColors.Ink.copy(alpha = 0.35f), corner = 28.dp, inset = 6.dp)
            .padding(horizontal = 28.dp, vertical = 20.dp),
    )
}

/** Big pulsing arrow to go on. */
@Composable
internal fun NextArrow(onClick: () -> Unit) {
    val feltSounds = com.cojocari.alphabet.audio.LocalFeltSounds.current
    val s by rememberInfiniteTransition(label = "next").animateFloat(1f, 1.15f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "s")
    RoundButton("➡️", Color(0xFF43AA8B), onClick = { feltSounds.stitchZip(); onClick() }, size = 80.dp, modifier = Modifier.scale(s))
}

