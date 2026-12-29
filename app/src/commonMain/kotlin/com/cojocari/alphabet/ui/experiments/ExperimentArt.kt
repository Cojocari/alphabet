package com.cojocari.alphabet.ui.experiments

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.cojocari.alphabet.ui.components.FeltColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The cool dark that edges and shadows lean to. */
internal val Navy = Color(0xFF22304F)

/** Colours of the things in the experiments. */
internal object Fx {
    val water = Color(0xFF8CCDE8)
    val blue = Color(0xFF2F86C9)
    val oil = Color(0xFFF5C633)
    val red = Color(0xFFD93A3A)
    val green = Color(0xFF4BAA5B)
    val yellow = Color(0xFFF7CC3B)
    val purple = Color(0xFF8A56B0)
    val orange = Color(0xFFF08A2C)
    val pink = Color(0xFFE96C9B)
    val honey = Color(0xFFD98A1F)
    val white = Color(0xFFFDF9F0)
    val milk = Color(0xFFFFFDF7)
    val plate = Color(0xFFF3EDE2)
    val glass = Color(0xFFDDEFF4)
    val brown = Color(0xFF7C5236)
    val raisin = Color(0xFF5B3358)
    val rainbow = listOf(red, orange, yellow, green, blue, purple)
}

internal fun seg(x: Float, a: Float, b: Float): Float {
    val v = ((x - a) / (b - a)).coerceIn(0f, 1f)
    return v * v * (3 - 2 * v)
}
internal fun mix(a: Float, b: Float, q: Float) = a + (b - a) * q
internal fun hash(i: Int): Float { val v = sin(i * 127.1f + 311.7f) * 43758.547f; return v - kotlin.math.floor(v) }
internal fun wave(t: Float) = sin(t * 2f * PI.toFloat())

/** Everything is drawn in units: the stage is 1000 × 1000 and the table top is at y = [TABLE]. */
internal const val TABLE = 860f

/**
 * One moment of an experiment. [step] is the step being shown (equal to [last] on the "Wow!" page),
 * [p] how far its action has got (0..1) and [t] a running clock in seconds for bubbles and waves.
 */
internal class Stage(val d: DrawScope, val step: Int, val p: Float, val t: Float, val last: Int) {
    val wow get() = step >= last

    /** How far step [i]'s action is: done for earlier steps, not begun for later ones. */
    fun q(i: Int) = if (step > i) 1f else if (step == i) p else 0f

    // ---- shapes: a flat colour, a darker edge and a soft shade on the lower right ----

    fun shape(path: Path, c: Color, shadow: Float = 9f, alpha: Float = 1f) {
        val b = path.getBounds()
        if (shadow > 0f) d.translate(2f, shadow) { drawPath(path, Navy.copy(alpha = 0.13f * alpha)) }
        d.drawPath(path, c, alpha = alpha)
        val k = (minOf(b.width, b.height) * 0.10f).coerceAtMost(16f)
        if (k > 2.5f) d.clipPath(path) {
            clipPath(Path().apply { addPath(path, Offset(-k, -k)) }, ClipOp.Difference) { drawPath(path, lerp(c, Navy, 0.16f), alpha = alpha) }
        }
        d.drawPath(path, lerp(c, Navy, 0.42f), alpha = alpha, style = Stroke((minOf(b.width, b.height) * 0.06f).coerceIn(1.5f, 5f), join = StrokeJoin.Round))
    }

    fun rect(x: Float, y: Float, w: Float, h: Float, r: Float = 20f) =
        Path().apply { addRoundRect(RoundRect(Rect(Offset(x, y), Size(w, h)), CornerRadius(r, r))) }

    fun oval(cx: Float, cy: Float, rx: Float, ry: Float = rx) = Path().apply { addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry)) }

    fun poly(vararg xy: Float) = Path().apply {
        moveTo(xy[0], xy[1])
        for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
        close()
    }

    fun line(c: Color, w: Float, vararg xy: Float) {
        val path = Path().apply {
            moveTo(xy[0], xy[1])
            if (xy.size == 6) quadraticTo(xy[2], xy[3], xy[4], xy[5])
            else for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
        }
        d.drawPath(path, c, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    fun dot(x: Float, y: Float, r: Float, c: Color, a: Float = 1f) = d.drawCircle(c, r, Offset(x, y), alpha = a.coerceIn(0f, 1f))

    fun at(x: Float, y: Float, rot: Float = 0f, s: Float = 1f, block: () -> Unit) =
        d.withTransform({ translate(x, y); rotate(rot, Offset.Zero); scale(s, s, Offset.Zero) }) { block() }

    fun inside(path: Path, block: () -> Unit) = d.clipPath(path) { block() }

    /** Only what sticks out above height [y]; the rest is drawn by the glass it stands in. */
    fun above(y: Float, block: () -> Unit) = inside(rect(-1000f, -1000f, 3000f, 1000f + y, 0f), block)

    // ---- glasses, jars and what is in them ----

    fun glassPath(cx: Float, base: Float, w: Float, h: Float, taper: Float = 0.86f): Path {
        val b = w * taper / 2
        val r = 26f
        return Path().apply {
            moveTo(cx - w / 2, base - h)
            lineTo(cx - b, base - r)
            quadraticTo(cx - b, base, cx - b + r, base)
            lineTo(cx + b - r, base)
            quadraticTo(cx + b, base, cx + b, base - r)
            lineTo(cx + w / 2, base - h)
            close()
        }
    }

    /** A see-through glass; [content] is drawn inside it. */
    fun glass(path: Path, content: () -> Unit) {
        val b = path.getBounds()
        d.translate(4f, 10f) { drawPath(path, Navy.copy(alpha = 0.16f)) }
        d.drawPath(path, Fx.glass.copy(alpha = 0.75f))
        inside(path) { content() }
        d.drawPath(path, Color.White.copy(alpha = 0.12f))
        inside(path) {
            d.drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(b.left + b.width * 0.15f, b.top + b.height * 0.10f), Size(b.width * 0.07f, b.height * 0.62f), CornerRadius(20f, 20f))
        }
        d.drawPath(path, Color.White, style = Stroke(13f, join = StrokeJoin.Round))
        d.drawPath(path, Color(0xFF5F9DBB), style = Stroke(5f, join = StrokeJoin.Round))
    }

    /** A layer of liquid from [top] down to [bottom] (clip it to a glass); its surface moves gently. */
    fun liquid(cx: Float, w: Float, top: Float, bottom: Float, c: Color, a: Float = 1f, ripple: Float = 5f) {
        if (bottom - top < 1f) return
        val path = Path().apply {
            moveTo(cx - w, bottom + 4f)
            lineTo(cx - w, top)
            for (i in 0..12) lineTo(cx - w + w * 2 * i / 12f, top + sin(i * 1.1f + t * 3f) * ripple)
            lineTo(cx + w, bottom + 4f)
            close()
        }
        d.drawPath(path, c, alpha = a)
        
        d.drawPath(path, Color.White.copy(alpha = 0.35f * a), style = Stroke(5f))
    }

    /** Bubbles rising between [bottom] and [top]. */
    fun bubbles(n: Int, cx: Float, w: Float, bottom: Float, top: Float, r: Float = 9f, c: Color = Color.White, a: Float = 0.8f, speed: Float = 0.5f) {
        for (i in 0 until n) {
            val f = (hash(i) + t * speed * (0.6f + hash(i + 50) * 0.8f)) % 1f
            dot(cx + (hash(i + 9) - 0.5f) * w + sin(t * 3 + i) * 6f, mix(bottom, top, f), r * (0.5f + hash(i + 3) * 0.7f), c, a * (1 - f * f * f))
        }
    }

    // ---- things that pour ----

    /** A bottle with its mouth at (0, 0) and its body below; tilt it about its mouth. */
    fun bottle(c: Color, cap: Color, label: Color = FeltColors.Cream, drawLabel: () -> Unit = {}) {
        shape(rect(-26f, 0f, 52f, 70f, 12f), c)
        shape(Path().apply {
            moveTo(-28f, 60f); quadraticTo(-88f, 90f, -88f, 140f); lineTo(-88f, 300f); quadraticTo(-88f, 326f, -62f, 326f)
            lineTo(62f, 326f); quadraticTo(88f, 326f, 88f, 300f); lineTo(88f, 140f); quadraticTo(88f, 90f, 28f, 60f); close()
        }, c)
        shape(rect(-66f, 160f, 132f, 112f, 18f), label, shadow = 4f)
        drawLabel()
        shape(rect(-32f, -16f, 64f, 34f, 10f), cap, shadow = 3f)
    }

    /** Pours [content] from a [container] held up at the left of ([x], [y]) down to [surface]. */
    fun pour(q: Float, x: Float, y: Float, surface: Float, content: Color, wide: Float = 20f, container: () -> Unit) {
        if (q <= 0f || q >= 1f) return
        val come = seg(q, 0f, 0.18f) * (1 - seg(q, 0.86f, 1f))
        val tilt = mix(30f, 118f, seg(q, 0.08f, 0.24f) * (1 - seg(q, 0.80f, 0.92f)))
        val flow = seg(q, 0.22f, 0.28f)
        val stop = seg(q, 0.80f, 0.88f)
        if (flow > 0f && stop < 1f) {
            val path = Path().apply {
                val a = mix(y, surface, stop)
                val b = mix(y, surface, flow)
                moveTo(x - wide / 2, a); quadraticTo(x - wide / 2 + sin(t * 9) * 3, (a + b) / 2, x - wide / 2, b)
                lineTo(x + wide / 2, b); quadraticTo(x + wide / 2 + sin(t * 9) * 3, (a + b) / 2, x + wide / 2, a); close()
            }
            d.drawPath(path, content)
        }
        at(x - 6f - (1 - come) * 420f, y - (1 - come) * 160f, tilt, 0.92f) { container() }
    }

    fun level(q: Float) = seg(q, 0.26f, 0.86f)

    /** Grains (salt, pepper, glitter…) shaken from above onto [surface]. */
    fun sprinkle(q: Float, x: Float, y: Float, surface: Float, spread: Float, c: Color, n: Int = 26, r: Float = 6f, shaker: () -> Unit) {
        if (q <= 0f || q >= 1f) return
        val come = seg(q, 0f, 0.15f) * (1 - seg(q, 0.88f, 1f))
        for (i in 0 until n) {
            val f = (q - 0.2f - 0.5f * hash(i + 20)) / 0.18f
            if (f in 0f..1f) dot(x + (hash(i) - 0.5f) * mix(40f, spread, f), mix(y, surface, f * f), r * (0.7f + hash(i + 5) * 0.5f), c)
        }
        at(x + (1 - come) * 300f, y - (1 - come) * 260f + sin(q * 70) * 10f * come, 180f, 0.62f) { shaker() }
    }

    /** [n] drops fall one after the other from a little bottle at ([x], [y]). Returns how many have landed. */
    fun drops(q: Float, xs: List<Float>, y: Float, surface: Float, cs: List<Color>): Int {
        if (q <= 0f) return 0
        if (q >= 1f) return xs.size
        var landed = 0
        val each = 0.78f / xs.size
        val come = seg(q, 0f, 0.10f) * (1 - seg(q, 0.9f, 1f))
        var bx = xs.last()
        var bc = cs.last()
        for (i in xs.indices) {
            val k = (q - 0.10f - i * each) / each
            if (k in 0f..1f) { bx = mix(if (i == 0) xs[0] else xs[i - 1], xs[i], seg(k, 0f, 0.35f)); bc = cs[i % cs.size] }
            val f = (k - 0.4f) / 0.5f
            if (f >= 1f) landed++ else if (f > 0f) drop(xs[i], mix(y + 24f, surface, f * f), 17f, cs[i % cs.size])
        }
        at(bx, y - (1 - come) * 380f, 180f, 0.62f) { dye(bc) }
        return landed
    }

    fun drop(x: Float, y: Float, r: Float, c: Color) {
        val path = Path().apply {
            moveTo(x, y - r * 1.9f); quadraticTo(x + r * 1.1f, y - r * 0.4f, x + r, y + r * 0.2f)
            cubicTo(x + r, y + r * 1.3f, x - r, y + r * 1.3f, x - r, y + r * 0.2f)
            quadraticTo(x - r * 1.1f, y - r * 0.4f, x, y - r * 1.9f); close()
        }
        shape(path, c, shadow = 3f)
    }

    /** A heaped spoon with its bowl at (0, 0) and the handle to the right. */
    fun spoon(heap: Color?) {
        shape(rect(30f, -11f, 260f, 22f, 11f), Color(0xFFB9BDC4), shadow = 5f)
        shape(oval(0f, 0f, 62f, 30f), Color(0xFFCBCFD6), shadow = 5f)
        if (heap != null) shape(Path().apply { moveTo(-50f, -4f); quadraticTo(0f, -74f, 50f, -4f); quadraticTo(0f, 14f, -50f, -4f); close() }, heap, shadow = 0f)
    }

    /** A spoon comes in from the right, tips its powder at ([x], [y]) and leaves. */
    fun spoonful(q: Float, x: Float, y: Float, surface: Float, c: Color) {
        if (q <= 0f || q >= 1f) return
        val come = seg(q, 0f, 0.25f) * (1 - seg(q, 0.8f, 1f))
        val tip = seg(q, 0.32f, 0.5f)
        for (i in 0 until 30) {
            val f = (q - 0.38f - 0.22f * hash(i + 20)) / 0.16f
            if (f in 0f..1f) dot(x - 20f + (hash(i) - 0.5f) * 60f, mix(y, surface, f * f), 8f, c)
        }
        at(x + (1 - come) * 700f, y - (1 - come) * 80f, -48f * tip * (1 - seg(q, 0.7f, 0.85f))) { spoon(if (tip < 0.75f) c else null) }
    }

    /** A pointing felt mitten whose fingertip is at (0, 0). */
    fun mitten(tip: Color? = null) {
        shape(rect(-26f, 0f, 52f, 150f, 26f), Color(0xFFF2B48C))
        shape(rect(-46f, 110f, 150f, 130f, 50f), Color(0xFFF2B48C))
        shape(rect(-50f, 222f, 158f, 60f, 18f), FeltColors.Sky)
        if (tip != null) shape(oval(0f, 10f, 24f, 20f), tip, shadow = 0f)
    }

    // ---- packets and bottles ----

    fun water() = bottle(Fx.water, FeltColors.Sky) { drop(0f, 222f, 24f, Fx.blue) }
    fun warm() = bottle(Fx.water, FeltColors.Coral) { for (i in -1..1) line(FeltColors.Coral, 8f, i * 30f, 250f, i * 30f + 22f, 215f, i * 30f, 182f) }
    fun fizzy() = bottle(Color(0xFF7CC9A9), FeltColors.Mint) { for (i in 0..6) dot(-40f + hash(i) * 80f, 180f + hash(i + 4) * 72f, 8f, FeltColors.Mint) }
    fun oil() = bottle(Fx.oil, FeltColors.Mint) { drop(0f, 222f, 24f, Fx.oil) }
    fun vinegar() = bottle(Color(0xFFE7E2C4), FeltColors.Coral) { shape(oval(0f, 216f, 32f), Color(0xFF9CBF4B), shadow = 2f) }
    fun soap() = bottle(Color(0xFF63C08A), FeltColors.Orange) { for (i in 0..2) d.drawCircle(FeltColors.Sky, 13f + i * 4, Offset(-32f + i * 32f, 222f - i % 2 * 18f), style = Stroke(5f)) }
    fun honey() = bottle(Fx.honey, FeltColors.Sunshine) { shape(poly(0f, 184f, 32f, 200f, 32f, 234f, 0f, 250f, -32f, 234f, -32f, 200f), Fx.yellow, shadow = 2f) }
    fun dye(c: Color) = bottle(c, FeltColors.Cream) { drop(0f, 222f, 26f, c) }

    /** A shaker with its holes at (0, 0) and its body below. */
    fun shaker(c: Color, grain: Color) {
        shape(rect(-62f, 30f, 124f, 190f, 26f), c)
        shape(Path().apply { moveTo(-62f, 50f); quadraticTo(-58f, -8f, 0f, -8f); quadraticTo(58f, -8f, 62f, 50f); close() }, Color(0xFFB9BDC4), shadow = 4f)
        for (i in -1..1) dot(i * 22f, 14f, 6f, FeltColors.Ink)
        for (i in 0..8) dot(-36f + hash(i) * 72f, 100f + hash(i + 7) * 90f, 6f, grain)
    }
    fun salt() = shaker(FeltColors.Sky, Color.White)
    fun pepper() = shaker(FeltColors.Cream, FeltColors.Ink)
    fun glitter() = shaker(Fx.pink, Fx.yellow)

    fun candy(x: Float, y: Float, r: Float, c: Color) { shape(oval(x, y, r, r * 0.92f), c, shadow = 5f); d.drawOval(Color.White.copy(alpha = 0.45f), Offset(x - r * 0.5f, y - r * 0.6f), Size(r * 0.55f, r * 0.34f)) }

    fun raisin(x: Float, y: Float, r: Float, rot: Float) = at(x, y, rot) {
        shape(oval(0f, 0f, r, r * 0.68f), Fx.raisin, shadow = 3f)
        line(Color(0xFF8B5C86), 4f, -r * 0.5f, 0f, 0f, -r * 0.4f, r * 0.5f, 0f); line(Color(0xFF8B5C86), 3f, -r * 0.3f, r * 0.3f, 0f, r * 0.05f, r * 0.4f, r * 0.3f)
    }

    fun ice(x: Float, y: Float, s: Float, rot: Float = 0f) = at(x, y, rot) {
        shape(rect(-s / 2, -s / 2, s, s, s * 0.2f), Color(0xFFD3EEF8)); line(Color.White, s * 0.07f, -s * 0.24f, s * 0.02f, -s * 0.24f, -s * 0.24f, s * 0.02f, -s * 0.24f)
    }

    fun paperTowel(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
        shape(rect(-70f, -100f, 140f, 200f, 24f), Fx.white); shape(oval(0f, -100f, 70f, 26f), Fx.plate, shadow = 0f); shape(oval(0f, -100f, 24f, 10f), Fx.brown, shadow = 0f)
        shape(rect(60f, -96f, 74f, 190f, 6f), Fx.white, shadow = 5f)
    }

    fun butterfly(x: Float, y: Float, s: Float, c: Color, flap: Float = 1f, rot: Float = 0f) = at(x, y, rot, s) {
        for (k in listOf(-1f, 1f)) { shape(oval(k * 26f * flap, -14f, 27f * flap + 2f, 25f), c, shadow = 4f); shape(oval(k * 20f * flap, 20f, 19f * flap + 2f, 18f), lerp(c, Color.White, 0.3f), shadow = 4f) }
        shape(rect(-6f, -30f, 12f, 62f, 6f), FeltColors.Ink, shadow = 0f)
    }

    fun flower(x: Float, y: Float, r: Float, petal: Color, rot: Float = 0f) = at(x, y, rot) {
        for (i in 0 until 8) at(0f, 0f, i * 45f) { shape(oval(0f, -r * 0.62f, r * 0.27f, r * 0.42f), petal, shadow = 4f); line(lerp(petal, FeltColors.Ink, 0.18f), 4f, 0f, -r * 0.4f, 0f, -r * 0.82f) }
        shape(oval(0f, 0f, r * 0.32f), Fx.yellow, shadow = 4f)
    }

    fun leaf(x: Float, y: Float, l: Float, rot: Float) = at(x, y, rot) {
        shape(Path().apply { moveTo(0f, 0f); quadraticTo(l * 0.5f, -l * 0.42f, l, 0f); quadraticTo(l * 0.5f, l * 0.42f, 0f, 0f); close() }, Fx.green, shadow = 4f)
        line(Color(0xFF2F7F40), 4f, l * 0.08f, 0f, l * 0.85f, 0f)
    }

    fun bean(x: Float, y: Float, s: Float, rot: Float = 0f) = at(x, y, rot, s) {
        shape(Path().apply { moveTo(-60f, 0f); cubicTo(-64f, -52f, -20f, -48f, 0f, -34f); cubicTo(26f, -48f, 66f, -50f, 60f, 4f); cubicTo(54f, 56f, -54f, 56f, -60f, 0f); close() }, Color(0xFFB5533C)); dot(0f, -24f, 8f, Fx.white)
    }

    /** A plate seen from above, a little tilted. */
    fun plate(cx: Float, cy: Float, r: Float, c: Color = Fx.white) { shape(oval(cx, cy, r, r * 0.86f), c, shadow = 16f); d.drawOval(FeltColors.LinenDark, Offset(cx - r * 0.8f, cy - r * 0.69f), Size(r * 1.6f, r * 1.38f), style = Stroke(4f)) }

    // ---- the pictures on "You need" (each in a 300 × 300 box around 0, 0) ----

    fun need(n: Need) {
        fun up(s: Float = 0.8f, b: () -> Unit) = at(0f, -128f, 0f, s, b)
        fun cup(x: Float, w: Float, h: Float) = glass(glassPath(x, 118f, w, h)) {}
        when (n) {
            Need.Glass -> cup(0f, 150f, 230f)
            Need.TwoGlasses -> { cup(-66f, 116f, 190f); cup(66f, 116f, 190f) }
            Need.ThreeGlasses -> { cup(-94f, 88f, 160f); cup(0f, 88f, 160f); cup(94f, 88f, 160f) }
            Need.Cup -> cup(0f, 130f, 130f)
            Need.Jar -> { glass(glassPath(0f, 124f, 180f, 210f, 1f)) {}; shape(rect(-84f, -122f, 168f, 44f, 14f), FeltColors.Coral) }
            Need.Plate -> plate(0f, 0f, 136f)
            Need.Bowl -> bowl(0f, 100f, 260f, 150f) {}
            Need.Bottle -> at(0f, -128f, 0f, 0.8f) { clearBottle(0f, 320f, 170f, 320f, true) {} }
            Need.Water -> up { water() }
            Need.WarmWater -> up { warm() }
            Need.Fizzy -> up { fizzy() }
            Need.Oil -> up { oil() }
            Need.Vinegar -> up { vinegar() }
            Need.Soap -> up { soap() }
            Need.Honey -> up { honey() }
            Need.Dye -> { at(-62f, -70f, -6f, 0.56f) { dye(Fx.red) }; at(62f, -70f, 6f, 0.56f) { dye(Fx.blue) }; at(0f, -50f, 0f, 0.56f) { dye(Fx.yellow) } }
            Need.Salt -> at(0f, -108f) { salt() }
            Need.Pepper -> at(0f, -108f) { pepper() }
            Need.Glitter -> at(0f, -108f) { glitter() }
            Need.Soda -> { shape(rect(-84f, -112f, 168f, 230f, 18f), FeltColors.Orange); shape(rect(-56f, -50f, 112f, 96f, 16f), FeltColors.Cream, shadow = 3f); for (i in 0..11) dot(-36f + hash(i) * 72f, 8f + hash(i + 4) * 26f, 8f, Color(0xFFD9D2C4)) }
            Need.Milk -> milkCarton(0f, 0f, 1f)
            Need.Egg -> egg(0f, 0f, 100f)
            Need.Orange -> orange(0f, 0f, 112f)
            Need.Balloon -> balloon(0f, -30f, 96f, Fx.red)
            Need.Bud -> at(0f, 0f, 40f) { bud(Fx.white) }
            Need.Towel -> paperTowel(-24f, 10f, 1.05f)
            Need.Candy -> for (i in 0 until 7) { val a = i * 1.047f; candy(if (i == 6) 0f else cos(a) * 80f, if (i == 6) 0f else sin(a) * 74f, 40f, (Fx.rainbow + Fx.pink)[i]) }
            Need.Raisins -> for (i in 0 until 7) raisin(-84f + i % 3 * 84f + i / 3 * 14f, -60f + i / 3 * 60f, 42f, hash(i) * 90f - 45f)
            Need.Spoon -> at(-90f, 60f, -34f, 0.86f) { spoon(null) }
            Need.Foam -> { shape(rect(-60f, -60f, 120f, 180f, 22f), FeltColors.Sky); shape(rect(-60f, -4f, 120f, 56f, 6f), Fx.white, shadow = 0f); shape(rect(-34f, -100f, 68f, 46f, 12f), Fx.white); foam(70f, -96f, 0.42f) }
            Need.Dough -> { shape(oval(-44f, 40f, 82f, 70f), Fx.brown); shape(oval(58f, 52f, 66f, 58f), Fx.green); shape(oval(6f, -44f, 66f, 58f), Fx.orange) }
            Need.Paper -> at(0f, 0f, -5f) { shape(rect(-96f, -124f, 192f, 248f, 8f), Fx.white) }
            Need.Crayon -> at(0f, 0f, 38f) { crayon(0f, 120f) }
            Need.Paints -> { shape(rect(-130f, -72f, 260f, 150f, 26f), FeltColors.Ink); for (i in 0 until 6) shape(oval(-84f + i % 3 * 84f, -34f + i / 3 * 70f, 32f, 28f), Fx.rainbow[i], shadow = 0f) }
            Need.Flower -> { line(Fx.green, 14f, 0f, 0f, 10f, 70f, 0f, 134f); leaf(4f, 86f, 64f, -30f); flower(0f, -40f, 92f, Fx.white) }
            Need.Ice -> ice(0f, 0f, 190f, -8f)
            Need.Thread -> { d.drawPath(oval(0f, 0f, 84f, 74f), FeltColors.ScarfRed, style = Stroke(16f)); d.drawPath(oval(8f, 6f, 58f, 50f), FeltColors.Coral, style = Stroke(14f)); line(FeltColors.ScarfRed, 14f, 70f, 40f, 130f, 60f, 100f, 120f) }
            Need.Wool -> jumper(0f, 0f, 1f)
            Need.Bean -> bean(0f, 0f, 1.7f, -16f)
            else -> need2(n)
        }
    }

    fun bud(tip: Color) { shape(rect(-8f, -120f, 16f, 240f, 8f), Color(0xFFF1E3C6), shadow = 5f); shape(oval(0f, 122f, 24f, 36f), tip, shadow = 5f); shape(oval(0f, -122f, 24f, 36f), Fx.white, shadow = 5f) }

    /** A white crayon whose tip is at ([x], [y]), pointing down. */
    fun crayon(x: Float, y: Float) = at(x, y) {
        shape(poly(0f, 0f, 24f, -52f, -24f, -52f), Color.White, shadow = 5f); shape(rect(-32f, -240f, 64f, 192f, 10f), Color.White, shadow = 6f); shape(rect(-32f, -196f, 64f, 110f, 4f), Color(0xFFB9D9E8), shadow = 0f)
    }

    fun jumper(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
        shape(poly(-60f, -100f, -142f, -30f, -104f, 26f, -66f, -10f), FeltColors.Grape); shape(poly(60f, -100f, 142f, -30f, 104f, 26f, 66f, -10f), FeltColors.Grape)
        shape(rect(-76f, -108f, 152f, 226f, 26f), FeltColors.Grape); shape(oval(0f, -106f, 40f, 18f), FeltColors.Ink, shadow = 0f)
        for (i in 0..2) line(FeltColors.StitchCream, 7f, -56f, -30f + i * 40f, -28f, -10f + i * 40f, 0f, -30f + i * 40f, 28f, -10f + i * 40f, 56f, -30f + i * 40f)
    }

    fun foam(x: Float, y: Float, s: Float, a: Float = 1f) = at(x, y, 0f, s) {
        for ((bx, by, r) in FoamBlobs) shape(oval(bx, by, r, r * 0.86f), Color.White, shadow = 6f, alpha = a)
    }

    /** A see-through bowl seen from the side, its foot at y = [base]. */
    fun bowlPath(cx: Float, base: Float, w: Float, h: Float) = Path().apply {
        moveTo(cx - w / 2, base - h); cubicTo(cx - w * 0.48f, base - h * 0.2f, cx - w * 0.3f, base, cx - w * 0.2f, base)
        lineTo(cx + w * 0.2f, base); cubicTo(cx + w * 0.3f, base, cx + w * 0.48f, base - h * 0.2f, cx + w / 2, base - h); close()
    }

    fun bowl(cx: Float, base: Float, w: Float, h: Float, content: () -> Unit) = glass(bowlPath(cx, base, w, h), content)

    fun bottlePath(cx: Float, base: Float, w: Float, h: Float) = Path().apply {
        val n = w * 0.17f
        moveTo(cx - n, base - h); lineTo(cx - n, base - h * 0.80f); quadraticTo(cx - w / 2, base - h * 0.70f, cx - w / 2, base - h * 0.52f)
        lineTo(cx - w / 2, base - 26f); quadraticTo(cx - w / 2, base, cx - w / 2 + 26f, base); lineTo(cx + w / 2 - 26f, base); quadraticTo(cx + w / 2, base, cx + w / 2, base - 26f)
        lineTo(cx + w / 2, base - h * 0.52f); quadraticTo(cx + w / 2, base - h * 0.70f, cx + n, base - h * 0.80f); lineTo(cx + n, base - h); close()
    }

    fun clearBottle(cx: Float, base: Float, w: Float, h: Float, cap: Boolean, content: () -> Unit) {
        glass(bottlePath(cx, base, w, h), content)
        if (cap) shape(rect(cx - w * 0.23f, base - h - w * 0.14f, w * 0.46f, w * 0.28f, 10f), FeltColors.Coral, shadow = 5f)
    }

    companion object {
        private val FoamBlobs = listOf(Triple(-130f, 10f, 70f), Triple(130f, 10f, 70f), Triple(-60f, 24f, 84f), Triple(60f, 24f, 84f), Triple(-70f, -46f, 80f), Triple(74f, -44f, 76f), Triple(0f, -84f, 86f), Triple(0f, 10f, 84f))
    }
}
