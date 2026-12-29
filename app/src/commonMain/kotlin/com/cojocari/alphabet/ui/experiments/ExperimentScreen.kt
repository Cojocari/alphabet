package com.cojocari.alphabet.ui.experiments

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalFeltSounds
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.isCompactWidth

/** Backgrounds of the pictures: clear, light colours that the drawings stand out on. */
private val Skies = listOf(Color(0xFFD6F0FB), Color(0xFFFFEBC2), Color(0xFFE4F6D8), Color(0xFFFADFEB), Color(0xFFE6E2FB))
private val Exp.sky get() = Skies[ordinal % Skies.size]
private val Purple = Color(0xFF6A43E0)
private val Amber = Color(0xFFFFE9B8)
private val AmberEdge = Color(0xFFE59A1C)

/** One second of an action is one second of the drawing; a step takes this long, then waits. */
private const val StepMillis = 5200

private fun DrawScope.drawExperiment(e: Exp, step: Int, p: Float, t: Float, last: Int) {
    drawRect(e.sky)
    val s = size.minDimension / 1000f
    withTransform({
        translate((size.width - 1000f * s) / 2f, size.height - 1000f * s)
        scale(s, s, Offset.Zero)
    }) {
        drawCircle(lerp(e.sky, Color.White, 0.55f), 430f, Offset(500f, 470f))
        // The table runs the full width of the picture, however wide it is.
        drawRect(lerp(e.sky, Color(0xFFB98A5A), 0.42f), Offset(-3000f, 846f), Size(7000f, 400f))
        drawRect(lerp(e.sky, Color.White, 0.25f), Offset(-3000f, 846f), Size(7000f, 10f))
        Stage(this, step, p, t, last).scene(e)
    }
}

/** The world page: every experiment with a picture of what happens. */
@Composable
fun ExperimentsScreen(title: String, onBack: () -> Unit, onOpen: (Exp) -> Unit, onLocked: () -> Unit) {
    val language = LocalLanguage.current
    val premium = LocalProgress.current.premium
    Column(Modifier.fillMaxSize()) {
        TopBar(onBack) {
            Box(Modifier.shadow(4.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(Purple).padding(horizontal = 22.dp, vertical = 10.dp)) {
                Text(title, fontSize = if (isCompactWidth()) 23.sp else 30.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(if (isCompactWidth()) 150.dp else 210.dp),
            state = rememberLazyGridState(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        ) {
            items(Exp.entries, key = { it.name }) { e ->
                val open = premium || e.isFree
                val text = e.text(language)
                val shape = RoundedCornerShape(26.dp)
                Column(
                    Modifier.shadow(6.dp, shape).clip(shape).background(Color.White).bouncyClick { if (open) onOpen(e) else onLocked() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().aspectRatio(1.12f)) {
                        Canvas(Modifier.fillMaxSize().clipToBounds()) { drawExperiment(e, text.steps.size, 0.8f, 2.3f, text.steps.size) }
                        if (!open) Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(40.dp).clip(RoundedCornerShape(20.dp)).background(Color.White),
                            contentAlignment = Alignment.Center,
                        ) { Text("🔒", fontSize = 20.sp) }
                    }
                    Box(Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                        Text(text.title, fontSize = 18.sp, lineHeight = 21.sp, fontWeight = FontWeight.Black, color = Navy, textAlign = TextAlign.Center, maxLines = 2)
                    }
                }
            }
            item { Spacer(Modifier.height(10.dp)) }
        }
    }
}

/**
 * One experiment, page by page: what you need, each step with its moving picture, and "Wow!".
 * The warning stays on every page. Tapping the picture plays it again.
 */
@Composable
fun ExperimentScreen(e: Exp, onBack: () -> Unit, startPage: Int = 0) {
    val language = LocalLanguage.current
    val text = e.text(language)
    val words = language.expWords
    val sounds = LocalFeltSounds.current
    val last = text.steps.size
    // 0 is "You need", 1..last are the steps, last + 1 is "Wow!".
    var page by rememberSaveable(e) { mutableIntStateOf(startPage.coerceIn(0, last + 1)) }
    var replay by remember { mutableIntStateOf(0) }
    val go: (Int) -> Unit = { n -> if (n > last + 1) onBack() else { page = n; if (n == last + 1) sounds.success() } }

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack) {
            Text(text.title, fontSize = if (isCompactWidth()) 21.sp else 28.sp, fontWeight = FontWeight.Black, color = Navy, textAlign = TextAlign.End)
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp)) {
            val wide = maxWidth > maxHeight
            val picture: @Composable (Modifier) -> Unit = { m ->
                if (page == 0) NeedGrid(e, m) else MovingPicture(e, page - 1, last, replay, m) { replay++ }
            }
            val words2: @Composable (Modifier) -> Unit = { m -> Words(e, text, words, page, last, m) }
            if (wide) Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                picture(Modifier.weight(1.1f).fillMaxHeight()); words2(Modifier.weight(1f).fillMaxHeight())
            } else Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                picture(Modifier.fillMaxWidth().weight(if (page == 0) 2.4f else 1.15f)); words2(Modifier.fillMaxWidth().weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (page > 0) PageButton("⬅  " + words.back, Color.White, Navy, Modifier.weight(1f)) { go(page - 1) }
            PageButton(
                when (page) { 0 -> words.start + "  ➡"; last + 1 -> words.done + "  ✔"; else -> words.next + "  ➡" },
                Purple, Color.White, Modifier.weight(1.4f),
            ) { go(page + 1) }
        }
    }
}

@Composable
private fun PageButton(label: String, color: Color, ink: Color, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Box(modifier.heightIn(min = 62.dp).shadow(5.dp, shape).clip(shape).background(color).bouncyClick(onClick).padding(8.dp), contentAlignment = Alignment.Center) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Black, color = ink, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun MovingPicture(e: Exp, step: Int, last: Int, replay: Int, modifier: Modifier, onReplay: () -> Unit) {
    val action = remember(e, step, replay) { Animatable(0f) }
    LaunchedEffect(action) { action.animateTo(1f, tween(StepMillis, easing = LinearEasing)) }
    var clock by remember(e) { mutableFloatStateOf(0f) }
    LaunchedEffect(e) {
        var before = 0L
        while (true) withFrameNanos { now -> if (before != 0L) clock += (now - before) / 1_000_000_000f; before = now }
    }
    val shape = RoundedCornerShape(30.dp)
    Box(modifier.shadow(6.dp, shape).clip(shape).bouncyClick(onReplay)) {
        Canvas(Modifier.fillMaxSize().clipToBounds()) { drawExperiment(e, step, action.value, clock, last) }
        Box(Modifier.align(Alignment.BottomEnd).padding(10.dp).size(44.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
            Text("↻", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Purple)
        }
    }
}

/** Everything to fetch, each with its picture and name. */
@Composable
private fun NeedGrid(e: Exp, modifier: Modifier) {
    val language = LocalLanguage.current
    val shape = RoundedCornerShape(30.dp)
    BoxWithConstraints(modifier.shadow(6.dp, shape).clip(shape).background(e.sky).padding(10.dp)) {
        val columns = if (e.needs.size <= 4) 2 else 3
        val rows = (e.needs.size + columns - 1) / columns
        val cell = minOf(maxWidth / columns, (maxHeight - 40.dp) / rows)
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
            Text(language.expWords.need, Modifier.fillMaxWidth(), fontSize = 22.sp, fontWeight = FontWeight.Black, color = Purple, textAlign = TextAlign.Center)
            e.needs.toList().chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { n ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(Modifier.size((cell - 40.dp).coerceIn(40.dp, 200.dp))) {
                                val s = size.minDimension / 300f
                                withTransform({ translate(size.width / 2, size.height / 2); scale(s, s, Offset.Zero) }) { Stage(this, 0, 1f, 0f, 9).need(n) }
                            }
                            Text(n.text(language), fontSize = 15.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold, color = Navy, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Words(e: Exp, text: ExpText, words: ExpWords, page: Int, last: Int, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val big = if (isCompactWidth()) 22.sp else 29.sp
    val small = if (isCompactWidth()) 17.sp else 21.sp
    val scroll = remember(page) { androidx.compose.foundation.ScrollState(0) }
    Column(modifier.verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (page > 0) Column(Modifier.fillMaxWidth().clip(shape).background(Color.White).padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val head = if (page > last) words.wow else words.step(page, last)
            Text(head, fontSize = small, fontWeight = FontWeight.Black, color = Purple)
            when (page) {
                last + 1 -> {
                    Text(text.wow, fontSize = big, lineHeight = big * 1.25f, fontWeight = FontWeight.Black, color = Navy)
                    Text(words.why, fontSize = small, fontWeight = FontWeight.Black, color = Purple)
                    Text(text.why, fontSize = small, lineHeight = small * 1.35f, fontWeight = FontWeight.Bold, color = Navy)
                }
                else -> Text(text.steps[page - 1], fontSize = big, lineHeight = big * 1.28f, fontWeight = FontWeight.Black, color = Navy)
            }
        }
        Row(Modifier.fillMaxWidth().clip(shape).background(Amber).border(2.dp, AmberEdge, shape).padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text("⚠️", fontSize = small)
            Spacer(Modifier.width(10.dp))
            val rule = if (e.edible) words.adult else words.adult + " " + words.noTaste
            Text(rule + " " + text.care, fontSize = small * 0.92f, lineHeight = small * 1.2f, fontWeight = FontWeight.Bold, color = Color(0xFF5A3A00))
        }
        Spacer(Modifier.height(4.dp))
    }
}
