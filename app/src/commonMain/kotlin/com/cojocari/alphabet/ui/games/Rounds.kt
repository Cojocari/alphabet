package com.cojocari.alphabet.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.cojocari.alphabet.ui.theme.Ink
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
            Text(if (solved) target.emoji else " ", fontSize = 80.sp)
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
    ) { _ -> Text(target.emoji, fontSize = 170.sp) }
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
        choices = listOf(
            Choice(objects(thing, x), Pastels[0], 26.sp),
            Choice(objects(thing, y), Pastels[2], 26.sp),
        ),
        answer = answer,
        right = { t.compareRight(it, askMore) },
        wrong = { t.compareWrong },
    ) { solved ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (askMore) "⬆️" else "⬇️", fontSize = 110.sp)
            Text(if (solved) "$x  ·  $y" else "⚖️", fontSize = 64.sp, fontWeight = FontWeight.Black, color = Ink)
        }
    }
}

/**
 * "🍎🍎 + 🍎 = ?" with the numbers under each group. Subtraction crosses out the taken
 * ones. With big numbers (Hard) the pictures are left out and only digits are shown.
 */
@Composable
internal fun Sum(thing: String, a: Int, b: Int, sign: String, result: String, crossed: Boolean, showThings: Boolean) {
    val emojiSize = if (a + b > 6) 34.sp else 46.sp
    ScaleToFit {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!showThings) {
                Symbol("$a", numberColor(a))
                Symbol(sign)
                Symbol("$b", numberColor(b))
            } else if (crossed) {
                TakeAwayGroup(thing, a, b, emojiSize)
                Symbol(sign)
                Symbol("$b", numberColor(b))
            } else {
                Group(objects(thing, a), a, emojiSize)
                Symbol(sign)
                Group(objects(thing, b), b, emojiSize)
            }
            Symbol("=")
            Symbol(result, Color(0xFF43AA8B))
        }
    }
}

@Composable
private fun Group(things: String, n: Int, size: TextUnit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(things, fontSize = size, textAlign = TextAlign.Center, lineHeight = size * 1.2f)
        Text("$n", fontSize = 56.sp, fontWeight = FontWeight.Black, color = numberColor(n))
    }
}

/**
 * All [a] things, five per line, with the last [b] faded and crossed out where they stand,
 * so "3 − 1" shows three apples with one taken away (not a separate row of ❌ marks).
 */
@Composable
private fun TakeAwayGroup(thing: String, a: Int, b: Int, size: TextUnit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        (0 until a).chunked(5).forEach { line ->
            Row {
                line.forEach { i ->
                    val taken = i >= a - b
                    Text(
                        thing,
                        fontSize = size,
                        lineHeight = size * 1.2f,
                        modifier = Modifier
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
                    )
                }
            }
        }
        Text("$a", fontSize = 56.sp, fontWeight = FontWeight.Black, color = numberColor(a))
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
    ) { solved -> Text(if (solved) ArtColors[target].example else " ", fontSize = 160.sp) }
}

fun shapeRound(language: Language, d: Difficulty, rnd: Random = Random.Default): PickRound {
    val t = language.strings
    val pool = Shapes.indices.toList().take(d.pick(4, 5, Shapes.size))
    val target = fresh("shape", pool, rnd)
    val (choices, answer) = options(target, pool, choices(d), rnd)
    // Different colours on each tile, so the child looks at the shape, not the colour.
    val tileColors = FunColors.shuffled(rnd)
    return PickRound(
        ask = t.shapeFind[target],
        choices = choices.mapIndexed { i, s -> Choice(Shapes[s].glyph, tileColors[i % tileColors.size], 110.sp, plain = true) { ShapeChoiceForm(s, tileColors[i % tileColors.size]) } },
        answer = answer,
        right = { "$it ${t.shapeIs[target]}" },
        wrong = { "${t.shapeIs[choices[it]]} ${t.tryAgainShort}" },
        noBoard = true,
    ) { solved -> Text(if (solved) Shapes[target].example else " ", fontSize = 160.sp, fontWeight = FontWeight.Black, color = Ink) }
}

// ---------------------------------------------------------------- Colour/shape choice forms

/**
 * Colours game choice: a real, saturated colour form (no palette icon, no square, no eyes)
 * with a felt animal or object of that colour in front, so the child chooses by colour.
 */
@Composable
private fun ColorChoiceForm(color: Color, example: String) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
        val pictureSize = (minOf(maxWidth, maxHeight) * 0.62f)
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val centre = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Color.Black.copy(alpha = 0.22f), r, centre + Offset(0f, r * 0.07f))
            // Felt-photo fill like Hupi and the animals: puffy radial
            // gradient, fibre flecks, soft highlight. Not flat vector.
            drawCircle(
                Brush.radialGradient(
                    listOf(lerp(color, Color.White, 0.38f), color, lerp(color, Color.Black, 0.20f)),
                    center = centre + Offset(-r * 0.35f, -r * 0.35f), radius = r * 1.7f,
                ), r, centre,
            )
            val fleck = Random(color.hashCode())
            repeat(90) {
                val a = fleck.nextFloat() * 6.283f
                val d = kotlin.math.sqrt(fleck.nextFloat()) * r * 0.92f
                drawCircle(
                    if (fleck.nextBoolean()) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                    r * 0.018f, centre + Offset(kotlin.math.cos(a) * d, kotlin.math.sin(a) * d),
                )
            }
            drawOval(Color.White.copy(alpha = 0.28f), centre + Offset(-r * 0.55f, -r * 0.72f), androidx.compose.ui.geometry.Size(r * 0.75f, r * 0.42f))
            // Stitched outline, same style as the felt tiles; dark stitch on white so it is seen.
            val stitch = if (color == Color.White) Color(0xFF9E9E9E) else Color.White
            drawCircle(
                stitch, r * 0.88f, centre,
                style = Stroke(width = r * 0.045f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.12f, r * 0.09f))),
            )
        }
        FeltPicture(example, pictureSize)
    }
}

/**
 * Shapes game choice: just the crochet form itself in a real colour, scalloped yarn-loop edge,
 * shadow, not inside a square tile. The invisible tile around it stays the big tap target.
 */
@Composable
private fun ShapeChoiceForm(shape: Int, color: Color) {
    // Square drawing area, so the square is a real square and no shape is stretched by a wide tile.
    Canvas(Modifier.padding(10.dp).aspectRatio(1f)) {
        val w = size.width
        val h = size.height
        val stitch = Stroke(
            width = size.minDimension * 0.03f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(size.minDimension * 0.07f, size.minDimension * 0.05f)),
        )
        fun path(scale: Float, dy: Float = 0f): Path {
            val cx = w / 2f
            val cy = h / 2f + dy
            val rx = w / 2f * scale
            val ry = h / 2f * scale
            return Path().apply {
                when (shape) {
                    2 -> { moveTo(cx, cy - ry); lineTo(cx + rx, cy + ry); lineTo(cx - rx, cy + ry); close() }
                    3 -> {
                        for (i in 0 until 10) {
                            val rad = if (i % 2 == 0) 1f else 0.45f
                            val a = -kotlin.math.PI / 2 + i * kotlin.math.PI / 5
                            val x = cx + (kotlin.math.cos(a) * rx * rad).toFloat()
                            val y = cy + (kotlin.math.sin(a) * ry * rad).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    4 -> {
                        moveTo(cx, cy + ry * 0.85f)
                        cubicTo(cx - rx * 1.2f, cy - ry * 0.1f, cx - rx * 0.55f, cy - ry, cx, cy - ry * 0.35f)
                        cubicTo(cx + rx * 0.55f, cy - ry, cx + rx * 1.2f, cy - ry * 0.1f, cx, cy + ry * 0.85f)
                        close()
                    }
                    5 -> { moveTo(cx, cy - ry); lineTo(cx + rx, cy); lineTo(cx, cy + ry); lineTo(cx - rx, cy); close() }
                    else -> { moveTo(cx - rx, cy - ry); lineTo(cx + rx, cy - ry); lineTo(cx + rx, cy + ry); lineTo(cx - rx, cy + ry); close() }
                }
            }
        }
        // Crochet style: scalloped yarn-loop edge, layered dashed stitch rings
        // inside, soft shadow. Circle uses the same path machinery (shape 0
        // falls through to the square path in path(), so build its oval here).
        val shadow = Color.Black.copy(alpha = 0.18f)
        val dy = size.minDimension * 0.03f
        val yarn = lerp(color, Color.Black, 0.22f)
        fun outline(scale: Float, dy2: Float = 0f): Path =
            if (shape == 0) Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(
                    Offset(w / 2f - w / 2f * scale, h / 2f + dy2 - h / 2f * scale),
                    androidx.compose.ui.geometry.Size(w * scale, h * scale),
                ))
            } else path(scale, dy2)
        drawPath(outline(0.96f, dy), shadow)
        // Yarn loops all around the edge.
        val edge = outline(0.94f)
        val measure = PathMeasure().apply { setPath(edge, false) }
        val loopR = size.minDimension * 0.038f
        val loops = (measure.length / (loopR * 1.55f)).toInt().coerceIn(14, 44)
        for (i in 0 until loops) {
            val pos = measure.getPosition(measure.length * i / loops)
            drawCircle(yarn, loopR, pos)
            drawCircle(Color.White.copy(alpha = 0.35f), loopR * 0.45f, pos + Offset(-loopR * 0.25f, -loopR * 0.25f))
        }
        // Felt-photo fill like Hupi and the animals: puffy gradient clipped
        // to the form, fibre flecks and a soft highlight, crochet edge kept.
        clipPath(outline(0.90f)) {
            drawRect(
                Brush.radialGradient(
                    listOf(lerp(color, Color.White, 0.38f), color, lerp(color, Color.Black, 0.20f)),
                    center = Offset(w * 0.32f, h * 0.28f), radius = size.minDimension * 0.95f,
                ),
            )
            val fleck = Random(shape * 31 + color.hashCode())
            repeat(110) {
                drawCircle(
                    if (fleck.nextBoolean()) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                    size.minDimension * 0.010f,
                    Offset(fleck.nextFloat() * w, fleck.nextFloat() * h),
                )
            }
            drawOval(Color.White.copy(alpha = 0.26f), Offset(w * 0.18f, h * 0.10f), androidx.compose.ui.geometry.Size(w * 0.42f, h * 0.24f))
        }
        drawPath(outline(0.74f), Color.White.copy(alpha = 0.9f), style = stitch)
        drawPath(outline(0.52f), Color.White.copy(alpha = 0.55f), style = stitch)
        drawCircle(Color.White.copy(alpha = 0.8f), size.minDimension * 0.035f, Offset(w / 2f, h / 2f))
    }
}
