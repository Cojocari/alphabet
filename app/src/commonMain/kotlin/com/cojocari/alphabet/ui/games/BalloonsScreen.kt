package com.cojocari.alphabet.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.Celebration
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltStar
import com.cojocari.alphabet.ui.components.DemoEnd
import com.cojocari.alphabet.ui.components.DemoRounds
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.RepeatQuestionButton
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.stitchedRing
import com.cojocari.alphabet.ui.components.waitUntilSaid
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Something written on a balloon: a letter or a number. */
class BalloonItem(
    val text: String,
    val ask: String,
    val thatIs: String,
    val learned: Char? = null,
)

private val BalloonColors = listOf(
    FeltColors.Coral, FeltColors.Orange, FeltColors.Sunshine, FeltColors.Mint,
    FeltColors.Sky, FeltColors.Grape, FeltColors.Rose,
)

private class Balloon(
    val item: BalloonItem,
    val x: Float,
    val born: Long,
    val speed: Float, // screen heights per second
    val color: Color,
    val phase: Float,
) {
    var poppedAt by mutableStateOf<Long?>(null)
}

/** Pops needed to finish a round. */
private const val Goal = 5

/** Rounds (letters or numbers) a balloons demo plays before "ask a grown-up". */
private const val DemoBalloonRounds = 3

/**
 * Balloons float up the screen, each with a letter or number. The child pops the ones
 * that match the spoken target; five pops win a star.
 */
@Composable
fun BalloonsScreen(onHome: () -> Unit, items: List<BalloonItem>) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val language = LocalLanguage.current
    val t = language.strings

    val access = LocalGameAccess.current
    var demoOver by remember { mutableStateOf(false) }
    var target by remember(items) { mutableStateOf(items.random(access.random)) }
    var popped by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var resting by remember { mutableStateOf(false) }
    var now by remember { mutableLongStateOf(0L) }
    var celebrate by remember { mutableIntStateOf(0) }
    val balloons = remember { mutableStateListOf<Balloon>() }

    LaunchedEffect(round) {
        delay(300)
        speaker.say(target.ask)
    }

    // Animation loop: move time forward, release new balloons, drop old ones.
    LaunchedEffect(Unit) {
        var lastSpawn = 0L
        while (true) {
            withFrameMillis { ms ->
                now = ms
                if (!resting && ms - lastSpawn > 1000) {
                    lastSpawn = ms
                    val item = if (Random.nextFloat() < access.level.pick(0.55f, 0.4f, 0.28f)) target else items.filter { it != target }.random()
                    balloons += Balloon(
                        item = item,
                        x = Random.nextFloat() * 0.8f + 0.1f,
                        born = ms,
                        speed = access.level.pick(0.10f, 0.15f, 0.21f),
                        color = BalloonColors.random(),
                        phase = Random.nextFloat() * 6f,
                    )
                }
                balloons.removeAll { b ->
                    val gone = b.poppedAt?.let { ms - it > 400 } ?: false
                    gone || (ms - b.born) / 1000f * b.speed > 1.4f
                }
            }
        }
    }

    LaunchedEffect(popped) {
        if (popped >= Goal) {
            resting = true
            celebrate++
            sfx.fanfare()
            progress.addStar()
            target.learned?.let { progress.markLearned(language, it) }
            speaker.say(t.balloonsDone)
            speaker.waitUntilSaid(progress)
            // A demo is a few rounds of balloons.
            if (access.demo && round + 1 >= DemoBalloonRounds) {
                demoOver = true
                return@LaunchedEffect
            }
            balloons.clear()
            target = items.filter { it != target }.random(access.random)
            popped = 0
            resting = false
            round++
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onHome) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Target and how many are popped so far.
                    // Felt target badge: the letter or number to pop, stitched ring.
                    Box(
                        Modifier
                            .size(64.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(FeltColors.Coral)
                            .stitchedRing(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(target.text, fontSize = 34.sp, fontWeight = FontWeight.Black, color = FeltColors.Cream)
                    }
                    // Progress: five little felt balloons that fill with colour as they pop.
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(Goal) { i ->
                            val done = i < popped
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(width = 21.dp, height = 26.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (done) BalloonColors[i % BalloonColors.size] else FeltColors.Cream)
                                        .then(
                                            if (done) Modifier.stitchedRing()
                                            else Modifier.stitchedRing(color = FeltColors.LinenDark),
                                        ),
                                )
                                Box(
                                    Modifier
                                        .width(2.dp)
                                        .height(8.dp)
                                        .background(FeltColors.Ink.copy(alpha = if (done) 0.55f else 0.25f)),
                                )
                            }
                        }
                    }
                    RepeatQuestionButton(onClick = { speaker.say(target.ask) }, size = 64.dp)
                }
            }

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val w = maxWidth
                val h = maxHeight
                balloons.forEach { b ->
                  key(b) {
                    val pop = b.poppedAt
                    // The position is read while placing, not while composing: each frame only moves
                    // the balloons instead of rebuilding them all (that made the game lag).
                    Box(
                        modifier = Modifier.offset {
                            val age = (now - b.born) / 1000f
                            val y = 1.05f - age * b.speed
                            val sway = sin(age * 1.6f + b.phase) * 14f
                            IntOffset((w * b.x - 55.dp + sway.dp).roundToPx(), (h * y).roundToPx())
                        },
                    ) {
                        if (pop != null) {
                            // Felt pop: a burst of coloured felt dots around a felt star,
                            // in the same footprint the balloon had.
                            Box(
                                Modifier.size(width = 110.dp, height = 130.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(Modifier.size(110.dp)) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    repeat(8) { i ->
                                        val angle = i * (PI / 4.0)
                                        val inner = 30.dp.toPx()
                                        val outer = 48.dp.toPx()
                                        drawLine(
                                            color = b.color,
                                            start = Offset(
                                                c.x + (cos(angle) * inner).toFloat(),
                                                c.y + (sin(angle) * inner).toFloat(),
                                            ),
                                            end = Offset(
                                                c.x + (cos(angle) * outer).toFloat(),
                                                c.y + (sin(angle) * outer).toFloat(),
                                            ),
                                            strokeWidth = 7.dp.toPx(),
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                }
                                FeltStar(Modifier.size(64.dp))
                            }
                        } else {
                            BalloonView(b) {
                                if (resting) return@BalloonView
                                if (b.item == target) {
                                    b.poppedAt = now
                                    sfx.pop()
                                    popped++
                                    if (popped < Goal) speaker.say(t.num(popped))
                                } else {
                                    sfx.wrong()
                                    speaker.say(b.item.thatIs)
                                }
                            }
                        }
                    }
                  }
                }
            }
        }
        Celebration(trigger = celebrate)
        if (demoOver) DemoEnd(onBack = onHome)
    }
}

@Composable
private fun BalloonView(b: Balloon, onTap: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 110.dp, height = 130.dp)
                .shadow(6.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(b.color)
                .bouncyClick(onTap)
                .balloonStitch(),
            contentAlignment = Alignment.Center,
        ) {
            // A soft cream sheen, like light on felt, not glossy plastic.
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .offset(x = 24.dp, y = 18.dp)
                    .size(width = 18.dp, height = 28.dp)
                    .clip(RoundedCornerShape(50))
                    .background(FeltColors.Cream.copy(alpha = 0.4f))
            )
            Text(
                b.item.text,
                // Smaller than the balloon so letters/numbers sit comfortably inside it.
                // Ink on the sunshine balloon, cream on the rest, so it always reads.
                fontSize = if (b.item.text.length <= 1) 42.sp else 34.sp,
                fontWeight = FontWeight.Black,
                color = if (b.color == FeltColors.Sunshine) FeltColors.Ink else FeltColors.Cream,
                maxLines = 1,
                softWrap = false,
            )
        }
        // Felt knot under the balloon, then its string.
        Canvas(Modifier.size(width = 22.dp, height = 14.dp)) {
            val knot = Path().apply {
                moveTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(knot, b.color)
        }
        Box(Modifier.width(2.dp).height(42.dp).background(FeltColors.Ink.copy(alpha = 0.45f)))
    }
}

/** Dashed cream stitching following the balloon's oval edge, just inside it. */
private fun Modifier.balloonStitch(): Modifier = drawWithContent {
    drawContent()
    val inset = 8.dp.toPx()
    drawOval(
        color = FeltColors.StitchCream.copy(alpha = 0.9f),
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2f, size.height - inset * 2f),
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(13f, 9f), 0f),
        ),
    )
}
