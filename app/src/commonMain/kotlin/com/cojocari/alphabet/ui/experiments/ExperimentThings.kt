package com.cojocari.alphabet.ui.experiments

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Things from around the house that the scenes and the "You need" pictures share.

internal val Wood = Color(0xFFE3B778)
internal val Copper = Color(0xFFE08A4F)
internal val Steel = Color(0xFFB4BECB)
internal val Skin = Color(0xFFF6BE98)

internal fun sub(q: Float, a: Float, b: Float) = ((q - a) / (b - a)).coerceIn(0f, 1f)
internal fun rad(deg: Float) = deg * PI.toFloat() / 180f

internal fun Stage.egg(x: Float, y: Float, r: Float, c: Color = Color(0xFFF7DDBE), rot: Float = 0f, a: Float = 1f) = at(x, y, rot) {
    shape(Path().apply {
        moveTo(0f, -r * 1.25f); cubicTo(r * 0.75f, -r * 1.25f, r, -r * 0.2f, r, r * 0.2f)
        cubicTo(r, r * 1.3f, -r, r * 1.3f, -r, r * 0.2f); cubicTo(-r, -r * 0.2f, -r * 0.75f, -r * 1.25f, 0f, -r * 1.25f); close()
    }, c, alpha = a)
    d.drawOval(Color.White.copy(alpha = 0.55f * a), Offset(-r * 0.55f, -r * 0.75f), Size(r * 0.32f, r * 0.5f))
}

internal fun Stage.orange(x: Float, y: Float, r: Float) {
    shape(oval(x, y, r), Fx.orange)
    for (i in 0..13) dot(x + cos(i * 2.4f) * r * 0.2f * (i % 4 + 1), y + sin(i * 2.4f) * r * 0.2f * (i % 4 + 1), r * 0.03f, lerp(Fx.orange, Navy, 0.3f))
    leaf(x, y - r * 0.92f, r * 0.6f, -24f)
}

internal fun Stage.peeledOrange(x: Float, y: Float, r: Float) {
    shape(oval(x, y, r), Color(0xFFFFB45C))
    for (i in -2..2) line(Color(0xFFFFE3BE), r * 0.05f, x, y - r * 0.94f, x + i * r * 0.52f, y, x, y + r * 0.94f)
}

internal fun Stage.milkCarton(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
    shape(rect(-72f, -50f, 144f, 180f, 10f), Color.White)
    shape(poly(-72f, -50f, -44f, -106f, 44f, -106f, 72f, -50f), Fx.blue)
    shape(rect(-46f, -132f, 92f, 30f, 6f), Fx.blue)
    drop(0f, 48f, 34f, Fx.water)
}

/** A blown-up balloon whose middle is at ([x], [y]); its knot is at y + r * 1.3. */
internal fun Stage.balloon(x: Float, y: Float, r: Float, c: Color, rot: Float = 0f) = at(x, y, rot) {
    shape(poly(-r * 0.16f, r * 1.36f, 0f, r * 1.12f, r * 0.16f, r * 1.36f), c, shadow = 4f)
    shape(Path().apply {
        moveTo(0f, r * 1.2f); cubicTo(-r * 0.6f, r * 0.9f, -r, r * 0.35f, -r, -r * 0.1f); cubicTo(-r, -r * 1.35f, r, -r * 1.35f, r, -r * 0.1f)
        cubicTo(r, r * 0.35f, r * 0.6f, r * 0.9f, 0f, r * 1.2f); close()
    }, c)
    d.drawOval(Color.White.copy(alpha = 0.5f), Offset(-r * 0.6f, -r * 0.75f), Size(r * 0.3f, r * 0.55f))
}

internal fun Stage.coin(x: Float, y: Float, r: Float, c: Color = Fx.yellow, flat: Float = 1f) {
    shape(oval(x, y, r, r * flat), c, shadow = 5f)
    d.drawOval(lerp(c, Navy, 0.3f), Offset(x - r * 0.68f, y - r * 0.68f * flat), Size(r * 1.36f, r * 1.36f * flat), style = Stroke(r * 0.08f))
}

internal fun Stage.sun(x: Float, y: Float, r: Float) {
    for (i in 0 until 10) at(x, y, i * 36f + t * 8f) { shape(poly(-r * 0.2f, -r * 1.18f, 0f, -r * 1.6f, r * 0.2f, -r * 1.18f), Fx.yellow, shadow = 0f) }
    shape(oval(x, y, r), Fx.yellow, shadow = 0f)
    dot(x - r * 0.3f, y - r * 0.05f, r * 0.09f, Navy); dot(x + r * 0.3f, y - r * 0.05f, r * 0.09f, Navy)
    line(Navy, r * 0.07f, x - r * 0.28f, y + r * 0.25f, x, y + r * 0.5f, x + r * 0.28f, y + r * 0.25f)
}

/** Waiting: a clock whose hands spin with [q]. */
internal fun Stage.clock(x: Float, y: Float, r: Float, q: Float, turns: Float = 2f) {
    shape(oval(x, y, r), Color.White)
    d.drawCircle(FeltCoral, r * 0.94f, Offset(x, y), style = Stroke(r * 0.12f))
    for (i in 0 until 12) dot(x + sin(rad(i * 30f)) * r * 0.74f, y - cos(rad(i * 30f)) * r * 0.74f, r * 0.04f, Navy)
    val m = rad(q * turns * 360f); val h = rad(q * turns * 30f + 300f)
    line(Navy, r * 0.10f, x, y, x + sin(h) * r * 0.42f, y - cos(h) * r * 0.42f); line(Navy, r * 0.06f, x, y, x + sin(m) * r * 0.64f, y - cos(m) * r * 0.64f)
    dot(x, y, r * 0.08f, FeltCoral)
}
private val FeltCoral = Color(0xFFEF6A4C)

/** Waiting for a day: the sun goes down, the moon comes up, the sun comes back. */
internal fun Stage.dayAndNight(x: Float, y: Float, r: Float, q: Float, days: Float = 1f) {
    val f = (q * days) % 1f
    val night = seg(f, 0.25f, 0.45f) * (1 - seg(f, 0.7f, 0.9f))
    val sky = oval(x, y, r)
    shape(sky, lerp(Color(0xFFAEE3FA), Color(0xFF2E3A70), night))
    inside(sky) {
        at(x, y + r * 1.7f * night, 0f, 1f) { sun(0f, 0f, r * 0.42f) }
        if (night > 0.02f) {
            val my = y - r * 1.7f * (1 - night)
            shape(Path().apply { moveTo(x + r * 0.2f, my - r * 0.5f); cubicTo(x - r * 0.75f, my - r * 0.4f, x - r * 0.75f, my + r * 0.5f, x + r * 0.2f, my + r * 0.5f); cubicTo(x - r * 0.2f, my + r * 0.2f, x - r * 0.2f, my - r * 0.2f, x + r * 0.2f, my - r * 0.5f); close() }, Color(0xFFFFF0B8), shadow = 0f)
            for (i in 0..4) dot(x + r * (hash(i) * 0.5f + 0.2f), my + r * (hash(i + 5) - 0.5f), r * 0.04f, Color.White)
        }
    }
}

/** Little stars that pop up around ([x], [y]) when it works. */
internal fun Stage.sparkles(x: Float, y: Float, rx: Float, ry: Float, n: Int = 9) {
    for (i in 0 until n) {
        val f = (t * 0.45f + hash(i)) % 1f
        val s = sin(f * PI.toFloat()) * 24f
        val a = i * 2f * PI.toFloat() / n
        val cx = x + cos(a) * rx; val cy = y + sin(a) * ry
        d.drawPath(Path().apply { moveTo(cx, cy - s); quadraticTo(cx, cy, cx + s, cy); quadraticTo(cx, cy, cx, cy + s); quadraticTo(cx, cy, cx - s, cy); quadraticTo(cx, cy, cx, cy - s); close() }, if (i % 2 == 0) Fx.yellow else Color.White)
    }
}

/** Books lying flat, the pile standing on [base]. */
internal fun Stage.books(x: Float, base: Float, w: Float, n: Int) {
    for (i in 0 until n) {
        val y = base - (i + 1) * 58f; val c = listOf(Fx.red, Fx.blue, Fx.green, Fx.orange, Fx.purple)[i % 5]; val o = (hash(i + n) - 0.5f) * 20f
        shape(rect(x - w / 2 + o, y, w, 56f, 10f), c)
        shape(rect(x - w / 2 + 16f + o, y + 11f, w - 12f, 34f, 4f), Color(0xFFFFF8E8), shadow = 0f)
    }
}

/** An open hand seen from the back, fingers up, the middle of the palm at ([x], [y]). */
internal fun Stage.hand(x: Float, y: Float, s: Float, c: Color = Skin, rot: Float = 0f) = at(x, y, rot, s) {
    shape(rect(-46f, 70f, 92f, 200f, 20f), Fx.blue)
    for (i in 0..3) shape(rect(-66f + i * 34f, -128f + (if (i == 0 || i == 3) 26f else 0f), 32f, 130f, 16f), c)
    at(62f, 26f, 42f) { shape(rect(-16f, -84f, 34f, 110f, 17f), c) }
    shape(rect(-68f, -34f, 136f, 126f, 44f), c)
}

/** A child's head: skin, hair and a face; [open] opens the mouth. */
internal fun Stage.face(x: Float, y: Float, r: Float, hair: Color, open: Float = 0f) {
    shape(oval(x, y - r * 0.12f, r * 1.1f, r * 1.08f), hair)
    shape(oval(x, y + r * 0.1f, r * 0.94f, r * 0.9f), Skin, shadow = 0f)
    dot(x - r * 0.34f, y, r * 0.09f, Navy); dot(x + r * 0.34f, y, r * 0.09f, Navy)
    dot(x - r * 0.55f, y + r * 0.3f, r * 0.14f, Fx.pink, 0.5f); dot(x + r * 0.55f, y + r * 0.3f, r * 0.14f, Fx.pink, 0.5f)
    if (open > 0.05f) d.drawOval(Color(0xFF9C3040), Offset(x - r * 0.2f, y + r * 0.36f), Size(r * 0.4f, r * 0.42f * open + 4f))
    else line(Navy, r * 0.07f, x - r * 0.26f, y + r * 0.4f, x, y + r * 0.62f, x + r * 0.26f, y + r * 0.4f)
}

/** Sound waves going right (or left with [dir] = -1). */
internal fun Stage.waves(x: Float, y: Float, dir: Float, c: Color = Fx.orange, n: Int = 3) {
    for (i in 0 until n) {
        val f = (t * 0.9f + i / n.toFloat()) % 1f
        d.drawArc(c, if (dir > 0) -40f else 140f, 80f, false, Offset(x - 30f - f * 110f + dir * f * 60f, y - 30f - f * 110f), Size(60f + f * 220f, 60f + f * 220f), alpha = 1 - f, style = Stroke(11f, cap = StrokeCap.Round))
    }
}

internal fun Stage.lemon(x: Float, y: Float, r: Float, rot: Float = 0f) = at(x, y, rot) {
    shape(Path().apply { moveTo(-r * 1.3f, 0f); cubicTo(-r * 0.9f, -r * 0.2f, -r * 0.8f, -r * 0.9f, 0f, -r * 0.9f); cubicTo(r * 0.8f, -r * 0.9f, r * 0.9f, -r * 0.2f, r * 1.3f, 0f); cubicTo(r * 0.9f, r * 0.2f, r * 0.8f, r * 0.9f, 0f, r * 0.9f); cubicTo(-r * 0.8f, r * 0.9f, -r * 0.9f, r * 0.2f, -r * 1.3f, 0f); close() }, Fx.yellow)
}

/** Half a lemon, cut side down. */
internal fun Stage.halfLemon(x: Float, y: Float, r: Float) = at(x, y) {
    shape(Path().apply { moveTo(-r, 0f); cubicTo(-r, -r * 1.2f, r, -r * 1.2f, r, 0f); close() }, Fx.yellow)
    shape(oval(0f, 0f, r, r * 0.22f), Color(0xFFFFF3A8), shadow = 0f)
}

internal fun Stage.paperClip(x: Float, y: Float, s: Float, rot: Float = 0f) = at(x, y, rot, s) {
    for ((c, w) in listOf(Color(0xFF6E7B8D) to 13f, Color(0xFFDCE4EE) to 7f)) d.drawPath(Path().apply {
        moveTo(-14f, 34f); lineTo(-14f, -30f); cubicTo(-14f, -52f, 16f, -52f, 16f, -30f); lineTo(16f, 40f); cubicTo(16f, 72f, -32f, 72f, -32f, 40f); lineTo(-32f, -38f); cubicTo(-32f, -80f, 34f, -80f, 34f, -38f); lineTo(34f, 36f)
    }, c, style = Stroke(w, cap = StrokeCap.Round))
}

internal fun Stage.magnet(x: Float, y: Float, s: Float, rot: Float) = at(x, y, rot, s) {
    d.drawPath(Path().apply { moveTo(-52f, 80f); lineTo(-52f, 0f); cubicTo(-52f, -74f, 52f, -74f, 52f, 0f); lineTo(52f, 80f) }, lerp(Fx.red, Navy, 0.42f), style = Stroke(60f))
    d.drawPath(Path().apply { moveTo(-52f, 80f); lineTo(-52f, 0f); cubicTo(-52f, -74f, 52f, -74f, 52f, 0f); lineTo(52f, 80f) }, Fx.red, style = Stroke(50f))
    shape(rect(-78f, 70f, 52f, 44f, 4f), Color(0xFFE8EDF3), shadow = 0f); shape(rect(26f, 70f, 52f, 44f, 4f), Color(0xFFE8EDF3), shadow = 0f)
}

internal fun Stage.car(x: Float, y: Float, s: Float, rot: Float, roll: Float) = at(x, y, rot, s) {
    shape(Path().apply { moveTo(-54f, -62f); lineTo(-36f, -108f); lineTo(30f, -108f); lineTo(56f, -62f); close() }, Color(0xFFBFE6F7))
    shape(rect(-98f, -66f, 196f, 50f, 20f), Fx.red)
    for (k in listOf(-54f, 54f)) { shape(oval(k, -18f, 26f), Navy, shadow = 0f); at(k, -18f, roll) { shape(oval(0f, 0f, 12f), Color.White, shadow = 0f); line(Navy, 4f, -8f, 0f, 8f, 0f) } }
}

/** A teddy bear, the toy of these scenes. */
internal fun Stage.bear(x: Float, y: Float, s: Float, rot: Float = 0f) = at(x, y, rot, s) {
    val c = Color(0xFFC98B54)
    for (k in listOf(-1f, 1f)) { shape(oval(k * 38f, 98f, 24f, 28f), c); shape(oval(k * 58f, 38f, 20f, 30f), c); shape(oval(k * 36f, -64f, 20f), c) }
    shape(oval(0f, 48f, 52f, 56f), c); shape(oval(0f, 54f, 30f, 34f), Color(0xFFF2D3A8), shadow = 0f)
    shape(oval(0f, -28f, 54f, 48f), c); shape(oval(0f, -12f, 24f, 18f), Color(0xFFF2D3A8), shadow = 0f)
    dot(-20f, -36f, 6f, Navy); dot(20f, -36f, 6f, Navy); dot(0f, -18f, 7f, Navy)
}

internal fun Stage.scissors(x: Float, y: Float, s: Float, rot: Float, open: Float) = at(x, y, rot, s) {
    for (k in listOf(-1f, 1f)) at(0f, 0f, k * (6f + 16f * open)) {
        shape(poly(-9f, 10f, 9f, 10f, 3f, -130f), Steel, shadow = 3f)
        d.drawCircle(lerp(Fx.red, Navy, 0.42f), 28f, Offset(k * -14f, 66f), style = Stroke(20f)); d.drawCircle(Fx.red, 28f, Offset(k * -14f, 66f), style = Stroke(12f)); line(Fx.red, 14f, 0f, 6f, k * -6f, 40f)
    }
    dot(0f, 0f, 7f, Navy)
}

internal fun Stage.cone(x: Float, y: Float, s: Float, open: Float) = at(x, y, 0f, s) {
    val c = Color(0xFF9A6238)
    for (row in 0..6) {
        val w = listOf(24f, 48f, 66f, 78f, 80f, 70f, 48f)[row] * (0.85f + 0.4f * open); val yy = -100f + row * 32f
        for (k in listOf(-1f, 1f)) for (j in 0..1) at(k * w * (0.30f + 0.5f * j), yy, k * (18f + 52f * open) * (0.5f + 0.5f * j)) { shape(oval(0f, 0f, 24f, 30f + 10f * open), lerp(c, Color(0xFFD9A066), row / 9f + 0.1f * j), shadow = 3f) }
        shape(oval(0f, yy + 6f, 24f, 26f), lerp(c, Color(0xFFD9A066), row / 9f), shadow = 3f)
    }
}

internal fun Stage.appleSlice(x: Float, y: Float, s: Float, brown: Float) = at(x, y, 0f, s) {
    shape(Path().apply { moveTo(-120f, -30f); cubicTo(-110f, 100f, 110f, 100f, 120f, -30f); cubicTo(60f, 6f, -60f, 6f, -120f, -30f); close() }, Fx.red)
    shape(Path().apply { moveTo(-112f, -26f); cubicTo(-94f, 74f, 94f, 74f, 112f, -26f); cubicTo(60f, 6f, -60f, 6f, -112f, -26f); close() }, lerp(Color(0xFFFFF7DC), Color(0xFFB07A42), brown), shadow = 0f)
    dot(-14f, 24f, 7f, Fx.brown); dot(16f, 24f, 7f, Fx.brown)
}

internal fun Stage.glove(x: Float, y: Float, s: Float, rot: Float = 0f) = hand(x, y, s, Color(0xFFE8574F), rot)

internal fun Stage.bubble(x: Float, y: Float, r: Float) {
    dot(x, y, r, Color(0xFFBFEAFF), 0.45f)
    d.drawCircle(Color(0xFFE58FD0), r, Offset(x, y), alpha = 0.8f, style = Stroke(6f)); d.drawCircle(Color(0xFF66C6EE), r - 7f, Offset(x, y), alpha = 0.8f, style = Stroke(5f))
    d.drawOval(Color.White, Offset(x - r * 0.6f, y - r * 0.65f), Size(r * 0.35f, r * 0.24f), alpha = 0.9f)
}

/** The rest of the "You need" pictures (300 × 300, middle at 0, 0). */
internal fun Stage.need2(n: Need) {
    fun packet(c: Color, band: Color, mark: () -> Unit) { shape(rect(-84f, -112f, 168f, 230f, 16f), c); shape(rect(-84f, -112f, 168f, 40f, 12f), band, shadow = 0f); shape(oval(0f, 22f, 56f), Color.White, shadow = 0f); mark() }
    when (n) {
        Need.Napkin -> at(0f, 0f, 8f) { shape(rect(-104f, -104f, 208f, 208f, 6f), Color.White); line(Color(0xFFD5DEEA), 4f, -104f, 0f, 104f, 0f); line(Color(0xFFD5DEEA), 4f, 0f, -104f, 0f, 104f) }
        Need.Starch -> packet(Fx.yellow, Fx.green) { for (i in 0..9) dot(-30f + hash(i) * 60f, -6f + hash(i + 3) * 56f, 8f, Color(0xFFD9DFE8)) }
        Need.Sugar -> packet(Fx.pink, Color.White) { for (i in 0..5) shape(rect(-30f + i % 3 * 22f, 2f + i / 3 * 24f, 18f, 18f, 3f), Color(0xFFF3F6FA), shadow = 0f) }
        Need.Cream -> { shape(rect(-66f, -60f, 132f, 180f, 14f), Color.White); shape(poly(-66f, -60f, -30f, -116f, 30f, -116f, 66f, -60f), Fx.pink); foam(0f, 46f, 0.26f) }
        Need.Bread -> { shape(Path().apply { moveTo(-100f, 100f); lineTo(-100f, 0f); cubicTo(-150f, -120f, 150f, -120f, 100f, 0f); lineTo(100f, 100f); close() }, Color(0xFFD9964F)); shape(Path().apply { moveTo(-82f, 84f); lineTo(-82f, -4f); cubicTo(-120f, -96f, 120f, -96f, 82f, -4f); lineTo(82f, 84f); close() }, Color(0xFFFFE9C4), shadow = 0f) }
        Need.Straw -> at(0f, 0f, 30f) { shape(rect(-15f, -130f, 30f, 260f, 8f), Color.White); for (i in 0..5) shape(rect(-15f, -120f + i * 42f, 30f, 20f, 2f), Fx.red, shadow = 0f) }
        Need.Tape -> { d.drawCircle(lerp(Fx.yellow, Navy, 0.42f), 82f, Offset(0f, 0f), style = Stroke(56f)); d.drawCircle(Fx.yellow, 82f, Offset(0f, 0f), style = Stroke(46f)); shape(rect(60f, 64f, 90f, 40f, 3f), lerp(Fx.yellow, Color.White, 0.4f)) }
        Need.PaperCups -> { paperCup(-62f, 100f, 0.8f, Fx.red); paperCup(62f, 100f, 0.8f, Fx.blue) }
        Need.FiveGlasses -> for (i in 0..4) glass(glassPath(-112f + i * 56f, 80f, 50f, 130f)) {}
        Need.Books -> books(0f, 110f, 230f, 4)
        Need.Coins -> { coin(-50f, 30f, 62f); coin(56f, 44f, 56f, Copper); coin(6f, -52f, 60f, Steel) }
        Need.Foil -> { shape(rect(-120f, -40f, 240f, 84f, 36f), Steel); shape(poly(-110f, 20f, 112f, 20f, 128f, 116f, -96f, 116f), Color(0xFFDDE5EE)); line(Color.White, 6f, -70f, 50f, 60f, 90f) }
        Need.Card -> at(0f, 0f, -6f) { shape(rect(-110f, -86f, 220f, 172f, 8f), Color(0xFFF7B267)) }
        Need.DarkPaper -> at(0f, 0f, -5f) { shape(rect(-96f, -124f, 192f, 248f, 8f), Color(0xFF3B4470)) }
        Need.Tray -> { shape(rect(-136f, -84f, 272f, 168f, 34f), Fx.green); shape(rect(-112f, -62f, 224f, 124f, 22f), lerp(Fx.green, Color.White, 0.35f), shadow = 0f) }
        Need.Cabbage -> cabbage(0f, 0f, 1f)
        Need.Lemon -> lemon(0f, 0f, 90f, -20f)
        Need.Toy -> bear(0f, -10f, 1.05f)
        Need.Stick -> line(Fx.brown, 26f, -60f, 116f, 10f, 0f, 50f, -120f)
        Need.Pot -> pot(0f, 110f, 1f)
        Need.Stones -> { shape(oval(-56f, 40f, 66f, 48f), Steel); shape(oval(62f, 50f, 54f, 40f), Color(0xFFCBB9A4)); shape(oval(8f, -30f, 52f, 38f), Color(0xFF93A0B2)) }
        Need.Sun -> sun(0f, 0f, 80f)
        Need.Pencil -> at(0f, 0f, 35f) { pencil(0f, 110f, 200f) }
        Need.Sock -> sock(-10f, 0f, 1f)
        Need.Glove -> glove(0f, -8f, 0.86f)
        Need.Clip -> paperClip(0f, 0f, 1.5f, 24f)
        Need.Scissors -> scissors(0f, 22f, 1.1f, 20f, 0.8f)
        Need.Sticks -> for (i in 0..6) at(-84f + i * 28f, 0f, (i - 3) * 3f) { lolly(0f, 0f, 240f) }
        Need.Bands -> for ((i, c) in listOf(Fx.red, Fx.green, Fx.blue).withIndex()) d.drawOval(c, Offset(-104f + i * 44f, -70f + i * 22f), Size(120f, 96f), style = Stroke(13f))
        Need.Cap -> { shape(rect(-84f, -44f, 168f, 100f, 20f), Fx.blue); for (i in -3..3) line(lerp(Fx.blue, Navy, 0.3f), 6f, i * 22f, -24f, i * 22f, 40f) }
        Need.Pompom -> pompom(0f, 0f, 96f)
        Need.Car -> car(0f, 60f, 1.3f, 0f, 0f)
        Need.Board -> at(0f, 0f, -14f) { shape(rect(-138f, -36f, 276f, 72f, 10f), Wood); line(lerp(Wood, Navy, 0.25f), 5f, -110f, -6f, 0f, 6f, 110f, -8f) }
        Need.Cloth -> { shape(rect(-104f, -100f, 208f, 200f, 14f), Color(0xFF7FC4D9)); for (i in 0..2) line(Color.White, 12f, -84f, -56f + i * 26f, 84f, -56f + i * 26f) }
        Need.Comb -> comb(0f, -40f, 1f, 0f)
        Need.Tap -> tap(-20f, -40f, 0.8f)
        Need.Marker -> at(0f, 0f, 35f) { marker(0f, 120f) }
        Need.Apple -> { shape(Path().apply { moveTo(0f, -44f); cubicTo(-60f, -90f, -124f, -40f, -108f, 36f); cubicTo(-94f, 104f, -40f, 122f, 0f, 100f); cubicTo(40f, 122f, 94f, 104f, 108f, 36f); cubicTo(124f, -40f, 60f, -90f, 0f, -44f); close() }, Fx.red); d.drawOval(Color.White.copy(alpha = 0.4f), Offset(-76f, -36f), Size(26f, 50f)); line(Fx.brown, 13f, 0f, -44f, 4f, -80f, 18f, -108f); leaf(14f, -84f, 66f, -14f) }
        Need.Cones -> { cone(-62f, 10f, 0.78f, 1f); cone(66f, 20f, 0.78f, 1f) }
        Need.Magnet -> magnet(0f, 0f, 1.15f, 20f)
        Need.Filter -> { shape(oval(0f, 0f, 122f), Color(0xFFFFFDF6)); for (i in 0 until 24) line(Color(0xFFDCE3EC), 4f, cos(rad(i * 15f)) * 78f, sin(rad(i * 15f)) * 78f, cos(rad(i * 15f)) * 114f, sin(rad(i * 15f)) * 114f) }
        Need.Film -> { shape(rect(-130f, -50f, 260f, 74f, 12f), Fx.purple); shape(poly(-110f, 18f, 110f, 18f, 118f, 116f, -118f, 116f), Color(0xAAD9F1FB)); line(Color.White, 7f, -70f, 46f, -30f, 94f) }
        Need.Rice -> for (i in 0 until 14) at(-80f + hash(i) * 160f, -70f + hash(i + 30) * 140f, hash(i + 60) * 180f) { shape(oval(0f, 0f, 24f, 11f), Color(0xFFFFFDF4), shadow = 4f) }
        Need.Pan -> pan(-30f, 10f, 0.8f, 0f)
        else -> {}
    }
}

internal fun Stage.paperCup(x: Float, base: Float, s: Float, c: Color) = at(x, base, 0f, s) {
    shape(poly(-78f, -190f, 78f, -190f, 56f, 0f, -56f, 0f), c); shape(rect(-86f, -204f, 172f, 26f, 13f), Color.White, shadow = 3f); shape(oval(0f, -92f, 30f), Color.White, shadow = 0f)
}
internal fun Stage.cabbage(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
    shape(oval(0f, 0f, 118f, 108f), Fx.purple)
    for (k in listOf(-1f, 1f)) { line(Color(0xFFD9BCEB), 8f, k * 10f, 96f, k * 100f, 10f, k * 34f, -84f); line(Color(0xFFD9BCEB), 6f, k * 58f, 38f, k * 92f, 10f, k * 98f, -30f) }
    line(Color(0xFFF1E4F8), 14f, 0f, 104f, 0f, 0f, 0f, -70f)
}
internal fun Stage.pot(x: Float, base: Float, s: Float) = at(x, base, 0f, s) {
    shape(oval(0f, -168f, 96f, 22f), Color(0xFFF2D79B)); shape(poly(-92f, -160f, 92f, -160f, 66f, 0f, -66f, 0f), Copper); shape(rect(-106f, -176f, 212f, 44f, 12f), lerp(Copper, Color.White, 0.15f))
}
/** A pencil whose tip is at ([x], [y]), pointing down. */
internal fun Stage.pencil(x: Float, y: Float, l: Float) = at(x, y) {
    shape(poly(0f, 0f, 20f, -44f, -20f, -44f), Color(0xFFFFE3BE), shadow = 4f); shape(poly(0f, 0f, 7f, -16f, -7f, -16f), Navy, shadow = 0f)
    shape(rect(-20f, -l, 40f, l - 44f, 4f), Fx.yellow, shadow = 5f); shape(rect(-20f, -l - 22f, 40f, 30f, 8f), Fx.pink, shadow = 0f)
}
internal fun Stage.marker(x: Float, y: Float) = at(x, y) { shape(rect(-9f, -28f, 18f, 30f, 6f), Navy, shadow = 0f); shape(poly(-14f, -26f, 14f, -26f, 28f, -62f, -28f, -62f), Steel, shadow = 0f); shape(rect(-32f, -240f, 64f, 180f, 14f), Color(0xFF3A4055)); shape(rect(-32f, -190f, 64f, 60f, 2f), Color.White, shadow = 0f) }
internal fun Stage.sock(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
    shape(Path().apply { moveTo(-50f, -120f); lineTo(44f, -120f); lineTo(44f, 30f); quadraticTo(120f, 40f, 120f, 82f); quadraticTo(120f, 118f, 70f, 118f); lineTo(0f, 118f); quadraticTo(-50f, 118f, -50f, 60f); close() }, Fx.blue)
    for (i in 0..2) shape(rect(-50f, -100f + i * 46f, 94f, 22f, 2f), Color.White, shadow = 0f)
}
internal fun Stage.lolly(x: Float, y: Float, l: Float) = shape(rect(x - 14f, y - l / 2, 28f, l, 14f), Wood, shadow = 5f)
internal fun Stage.pompom(x: Float, y: Float, r: Float) {
    for (i in 0 until 14) dot(x + cos(i * 0.449f) * r * 0.82f, y + sin(i * 0.449f) * r * 0.82f, r * 0.24f, lerp(Fx.pink, Navy, 0.12f))
    dot(x, y, r * 0.86f, Fx.pink); for (i in 0..11) line(lerp(Fx.pink, Color.White, 0.45f), r * 0.05f, x + cos(i * 2.4f) * r * 0.24f, y + sin(i * 2.4f) * r * 0.24f, x + cos(i * 2.4f) * r * 0.62f, y + sin(i * 2.4f) * r * 0.62f)
}
/** A comb held level, teeth down; ([x], [y]) is the middle of its back. */
internal fun Stage.comb(x: Float, y: Float, s: Float, rot: Float) = at(x, y, rot, s) {
    for (i in 0..13) shape(rect(-122f + i * 18f, 16f, 10f, 84f, 5f), Fx.purple, shadow = 0f)
    shape(rect(-134f, -22f, 268f, 50f, 20f), Fx.purple)
}
/** A tap; the water leaves it at (x + 90 s, y + 70 s). */
internal fun Stage.tap(x: Float, y: Float, s: Float) = at(x, y, 0f, s) {
    d.drawPath(Path().apply { moveTo(-160f, 0f); lineTo(40f, 0f); quadraticTo(90f, 0f, 90f, 60f) }, lerp(Steel, Navy, 0.42f), style = Stroke(66f)); d.drawPath(Path().apply { moveTo(-160f, 0f); lineTo(40f, 0f); quadraticTo(90f, 0f, 90f, 60f) }, Steel, style = Stroke(56f))
    line(Color.White, 9f, -120f, -14f, 30f, -14f); shape(rect(-70f, -84f, 32f, 58f, 6f), Steel); shape(rect(-104f, -112f, 100f, 34f, 17f), Fx.blue)
}
internal fun Stage.pan(x: Float, y: Float, s: Float, rot: Float) = at(x, y, rot, s) { shape(rect(100f, -18f, 150f, 36f, 16f), Navy); shape(oval(0f, 0f, 124f), Color(0xFF5B6680)); shape(oval(0f, 0f, 98f), Color(0xFF7D89A3), shadow = 0f) }
