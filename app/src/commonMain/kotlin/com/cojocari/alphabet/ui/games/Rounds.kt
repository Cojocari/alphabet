package com.cojocari.alphabet.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.stitchedBorder
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.ScaleToFit
import com.cojocari.alphabet.data.ArtColors
import com.cojocari.alphabet.data.CountingThings
import com.cojocari.alphabet.data.Difficulty
import com.cojocari.alphabet.data.FunColors
import com.cojocari.alphabet.data.Shapes
import com.cojocari.alphabet.data.numberColor
import com.cojocari.alphabet.data.objects
import com.cojocari.alphabet.i18n.Language
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.shape_circle
import com.cojocari.alphabet.resources.shape_diamond
import com.cojocari.alphabet.resources.shape_heart
import com.cojocari.alphabet.resources.shape_square
import com.cojocari.alphabet.resources.shape_star
import com.cojocari.alphabet.resources.shape_triangle
import com.cojocari.alphabet.ui.theme.Ink
import org.jetbrains.compose.resources.painterResource
import kotlin.random.Random

/*
 * Question generators for the PickGame engine. Each one turns the chosen level
 * (Easy / Medium / Hard) into its own settings, so every round is freshly generated.
 */

/** Soft tile colours for picture answers, so the emoji stays readable. */
private val Pastels = listOf(
    Color(0xFFFFD6E0), Color(0xFFD7F2E3), Color(0xFFD6E8FF), Color(0xFFFFF1C1), Color(0xFFEBDDFF),
)

/** [n] different values from [pool] including [answer], shuffled; returns them and the answer's index. */
private fun <T> options(answer: T, pool: List<T>, n: Int, rnd: Random): Pair<List<T>, Int> {
    val list = (listOf(answer) + pool.filter { it != answer }.distinct().shuffled(rnd).take(n - 1)).shuffled(rnd)
    return list to list.indexOf(answer)
}

/** Easy: 2 choices, Medium: 3, Hard: 4. */
private fun choices(d: Difficulty) = d.pick(2, 3, 4)

/** Avoids asking the same thing twice in a row. */
private val lastAsked = mutableMapOf<String, Any?>()
private fun <T> fresh(game: String, pool: List<T>, rnd: Random): T {
    // Demos use their own fixed sequence, so they are the same every time.
    if (rnd !== Random.Default) return pool.random(rnd)
    val pick = pool.filter { it != lastAsked[game] }.ifEmpty { pool }.random(rnd)
    lastAsked[game] = pick
    return pick
}

// ---------------------------------------------------------------- Letters

fun firstLetterRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = language.alphabet.filterNot { it.inside }
    val target = fresh("first", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    return PickRound(
        ask = t.pictureAsk(target),
        choices = choices.map { Choice(it.char.toString(), it.color) },
        answer = answer,
        right = { t.pictureRight(it, target) },
        wrong = { t.pictureWrong(choices[it]) },
        learned = target.char,
    ) { solved ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FeltPicture(target.emoji, size = 170.dp, fallbackSize = 150.sp)
            // Easy shows the word straight away as a hint; otherwise only once solved.
            Text(
                if (solved || d == Difficulty.Easy) target.word else " ",
                fontSize = 44.sp, fontWeight = FontWeight.Black, color = target.color,
            )
        }
    }
}

// ---------------------------------------------------------------- Numbers

fun findNumberRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = d.pick((1..5).toList(), (0..10).toList(), (0..20).toList())
    val target = fresh("findNumber", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    return PickRound(
        ask = t.findNumber(target),
        choices = choices.map { Choice("$it", numberColor(it), if (it >= 10) 72.sp else 96.sp) },
        answer = answer,
        right = { t.rightNumber(it, target) },
        wrong = { t.wrongNumber(choices[it]) },
    ) { solved ->
        if (solved && target in 1..10) {
            Text(objects(CountingThings[target % CountingThings.size], target), fontSize = 54.sp, textAlign = TextAlign.Center, lineHeight = 66.sp)
        } else {
            Text(if (solved) "$target" else "👂", fontSize = 150.sp, fontWeight = FontWeight.Black, color = numberColor(target))
        }
    }
}

fun howManyRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = d.pick((1..3).toList(), (1..6).toList(), (1..10).toList())
    val target = fresh("howMany", pool, rnd)
    val thing = CountingThings.random(rnd)
    val (choices, answer) = options(target, d.pick((1..4).toList(), (1..7).toList(), (1..10).toList()), choices(d) + 1, rnd)
    return PickRound(
        ask = t.countAsk,
        choices = choices.map { Choice("$it", numberColor(it)) },
        answer = answer,
        right = { t.countRight(it, target) },
        wrong = { t.countWrong(choices[it]) },
    ) { _ -> CountingField(thing, target) }
}

// ---------------------------------------------------------------- Reading

/** Easy: words up to 3 letters, Medium: up to 4, Hard: all. */
private fun readingWords(language: Language, d: Difficulty) =
    language.words.filter { it.text.length <= d.pick(3, 4, 99) }.ifEmpty { language.words }

fun readPictureRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = readingWords(language, d)
    val target = fresh("read", pool, rnd)
    val (choices, answer) = options(target, language.words, choices(d), rnd)
    return PickRound(
        ask = t.readAsk,
        choices = choices.mapIndexed { i, w -> Choice(w.emoji, Pastels[i % Pastels.size], 80.sp) },
        answer = answer,
        right = { t.readRight(it, target.text) },
        wrong = { t.tryAgain },
    ) { solved ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Hard shows only small letters; easier levels show capitals too.
            if (d != Difficulty.Hard) {
                Text(target.text.uppercase(), fontSize = 76.sp, fontWeight = FontWeight.Black, color = Color(0xFF219EBC))
            }
            Text(target.text, fontSize = if (d == Difficulty.Hard) 76.sp else 52.sp, fontWeight = FontWeight.Bold, color = Ink)
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                if (solved) FeltPicture(target.emoji, size = 96.dp, fallbackSize = 80.sp)
            }
        }
    }
}

fun whichWordRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = readingWords(language, d)
    val target = fresh("whichWord", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    return PickRound(
        ask = t.whichWordAsk(target.text),
        choices = choices.mapIndexed { i, w ->
            val text = if (d == Difficulty.Hard) w.text else w.text.uppercase()
            Choice(text, FunColors[(i * 3) % FunColors.size], if (w.text.length > 4) 30.sp else 38.sp)
        },
        answer = answer,
        right = { t.whichWordRight(it, target.text) },
        wrong = { t.tryAgain },
    ) { _ -> FeltPicture(target.emoji, size = 180.dp, fallbackSize = 170.sp) }
}

// ---------------------------------------------------------------- Math

/** Biggest number in sums: Easy 5, Medium 10, Hard 20. */
private fun mathMax(d: Difficulty) = d.pick(5, 10, 20)

/** Wrong answers close to the right one, so children can't guess by size. */
private fun nearby(answer: Int, max: Int) = ((answer - 3)..(answer + 3)).filter { it in 0..max }

fun addRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val max = mathMax(d)
    val a = rnd.nextInt(1, max)
    val b = rnd.nextInt(1, max - a + 1)
    val thing = CountingThings.random(rnd)
    val (choices, answer) = options(a + b, nearby(a + b, max), choices(d) + 1, rnd)
    return PickRound(
        ask = t.addAsk(a, b),
        choices = choices.map { Choice("$it", numberColor(it), if (it >= 10) 72.sp else 88.sp) },
        answer = answer,
        right = { t.addRight(it, a, b) },
        wrong = { t.mathWrong },
    ) { solved -> Sum(thing, a, b, "+", if (solved) "${a + b}" else "?", crossed = false, showThings = a + b <= 10) }
}

fun subtractRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val max = mathMax(d)
    val a = rnd.nextInt(2, max + 1)
    val b = rnd.nextInt(1, a)
    val thing = CountingThings.random(rnd)
    val (choices, answer) = options(a - b, nearby(a - b, max), choices(d) + 1, rnd)
    return PickRound(
        ask = t.subAsk(a, b),
        choices = choices.map { Choice("$it", numberColor(it), if (it >= 10) 72.sp else 88.sp) },
        answer = answer,
        right = { t.subRight(it, a, b) },
        wrong = { t.mathWrong },
    ) { solved -> Sum(thing, a, b, "−", if (solved) "${a - b}" else "?", crossed = true, showThings = a <= 10) }
}

fun compareRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val max = d.pick(5, 9, 10)
    val x = rnd.nextInt(1, max + 1)
    // Hard: the two groups differ by only 1 or 2, so the child really has to count.
    val y = generateSequence {
        if (d == Difficulty.Hard) x + listOf(-2, -1, 1, 2).random(rnd) else rnd.nextInt(1, max + 1)
    }.first { it != x && it in 1..max }
    // Easy only asks "more"; other levels also ask "fewer".
    val askMore = d == Difficulty.Easy || rnd.nextBoolean()
    val thing = CountingThings.random(rnd)
    val answer = if ((x > y) == askMore) 0 else 1
    return PickRound(
        ask = if (askMore) t.compareMore else t.compareFewer,
        // Two big felt cards side by side, no board; the question is spoken.
        choices = listOf(
            Choice(objects(thing, x), Pastels[0], plain = true) { CompareGroup(thing, x, maxOf(x, y)) },
            Choice(objects(thing, y), Pastels[2], plain = true) { CompareGroup(thing, y, maxOf(x, y)) },
        ),
        answer = answer,
        right = { t.compareRight(it, askMore) },
        wrong = { t.compareWrong },
        noBoard = true,
    ) { solved ->
        // Once found: the two counts with the sign between them, "3 < 5".
        if (solved) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Symbol("$x", numberColor(x))
            Symbol(if (x > y) ">" else "<")
            Symbol("$y", numberColor(y))
        }
    }
}

/**
 * The sum in big numbers first ("2 + 3 = ?", "5 − 3 = ?") and the felt pictures centred below
 * it: for adding, the two groups side by side with a small "+" between them; for taking away,
 * all the things with the taken ones crossed out. With big numbers (Hard) the pictures are
 * left out and only digits are shown.
 */
@Composable
internal fun Sum(thing: String, a: Int, b: Int, sign: String, result: String, crossed: Boolean, showThings: Boolean) {
    // Grows into the big bubble on tablets, so the pictures are easy to count.
    ScaleToFit(maxGrow = 1.8f) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Symbol("$a", numberColor(a))
                Symbol(sign)
                Symbol("$b", numberColor(b))
                Symbol("=")
                Symbol(result, Color(0xFF43AA8B))
            }
            if (showThings) {
                if (crossed) {
                    TakeAwayGroup(thing, a, b, if (a > 5) 52.dp else 64.dp)
                } else {
                    val size = if (a + b > 6) 52.dp else 64.dp
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Group(thing, a, size)
                        Text("+", fontSize = 40.sp, fontWeight = FontWeight.Black, color = Ink)
                        Group(thing, b, size)
                    }
                }
            }
        }
    }
}

/** [n] felt pictures (system emoji only where there is no felt one), three per line. */
@Composable
private fun Group(thing: String, n: Int, size: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        (0 until n).chunked(3).forEach { line ->
            Row { line.forEach { _ -> Box(Modifier.size(size), contentAlignment = Alignment.Center) { FeltPicture(thing, size * 0.92f) } } }
        }
    }
}

/**
 * All [a] things, five per line, with the last [b] faded and crossed out where they stand,
 * so "3 − 1" shows three apples with one taken away (not a separate row of ❌ marks).
 */
@Composable
private fun TakeAwayGroup(thing: String, a: Int, b: Int, size: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        (0 until a).chunked(5).forEach { line ->
            Row {
                line.forEach { i ->
                    val taken = i >= a - b
                    Box(
                        Modifier
                            .size(size)
                            .drawWithContent {
                                drawContent()
                                if (taken) {
                                    val w = this.size.width
                                    val h = this.size.height
                                    val inset = minOf(w, h) * 0.12f
                                    val stroke = minOf(w, h) * 0.12f
                                    val red = Color(0xFFE63946)
                                    drawLine(red, Offset(inset, inset), Offset(w - inset, h - inset), stroke, StrokeCap.Round)
                                    drawLine(red, Offset(w - inset, inset), Offset(inset, h - inset), stroke, StrokeCap.Round)
                                }
                            }
                            .alpha(if (taken) 0.35f else 1f),
                        contentAlignment = Alignment.Center,
                    ) { FeltPicture(thing, size * 0.92f) }
                }
            }
        }
    }
}

/**
 * One side of Compare: a big cream felt card with the things in a neat grid, as large as
 * the card allows, so a child can count them.
 */
@Composable
private fun CompareGroup(thing: String, n: Int, most: Int) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .padding(4.dp)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(FeltColors.Cream)
            .stitchedBorder(FeltColors.Ink.copy(alpha = 0.3f), corner = 28.dp, inset = 7.dp)
            .padding(14.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Both cards use the grid of the bigger group, so the things are the same size on
        // both sides: no size hint, the child has to count.
        val cols = when {
            most <= 1 -> 1
            most <= 4 -> 2
            most <= 9 -> 3
            else -> 4
        }
        val rows = (most + cols - 1) / cols
        val cell = minOf(maxWidth / cols, maxHeight / rows)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            (0 until n).chunked(cols).forEach { line ->
                Row {
                    line.forEach { _ ->
                        Box(Modifier.size(cell), contentAlignment = Alignment.Center) { FeltPicture(thing, cell * 0.82f) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Symbol(text: String, color: Color = Ink) {
    Text(text, fontSize = 64.sp, fontWeight = FontWeight.Black, color = color)
}

// ---------------------------------------------------------------- Colours & shapes

fun colorRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    // Easy: the six main colours. Medium adds brown and black, Hard adds white.
    val pool = ArtColors.indices.toList().take(d.pick(6, 8, ArtColors.size))
    val target = fresh("color", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    return PickRound(
        ask = t.findColor(t.colorNames[target]),
        choices = choices.map { i -> Choice("", ArtColors[i].color, plain = true) { ColorChoiceForm(ArtColors[i].color, ArtColors[i].example) } },
        answer = answer,
        right = { t.rightColor(it, t.colorNames[target]) },
        wrong = { t.wrongColor(t.colorNames[choices[it]]) },
        noBoard = true,
    ) { solved ->
        if (solved) Box(Modifier.size(150.dp)) {
            ColorChoiceForm(ArtColors[target].color, ArtColors[target].example)
        } else Text(" ", fontSize = 160.sp)
    }
}

fun shapeRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = Shapes.indices.toList().take(d.pick(4, 5, Shapes.size))
    val target = fresh("shape", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    return PickRound(
        ask = t.shapeFind[target],
        choices = choices.map { s -> Choice(Shapes[s].glyph, FunColors[s % FunColors.size], 110.sp, plain = true) { ShapeChoiceForm(s) } },
        answer = answer,
        right = { "$it ${t.shapeIs[target]}" },
        wrong = { "${t.shapeIs[choices[it]]} ${t.tryAgainShort}" },
        noBoard = true,
    ) { solved -> if (solved) FeltPicture(Shapes[target].example, size = 170.dp, fallbackSize = 150.sp) else Text(" ", fontSize = 160.sp) }
}

// ---------------------------------------------------------------- Colour/shape choice forms

/**
 * Colours game choice: a real, saturated colour form (no palette icon, no square, no eyes)
 * with a felt animal or object of that colour in front, so the child chooses by colour.
 */
@Composable
internal fun ColorChoiceForm(color: Color, example: String) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
        // Colour dominates: the felt picture is small, in the middle.
        val pictureSize = (minOf(maxWidth, maxHeight) * 0.44f)
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val centre = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Color.Black.copy(alpha = 0.25f), r, centre + Offset(0f, r * 0.06f))
            // Solid, saturated, unmistakable real colour. No gradient,
            // no highlight, no flecks: nothing washes the colour out.
            drawCircle(color, r, centre)
            // Dark outline so every colour, white and yellow included,
            // stands out clearly on the cream linen.
            drawCircle(
                Color(0xFF4A3226), r * 0.985f, centre,
                style = Stroke(width = r * 0.05f),
            )
            // White stitched ring just inside the edge, felt style;
            // dark stitch on white and yellow so it is still seen.
            val stitch = if (color == Color.White || color == Color(0xFFFFC400)) Color(0xFF4A3226) else Color.White
            drawCircle(
                stitch, r * 0.86f, centre,
                style = Stroke(width = r * 0.045f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.12f, r * 0.09f))),
            )
        }
        FeltPicture(example, pictureSize)
    }
}

/**
 * Shapes game choice: the felt toy shape itself in its own felt colour, like Hupi and the
 * animals, not inside a square tile. The invisible tile around it stays the big tap target;
 * choices stay centred with no board.
 */
@Composable
internal fun ShapeChoiceForm(shape: Int) {
    val image = when (shape) {
        0 -> Res.drawable.shape_circle
        1 -> Res.drawable.shape_square
        2 -> Res.drawable.shape_triangle
        3 -> Res.drawable.shape_star
        4 -> Res.drawable.shape_heart
        else -> Res.drawable.shape_diamond
    }
    // Square area, so no toy is stretched by a wide tile.
    Box(Modifier.padding(10.dp).aspectRatio(1f), contentAlignment = Alignment.Center) {
        Image(painter = painterResource(image), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}
