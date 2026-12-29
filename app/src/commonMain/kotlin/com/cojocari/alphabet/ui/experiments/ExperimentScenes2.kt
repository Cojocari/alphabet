package com.cojocari.alphabet.ui.experiments

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val Stage.w get() = if (wow) p else 0f

internal fun Stage.orangeVest() {
    val peel = seg(q(2), 0.3f, 0.9f); val out = seg(q(2), 0f, 0.25f)
    val sink = if (wow) 1f else seg(q(3), 0.3f, 0.9f)
    val y = when (step) { 0 -> -300f; 1 -> mix(100f, 560f, seg(p, 0f, 0.6f)) + 8f * sin(t * 2); 2 -> mix(560f, 260f, out); else -> mix(260f, 742f, sink) }
    basin(level(q(0))) { if (step >= 3) { peeledOrange(500f, y, 100f); if (sink > 0.4f && sink < 1f) bubbles(8, 500f, 140f, 700f, 560f) } else if (step == 1) orange(500f, y, 116f) }
    if (step == 1) above(430f) { orange(500f, y, 116f) }
    if (step == 2) { if (peel < 1f) orange(500f, y, 116f); if (peel > 0f) inside(rect(300f, y - 180f, 400f, 380f * peel, 0f)) { shape(oval(500f, y, 130f), Color(0xFFEAF6FB), shadow = 0f, alpha = 0f); peeledOrange(500f, y, 104f) }
        for (i in 0..3) { val f = seg(peel, i * 0.2f, i * 0.2f + 0.4f); if (f > 0f) at(500f + (i - 1.5f) * 150f * f, mix(y, 400f, f) + 60f * f * abs(i - 1.5f), i * 60f + f * 90f) { shape(oval(0f, 0f, 48f, 26f), Fx.orange) } } }
    pour(q(0), 500f, 330f, mix(860f, 540f, level(q(0))), Fx.water) { water() }
    if (step == 3) above(430f) { peeledOrange(500f, y, 100f) }
    if (wow) for (i in 0..3) at(260f + i * 160f, 556f + 5f * sin(t * 2 + i), i * 40f) { shape(oval(0f, 0f, 46f, 24f), Fx.orange) }
}

internal fun Stage.bottleTornado() {
    val top = mix(860f, 420f, level(q(0))); val turn = seg(q(2), 0.45f, 1f); val spin = if (wow) 1f else seg(q(3), 0.1f, 1f)
    val wob = if (step == 3) 30f * sin(p * 40f) * (1 - seg(p, 0.75f, 1f)) else 0f
    val cs = listOf(Fx.pink, Fx.yellow, Color.White, Fx.purple)
    at(500f + wob, 530f, 180f * turn) {
        clearBottle(0f, 330f, 310f, 640f, step >= 2 && q(2) > 0.3f) {
            if (turn < 0.5f) liquid(0f, 160f, top - 530f, 330f, Fx.water) else { d.drawRect(Fx.water, Offset(-200f, -330f), Size(400f, 600f)) }
            if (spin > 0f) for (k in 0..26) { val f = k / 26f; val hw = mix(16f, 118f, f * f) * spin; val yy = mix(-230f, 262f, f); val ox = 12f * sin(f * 5f + t * 3f)
                d.drawOval(Color.White, Offset(ox - hw, yy - hw * 0.16f), Size(hw * 2, hw * 0.32f + 8f), alpha = 0.55f, style = Stroke(8f)) }
            if (step >= 1) for (i in 0 until 46) { if (hash(i + 60) > q(1) * 1.2f) continue; val f = hash(i); val a = t * (2f + 5f * spin) * (1.3f - f) + i; val rr = if (spin > 0f) mix(30f, 125f, f) else 125f * hash(i + 9)
                dot(cos(a) * rr, mix(-220f, 290f, hash(i + 20)).coerceAtLeast(if (turn < 0.5f) -60f else -230f), 7f, cs[i % 4]) }
        }
    }
    pour(q(0), 500f, 150f, top, Fx.water, 16f) { water() }
    if (step == 1) { drops(sub(p, 0f, 0.4f), listOf(500f), 90f, 420f, listOf(Color(0xFF7ED3A0))); sprinkle(sub(p, 0.4f, 1f), 500f, 60f, 420f, 60f, Fx.pink, 24) { glitter() } }
    if (step == 3) for (k in listOf(-1f, 1f)) d.drawArc(Fx.orange, if (k > 0) -50f else 130f, 80f, false, Offset(210f + wob, 250f), Size(580f, 560f), style = Stroke(16f, cap = StrokeCap.Round))
}

internal fun Stage.glassMusic() {
    for (i in 0..4) { val x = 140f + i * 180f; val hit = step >= 2 && ((t * 2f).toInt() % 5 == i); val f = (t * 2f) % 1f; val c = Fx.rainbow[i]
        val a = level(sub(q(1), i * 0.16f, i * 0.16f + 0.34f)); val come = seg(q(0), i * 0.14f, i * 0.14f + 0.3f)
        at((if (hit) 4f * sin(t * 60) * (1 - f) else 0f), -900f * (1 - come)) { glass(glassPath(x, TABLE, 160f, 400f)) { liquid(x, 90f, mix(860f, 800f - i * 72f, a), 860f, lerp(c, Color.White, 0.15f), ripple = if (hit) 9f else 4f) } }
        if (step == 1) pour(sub(p, i * 0.16f, i * 0.16f + 0.34f), x, 430f, 800f, lerp(c, Color.White, 0.15f), 14f) { at(0f, 0f, 0f, 0.7f) { dye(c) } }
        if (hit) { at(x + 90f, 420f + 26f * (1 - f), -50f - 20f * f, 0.8f) { spoon(null) }
            at(x - 20f + 30f * f, 400f - 230f * f) { shape(oval(0f, 0f, 26f, 20f), c, alpha = 1 - f * 0.6f); line(Navy, 9f, 22f, -4f, 22f, -96f); line(Navy, 9f, 22f, -96f, 58f, -70f) } } }
}

internal fun Stage.butterJar() {
    val top = mix(860f, 610f, level(q(0))); val shake = if (step == 2) sin(t * 22f) * 26f else 0f; val clump = if (step == 2) seg(p, 0.4f, 1f) else if (step > 2) 1f else 0f; val drain = seg(q(3), 0.25f, 0.9f)
    val tip = if (step == 3) seg(p, 0f, 0.25f) else 0f
    if (step == 3) { if (p in 0.25f..0.92f) line(Color(0xFFFFFAEC), 26f, 206f, 650f, 200f, 740f, 200f, 850f); bowl(200f, TABLE, 330f, 170f) { liquid(200f, 170f, mix(860f, 760f, drain), 860f, Color(0xFFFFFAEC)) } }
    if (!wow) at(mix(500f, 760f, tip) + shake, mix(860f, 640f, tip) + shake * 0.7f, shake * 0.35f - 70f * tip) {
        glass(glassPath(0f, 0f, 400f, 520f, 1f)) { liquid(0f, 210f, mix(top - 860f, -60f, drain), 0f, Color(0xFFFFFAEC), ripple = if (step == 2) 26f else 5f); if (clump > 0f) shape(oval(0f, -110f, 130f * clump, 96f * clump), Color(0xFFFFE07A), shadow = 0f) }
        if (step == 1 || step == 2) at(0f, -420f * (1 - seg(q(1), 0f, 0.7f)), 0f) { shape(rect(-205f, -580f, 410f, 80f, 22f), Fx.red) }
    }
    pour(q(0), 500f, 290f, top, Color(0xFFFFFAEC), 26f) { milkCarton(0f, 120f, 1f) }
    if (step == 2) for (k in listOf(-1f, 1f)) for (i in 0..1) line(Fx.orange, 14f, 500f + k * (270f + i * 50f), 480f, 500f + k * (300f + i * 50f), 580f, 500f + k * (270f + i * 50f), 680f)
    if (wow) { plate(500f, 700f, 330f, Color(0xFFBFE3F2)); at(500f, 620f, 0f, 1.9f) { need2(Need.Bread) }
        val f = seg(p, 0f, 0.7f); shape(Path().apply { moveTo(360f, 700f); cubicTo(330f, 470f, 420f, 460f, mix(400f, 520f, f), 470f); cubicTo(mix(420f, 680f, f), 470f, mix(420f, 660f, f), 640f, mix(420f, 610f, f), 700f); cubicTo(560f * f + 400f * (1 - f), 740f, 420f, 680f, 360f, 700f); close() }, Color(0xFFFFE07A)); sparkles(500f, 600f, 300f, 250f) }
}

private fun Stage.foilBoatShape(x: Float, y: Float) { shape(poly(x - 190f, y - 90f, x + 190f, y - 90f, x + 130f, y + 40f, x - 130f, y + 40f), Color(0xFFDDE5EE)); line(Color.White, 6f, x - 120f, y - 50f, x - 60f, y + 10f, x, y - 50f, x + 70f, y + 6f); line(Color(0xFFA9B6C6), 5f, x + 60f, y - 60f, x + 120f, y - 10f) }
internal fun Stage.foilBoat() {
    val n = if (wow) 6 else (q(3) * 6.2f).toInt().coerceAtMost(6); val sink = n * 5f; val y = 520f + sink + 7f * sin(t * 2)
    fun load() { for (i in 0 until n) coin(410f + (i % 4) * 60f + (i / 4) * 30f, y - 100f - (i / 4) * 34f, 34f, if (i % 2 == 0) Fx.yellow else Copper, 0.5f) }
    basin(1f) { shape(oval(230f, if (step == 0) mix(300f, 800f, seg(p, 0.45f, 0.9f)) else 800f, 46f, 42f), Steel)
        if (step >= 2) foilBoatShape(500f, if (step == 2) mix(150f, 520f, seg(p, 0f, 0.6f)) else y) }
    if (step == 0 && p < 0.7f) { val f = seg(p, 0f, 0.35f); if (f < 1f) at(230f, 250f, f * 60f) { shape(rect(-130f * (1.35f - f), -100f * (1.42f - f), 260f * (1.35f - f), 200f * (1.42f - f), 20f + 40f * f), Color(0xFFDDE5EE)) } else shape(oval(230f, mix(300f, 800f, seg(p, 0.45f, 0.9f)), 46f, 42f), Steel) }
    if (step == 1) { val f = seg(p, 0.2f, 0.9f); shape(poly(500f - 190f, 250f - 0f, 500f + 190f, 250f, mix(690f, 630f, f), mix(262f, 380f, f), mix(310f, 370f, f), mix(262f, 380f, f)), Color(0xFFDDE5EE)); for (k in listOf(-1f, 1f)) at(500f + k * 250f, 340f, k * -90f, 0.8f) { hand(0f, 0f, 1f) } }
    if (step >= 2) above(430f) { foilBoatShape(500f, if (step == 2) mix(150f, 520f, seg(p, 0f, 0.6f)) else y) }
    if (step >= 3) load()
    if (step == 3) { val f = (p * 6.2f) % 1f; if (n < 6) coin(500f, mix(120f, y - 110f, f * f), 34f, Fx.yellow, 0.8f) }
}

internal fun Stage.paperButterflies() {
    val cs = listOf(Fx.pink, Fx.yellow, Fx.blue, Fx.orange, Fx.green, Fx.purple); val near = if (wow) 1f else seg(q(3), 0f, 0.6f); val jump = if (wow) seg(p, 0f, 0.35f) else 0f
    if (step == 2) jumper(640f, 580f, 2.1f)
    val rub = if (step == 2) sin(p * 60f) * 70f else 0f
    val bx = if (step >= 3) mix(300f, 500f, near) else if (step == 2) 330f + rub else 500f; val by = if (step >= 3) mix(200f, 330f, near) else 420f; val r = if (step == 1) mix(30f, 170f, seg(p, 0.05f, 0.85f)) else 170f
    if (step == 0 && p < 0.55f) at(280f, 420f, -6f) { shape(rect(-140f, -140f, 280f, 280f, 6f), Color.White) }
    for (i in 0..5) { val s = if (step == 0) seg(p, 0.2f + i * 0.1f, 0.4f + i * 0.1f) else 1f; if (s <= 0f || step == 2) continue
        val x0 = 170f + i * 132f; val y0 = 800f; val a = rad(20f + i * 28f); val x1 = bx + cos(a) * r * 1.02f; val y1 = by + sin(a) * r * 1.12f; val k = seg(jump, i * 0.08f, i * 0.08f + 0.6f)
        butterfly(mix(x0, x1, k), mix(y0, y1, k) - 60f * sin(k * PI.toFloat()) - (if (step == 3 && near > 0.7f) 14f * abs(sin(t * 9 + i)) else 0f), 0.85f * s, cs[i], if (k > 0f) 0.65f + 0.35f * abs(sin(t * 8 + i)) else 1f, 20f * sin(i * 2f)) }
    if (step >= 1) { balloon(bx, by, r, Fx.red); if (step >= 2) for (i in 0..5) { val a = i * 1.05f + t; val on = if (step == 2) p else 1f; if (hash(i) < on) { val x = bx + cos(a) * r * 0.8f; val y = by + sin(a) * r * 0.8f; line(Fx.yellow, 8f, x - 10f, y - 16f, x + 8f, y - 2f, x - 6f, y + 4f, x + 12f, y + 20f) } } }
    if (step == 0 && p < 0.6f) scissors(480f, 470f, 1.2f, -70f, abs(sin(t * 6)))
}

internal fun Stage.cabbageColours() {
    val purple = Color(0xFF7A4BB5); val xs = listOf(200f, 500f, 800f)
    if (step == 0) {
        bowl(500f, TABLE, 700f, 380f) { liquid(500f, 380f, mix(860f, 570f, level(sub(p, 0.4f, 1f))), 860f, lerp(Fx.water, purple, seg(p, 0.6f, 1f))); for (i in 0..15) at(300f + hash(i) * 400f, 800f - hash(i + 5) * 170f, hash(i) * 180f) { shape(rect(-44f, -13f, 88f, 26f, 13f), Fx.purple, shadow = 0f) } }
        if (p < 0.4f) { cabbage(500f, 330f, 1f - 0.4f * seg(p, 0.1f, 0.4f)); val c = abs(sin(t * 7)); at(640f, 330f - 90f * c, 0f) { shape(poly(-20f, -170f, 26f, -170f, 26f, 60f, -20f, 20f), Steel); shape(rect(-18f, -300f, 42f, 140f, 12f), Navy) } }
        else { pour(sub(p, 0.4f, 1f), 500f, 380f, 600f, Fx.water) { warm() }; for (i in 0..2) line(Color.White.copy(alpha = 0.8f), 12f, 380f + i * 110f, 470f, 400f + i * 110f + 20f * sin(t * 2), 420f, 380f + i * 110f, 370f) }
        return
    }
    val pink = seg(q(2), 0.45f, 0.9f); val blue = seg(q(3), 0.45f, 0.9f)
    for (i in 0..2) { val a = level(sub(q(1), 0.25f * i, 0.25f * i + 0.5f)); val c = when (i) { 0 -> lerp(purple, Color(0xFFF0427A), pink); 2 -> lerp(purple, Color(0xFF1FA3B5), blue); else -> purple }
        glass(glassPath(xs[i], TABLE, 260f, 430f)) { liquid(xs[i], 140f, mix(860f, 560f, a), 860f, c); if ((i == 2 && step == 3 && p > 0.4f)) bubbles(14, 800f, 170f, 850f, 560f) }
        if (step == 1) pour(sub(p, 0.25f * i, 0.25f * i + 0.5f), xs[i], 390f, 600f, purple) { at(0f, 0f, 0f, 0.8f) { dye(purple) } } }
    if (step == 2) { halfLemon(200f, 330f + 12f * sin(t * 8), 90f); for (i in 0..3) { val f = (t * 1.3f + i / 4f) % 1f; drop(170f + i * 20f, mix(360f, 555f, f * f), 12f, Fx.yellow) } }
    spoonful(q(3), 800f, 330f, 560f, Color.White)
    if (wow) for (x in listOf(200f, 800f)) sparkles(x, 640f, 160f, 190f, 7)
}

internal fun Stage.upsideDownWater() {
    val turn = seg(q(2), 0.15f, 0.85f); val fill = level(q(0)); val card = seg(q(1), 0f, 0.8f); val off = if (wow) 1f else seg(q(3), 0.2f, 0.9f)
    if (step >= 2) { shape(rect(90f, 830f, 820f, 60f, 26f), Color(0xFFDCE6EF)); shape(oval(500f, 846f, 60f, 12f), Navy, shadow = 0f) }
    at(500f, 480f, 180f * turn) {
        val h = 420f; glass(glassPath(0f, 210f, 340f, h)) { if (turn > 0.02f && fill >= 1f) d.drawRect(Fx.water, Offset(-200f, -210f), Size(400f, 430f)) else liquid(0f, 180f, mix(210f, -204f, fill), 210f, Fx.water, ripple = 3f) }
        if (step >= 1) at(700f * (1 - card), 0f) { shape(rect(-230f, -240f, 460f, 28f, 8f), Fx.orange) }
        if (step == 1 || step == 2) at(20f, -400f, 0f) { at(700f * (1 - card), 0f, 180f) { hand(0f, -30f, 1.1f) } }
    }
    if (step == 3 && off < 1f) hand(480f + 600f * off, 850f + 60f * off, 1.1f)
    pour(q(0), 500f, 210f, mix(690f, 276f, fill), Fx.water) { water() }
    if (step >= 3 && off > 0.6f) for (i in -2..2) { val y = 790f - 26f * ((t * 1.3f + i * 0.2f) % 1f + 1f) % 1f; line(Color(0xFF6FA9D6), 13f, 500f + i * 80f, y + 50f, 500f + i * 80f, y); line(Color(0xFF6FA9D6), 13f, 500f + i * 80f - 18f, y + 20f, 500f + i * 80f, y, 500f + i * 80f + 18f, y + 20f) }
}

internal fun Stage.magnetFishing() {
    val up = if (wow) 1f else seg(q(2), 0.1f, 0.95f); val near = seg(q(1), 0f, 0.7f); val pull = if (step == 0) 0f else seg(q(1), 0.65f, 0.85f)
    val y = if (step == 0) mix(120f, 815f, seg(p, 0.05f, 0.7f)) else mix(810f, 250f, up); val x = mix(470f, 655f, pull) + 62f * seg(up, 0.9f, 1f) * (if (step >= 2) 1f else 0f)
    glass(glassPath(480f, TABLE, 420f, 540f, 1f)) { liquid(480f, 220f, 420f, 860f, Fx.water); if (y > 330f) paperClip(x, y - 20f, 0.8f, if (step == 0) p * 300f else mix(90f, 0f, pull)); if (step == 0 && p > 0.4f) bubbles(6, 470f, 80f, 780f, 430f) }
    if (y <= 330f) paperClip(x, y - 20f, 0.8f, if (step == 0) p * 300f else 0f)
    if (step >= 1) { magnet(mix(1200f, 830f, near), mix(780f, 220f, up), 0.95f, -90f); at(mix(1290f, 930f, near), mix(780f, 220f, up) + 20f, -90f, 0.9f) { hand(0f, 40f, 0.9f) } }
    if (wow) sparkles(655f, 230f, 150f, 110f)
}

internal fun Stage.colourFlower() {
    val dye = Fx.blue; val top = mix(860f, 640f, level(sub(q(0), 0f, 0.5f))); val c = lerp(Fx.water, dye, sub(q(0), 0.5f, 1f)); val inn = seg(q(2), 0f, 0.25f); val colour = if (wow) mix(0.7f, 1f, p) else seg(q(2), 0.45f, 1f) * 0.7f
    fun stem(x: Float, y: Float, climb: Float) { line(Fx.green, 22f, x, y, x + 14f, y + 260f, x, y + 480f); if (climb > 0f) line(dye, 9f, x, y + 480f, x + 14f, y + 260f + 0f, x, mix(y + 480f, y, climb)); leaf(x + 6f, y + 210f, 110f, -32f) }
    if (step == 1 || (step == 2 && inn < 1f) || step > 1) { val y = if (step == 1) 250f else mix(150f, 330f, inn); val x = 500f
        if (step >= 2) { stem(x, y, seg(q(2), 0.25f, 0.6f)) } else { val cut = seg(p, 0.5f, 0.6f); stem(x, y, 0f); if (cut > 0f) { at(500f, 690f + 220f * seg(p, 0.6f, 0.9f), 20f * cut) { line(Fx.green, 22f, 0f, 0f, 0f, 44f) } }; scissors(mix(860f, 610f, seg(p, 0f, 0.4f)), 740f, 1.3f, -70f, 1f - seg(p, 0.4f, 0.55f)) }
        flower(x, y, 190f, Color.White); if (colour > 0f) for (i in 0 until 8) at(x, y, i * 45f) { d.drawOval(dye, Offset(-44f, -196f), Size(88f, 150f), alpha = colour * 0.62f) } ; shape(oval(x, y, 60f), Fx.yellow, shadow = 0f) }
    if (step != 1) glass(glassPath(500f, TABLE, 330f, 380f)) { d.drawRect(c.copy(alpha = if (step >= 2) 0.6f else 0f), Offset(300f, 640f), Size(400f, 240f)); if (step < 2) liquid(500f, 170f, top, 860f, c) }
    pour(sub(q(0), 0f, 0.5f), 500f, 420f, top, Fx.water) { water() }; drops(sub(q(0), 0.5f, 1f), listOf(470f, 530f, 500f), 380f, 640f, listOf(dye))
    if (step == 2) dayAndNight(850f, 180f, 115f, p, 1f)
    if (wow) sparkles(500f, 330f, 270f, 240f)
}

internal fun Stage.jumpingRice() {
    val film = seg(q(0), 0.1f, 0.8f); val bang = step >= 2; val f = (t * 1.6f) % 1f; val hit = bang && (wow || p > 0.35f)
    bowl(440f, TABLE, 620f, 330f) {}
    if (film > 0f) { shape(rect(115f, 516f - 200f * (1 - film), 650f, 30f, 14f), Color(0xFFD9F1FB)); if (film > 0.9f) for (k in listOf(-1f, 1f)) shape(poly(440f + k * 325f, 530f, 440f + k * 270f, 600f, 440f + k * 315f, 606f), Color(0xFFD9F1FB), shadow = 0f) }
    for (i in 0 until 16) { val s = if (step == 0) 0f else seg(q(1), 0.15f + hash(i) * 0.4f, 0.4f + hash(i) * 0.4f); if (s <= 0f) continue; val j = if (hit) abs(sin(f * PI.toFloat())) * (60f + 190f * hash(i + 4)) else 0f
        at(200f + hash(i + 11) * 480f, mix(200f, 504f, s * s) - j, hash(i + 5) * 180f + j) { shape(oval(0f, 0f, 26f, 12f), Color(0xFFFFE9A6), shadow = 2f) } }
    if (step == 1) at(440f, 250f - 260f * (1 - seg(p, 0f, 0.15f)) - 400f * seg(p, 0.85f, 1f), 180f) { hand(0f, 0f, 1f) }
    if (bang) { val c = seg(q(2), 0f, 0.3f); at(mix(1300f, 800f, c), 300f, 0f) { pan(0f, 0f, 0.95f, -70f); at(-20f + 100f * (1 - abs(1 - 2 * f)), 60f, -40f, 1f) { spoon(null) } }; if (hit) waves(700f, 330f, -1f, Fx.orange) }
}

internal fun Stage.bouncyBubble() {
    if (step == 0) { glass(glassPath(500f, TABLE, 420f, 440f)) { liquid(500f, 220f, 560f, 860f, Color(0xFFBDE8F0)); for (i in 0..7) shape(oval(330f + i * 48f, 556f, 28f), Color.White, shadow = 0f) }
        pour(sub(p, 0f, 0.35f), 500f, 330f, 560f, Color(0xFF7ED3A0), 14f) { soap() }; spoonful(sub(p, 0.33f, 0.68f), 500f, 330f, 560f, Color.White); val s = sub(p, 0.68f, 1f); if (s > 0f && s < 1f) at(500f + 90f * sin(s * 16f), 740f, -72f) { spoon(null) }; return }
    if (step == 1) { hand(500f, 560f, 2f); val s = seg(p, 0.1f, 0.8f); inside(rect(200f, 0f, 700f, 1000f, 0f)) { glove(500f, mix(-420f, 556f, s), 2.12f) }; return }
    val grow = seg(q(2), 0.1f, 0.95f)
    if (step == 2) { face(150f, 420f, 150f, Color(0xFFF2B63C), 0.3f); at(260f, 496f, 90f) { shape(rect(-14f, -190f, 28f, 200f, 8f), Fx.red) }; bubble(460f + 125f * grow, 496f, 12f + 125f * grow); return }
    val b = if (wow) abs(sin(t * 2.6f)) else 0f; glove(500f, 800f + (if (wow) 24f * (1 - b) else 0f), 1.9f)
    val y = if (step == 3) mix(120f, 420f, seg(p, 0f, 0.8f)) else 430f - 210f * b; val x = if (step == 3) mix(330f, 500f, seg(p, 0f, 0.8f)) else 500f; bubble(x, y, 125f)
    if (wow) sparkles(500f, 360f, 260f, 210f)
}

internal fun Stage.iceDig() {
    val melt = if (wow) 1f else 0.15f * q(2) + 0.6f * q(3); val inBowl = step == 0; val out = seg(q(1), 0f, 0.8f)
    if (inBowl) { bowl(500f, TABLE, 660f, 420f) { val f = seg(p, 0.55f, 1f); bear(500f, 660f, 1.1f); d.drawRect(lerp(Fx.water, Color(0xFFD3EEF8), f), Offset(100f, 520f), Size(800f, 400f), alpha = 0.6f); if (f > 0.2f) for (i in 0..5) line(Color.White, 7f, 290f + i * 80f, 570f + i % 2 * 90f, 330f + i * 80f, 610f + i % 2 * 90f) }; if (p > 0.4f) dayAndNight(500f, 220f, 130f, sub(p, 0.4f, 1f)); return }
    shape(rect(110f, 820f, 780f, 56f, 26f), Fx.green)
    val y = mix(300f, 0f, out); val r = 1 - melt
    if (wow) { shape(oval(500f, 830f, 330f, 22f), Fx.water, shadow = 0f); bear(500f, 660f - 60f * abs(sin(t * 3)), 1.35f, 8f * sin(t * 3)); sparkles(500f, 620f, 290f, 240f); return }
    if (melt > 0.1f) shape(oval(500f, 830f, 200f + 260f * melt, 20f), Fx.water, shadow = 0f)
    bear(500f, 650f - y, 1.1f)
    val hw = mix(180f, 300f, r); val hh = mix(150f, 330f, r)
    val block = Path().apply { moveTo(500f - hw, 828f - y); cubicTo(500f - hw, 828f - y - hh * 1.35f, 500f + hw, 828f - y - hh * 1.35f, 500f + hw, 828f - y); close() }
    d.drawPath(block, Color(0xFFBFE4F5), alpha = 0.62f); d.drawPath(block, Color.White, style = Stroke(12f)); line(Color.White, 12f, 500f - hw * 0.6f, 740f - y, 500f - hw * 0.55f, 660f - y, 500f - hw * 0.3f, 620f - y)
    if (step == 1 && p < 0.8f) at(500f, 560f - y, 180f) { inside(rect(-500f, -400f, 1000f, 400f, 0f)) {} }
    sprinkle(q(2), 500f, 150f, 500f, 380f, Color.White, 40) { salt() }; if (step >= 2) for (i in 0 until 24) if (hash(i) < q(2)) dot(500f + (hash(i + 3) - 0.5f) * hw * 1.1f, 850f - hh * (0.95f - 0.12f * hash(i + 6)) - 20f, 7f, Color.White)
    if (step == 3) { at(500f + 120f * sin(p * 12f), 360f, -18f - 12f * sin(t * 4)) { spoon(Fx.water) }; for (i in 0..5) { val f = (t * 1.1f + i / 6f) % 1f; drop(470f + 120f * sin(p * 12f) - 20f + i * 10f, mix(390f, 560f, f * f), 12f, Fx.blue) } }
}

internal fun Stage.glassRainbow() {
    shape(rect(60f, 60f, 330f, 400f, 14f), Color.White); inside(rect(84f, 84f, 282f, 352f, 6f)) { d.drawRect(Color(0xFFAEE3FA), Offset(84f, 84f), Size(282f, 352f)); sun(190f, 200f, 62f) }; line(Color.White, 14f, 225f, 84f, 225f, 436f); line(Color.White, 14f, 84f, 260f, 366f, 260f)
    val paper = seg(q(1), 0f, 0.8f); if (step >= 1) shape(poly(mix(1500f, 430f, paper), 780f, mix(1900f, 900f, paper), 780f, mix(2000f, 960f, paper), 900f, mix(1400f, 350f, paper), 900f), Color.White)
    val hold = seg(q(2), 0f, 0.4f); val show = if (wow) 1f else seg(q(2), 0.6f, 1f) * 0.7f; val gx = mix(620f, 560f, hold); val gy = if (step == 0) TABLE - 20f else mix(740f, 560f, hold); val tilt = if (step >= 2) -12f - 5f * sin(t) else 0f
    if (hold > 0.6f) d.drawPath(poly(250f, 170f, 300f, 250f, gx + 60f, gy - 60f, gx - 40f, gy - 230f), Color(0xFFFFE27A), alpha = 0.45f)
    if (show > 0f) for (i in 0..5) d.drawPath(poly(gx + 30f, gy - 110f + i * 6f, gx + 30f, gy - 104f + i * 6f, mix(600f, 640f, i / 5f) + i * 40f + 42f, 850f, mix(600f, 640f, i / 5f) + i * 40f, 850f), Fx.rainbow[i], alpha = show * 0.45f)
    if (show > 0f) for (i in 0..5) d.drawPath(poly(600f + i * 42f, 805f, 642f + i * 42f, 805f, 656f + i * 46f, 875f, 606f + i * 46f, 875f), Fx.rainbow[i], alpha = show)
    if (step == 0 || step >= 2 || step == 1) at(gx, gy, tilt) { if (!(step == 1)) glass(glassPath(0f, 0f, 230f, 320f)) { liquid(0f, 130f, mix(0f, -260f, level(q(0))), 0f, Fx.water) } }
    if (step == 0) pour(p, 620f, 490f, mix(840f, 580f, level(p)), Fx.water) { water() }
    if (step >= 2) at(gx + 180f, gy - 110f, -84f, 0.8f) { hand(0f, 0f, 1f) }
}

internal fun Stage.rampRace() {
    val towel = seg(q(2), 0f, 0.8f); books(190f, TABLE, 250f, 5); val x0 = 190f; val y0 = 566f; val x1 = 620f; val y1 = 852f; val a = 33.6f; val s = seg(q(0), 0.3f, 0.9f)
    at(mix(0f, x0, s) - 0f, mix(200f, y0, s), a * s) { shape(rect(-90f, -8f, 610f, 32f, 10f), Wood); if (step >= 2) { shape(rect(-80f, -24f, 560f * towel, 22f, 10f), Color(0xFF7FC4D9)); for (i in 0..10) if (i * 56f < 540f * towel) line(Color.White, 7f, -70f + i * 50f, -30f, -64f + i * 50f, -38f, -58f + i * 50f, -30f) } }
    if (step == 1 || step >= 3) {
        val slow = step >= 3; val f = if (wow) seg((t * 0.28f) % 1f, 0.05f, 0.75f) else p; val down = if (slow) (f * 1.35f).coerceAtMost(1f) else (f * 2.2f).coerceAtMost(1f).let { it * it }; val end = if (slow) 40f else 270f
        val far = if (slow) seg(f, 0.74f, 1f) else 1 - (1 - sub(f, 0.45f, 1f)).let { it * it }
        val top = if (slow) 24f else 6f
        if (down < 1f) at(mix(x0 - 20f, x1, down), mix(y0 - 14f, y1, down) - top, a) { car(0f, 0f, 0.9f, 0f, down * 900f) } else car(x1 + 30f + end * far, 856f, 0.9f, 0f, far * 700f)
    }
    if (step >= 1) { if (step > 1 || p > 0.9f) { line(Fx.red, 10f, 930f, 852f, 930f, 700f); shape(poly(930f, 700f, 930f, 760f, 860f, 730f), Fx.red) } }
}

internal fun Stage.soapBoat() {
    shape(rect(70f, 330f, 860f, 520f, 90f), Fx.orange); shape(rect(110f, 368f, 780f, 444f, 64f), Fx.water, shadow = 0f)
    for (i in 0..3) line(Color.White.copy(alpha = 0.5f), 7f, 190f + i * 190f, 450f + i % 2 * 220f, 220f + i * 190f, 436f + i % 2 * 220f, 250f + i * 190f, 450f + i % 2 * 220f)
    val go = if (wow) (t * 0.35f) % 1f else seg(q(3), 0.55f, 1f) * 0.5f; val x = if (wow) mix(230f, 740f, seg(go, 0f, 0.6f)) else if (step == 3) mix(270f, 480f, go * 2) else 270f; val y = if (step == 0) 150f else if (step == 1) mix(150f, 590f, seg(p, 0f, 0.7f)) else 590f
    val hull = Path().apply { moveTo(-110f, -72f); lineTo(30f, -72f); quadraticTo(110f, -50f, 140f, 0f); quadraticTo(110f, 50f, 30f, 72f); lineTo(-110f, 72f); lineTo(-110f, 22f); lineTo(-60f, 0f); lineTo(-110f, -22f); close() }
    if (step >= 3) for (i in 0..8) { val f = (t * 0.8f + hash(i)) % 1f; if (go > 0f) d.drawCircle(listOf(Fx.pink, Fx.yellow, Color(0xFF7ED3A0))[i % 3], 14f + 60f * f, Offset(x - 130f - 130f * f, y + (hash(i + 2) - 0.5f) * 90f), alpha = (1 - f) * 0.7f, style = Stroke(8f)) }
    at(if (step == 0) 500f else if (step == 1) mix(500f, 270f, seg(p, 0f, 0.7f)) else x, y, 0f, if (step == 0) 1.2f else 1f) { if (step == 0 && p < 0.7f) shape(rect(-190f, -110f, 380f, 220f, 8f), Color(0xFFF7B267)); shape(hull, Fx.red); shape(oval(20f, 0f, 34f), Color.White, shadow = 0f) }
    if (step == 0) scissors(mix(330f, 690f, seg(p, 0f, 0.7f)), 270f, 1.1f, 80f, abs(sin(t * 6)))
    if (step == 2) { shape(rect(640f, 180f, 230f, 90f, 40f), Color(0xFF7ED3A0)); val c = seg(p, 0f, 0.4f) * (1 - seg(p, 0.75f, 1f)); at(760f, mix(-80f, 100f, c), 14f) { bud(if (p > 0.45f) Color(0xFF7ED3A0) else Color.White) } }
    if (step == 3) { val c = seg(p, 0f, 0.45f) * (1 - seg(p, 0.7f, 0.9f)); at(180f, 580f - 122f - 400f * (1 - c), -10f) { bud(Color(0xFF7ED3A0)) } }
}

internal fun Stage.markerColours() {
    val ring = q(0); val fold = seg(q(1), 0.1f, 0.9f); val run = if (wow) mix(0.75f, 1f, p) else seg(q(2), 0.35f, 1f) * 0.75f
    if (step <= 1 && fold < 0.98f || wow && p > 0.35f) {
        val s = if (wow) seg(p, 0.35f, 0.6f) else 1f; val sx = if (step == 1) 1 - 0.62f * fold else s
        d.drawContext.canvas.save(); d.drawContext.transform.scale(sx, s.coerceAtLeast(0.01f), Offset(500f, 540f))
        shape(oval(500f, 540f, 340f), Color(0xFFFFFDF6)); for (i in 0 until 36) line(Color(0xFFDCE3EC), 5f, 500f + cos(rad(i * 10f)) * 240f, 540f + sin(rad(i * 10f)) * 240f, 500f + cos(rad(i * 10f)) * 325f, 540f + sin(rad(i * 10f)) * 325f)
        if (!wow) d.drawArc(Navy, -90f, 360f * ring, false, Offset(390f, 430f), Size(220f, 220f), style = Stroke(34f, cap = StrokeCap.Round))
        else for ((k, c) in listOf(Fx.yellow, Fx.pink, Fx.purple, Fx.blue, Navy).withIndex()) for (i in 0 until 40) { val a = rad(i * 9f); val r = 290f - k * 48f + 18f * sin(i * 1.7f + k); dot(500f + cos(a) * r, 540f + sin(a) * r, 30f - k * 2f, c, 0.85f) }
        if (step == 0 && p < 1f) marker(500f + sin(rad(360f * ring)) * 110f, 540f - cos(rad(360f * ring)) * 110f); d.drawContext.canvas.restore(); if (wow) sparkles(500f, 540f, 400f, 380f); return
    }
    val y = if (step == 2) mix(560f, 770f, seg(p, 0f, 0.25f)) else 770f
    fun cone(yy: Float) { val c = poly(500f, yy, 330f, yy - 480f, 670f, yy - 480f); shape(c, Color(0xFFFFFDF6)); inside(c) { for (i in -3..3) line(Color(0xFFDCE3EC), 5f, 500f, yy, 500f + i * 50f, yy - 480f); val b = yy - 170f; for ((k, col) in listOf(Fx.yellow, Fx.pink, Fx.blue).withIndex()) { val h = (300f - k * 80f) * run; if (h > 4f) d.drawRect(col, Offset(300f, b - h), Size(400f, h + 10f), alpha = 0.75f) }; d.drawRect(Navy, Offset(300f, b - 26f), Size(400f, 52f)) } }
    if (step == 1) cone(850f) else { cone(y); glass(glassPath(500f, TABLE, 300f, 260f)) { d.drawRect(Fx.water, Offset(300f, 750f), Size(400f, 120f), alpha = 0.7f) } }
    if (step == 2 && p > 0.25f) clock(850f, 260f, 110f, sub(p, 0.25f, 1f))
}

internal fun Stage.beanSprout() {
    val grow = if (wow) mix(0.6f, 1f, p) else q(3) * 0.6f; val put = seg(q(1), 0f, 0.8f)
    val stem = seg(grow, 0.35f, 1f); val top = 640f - 470f * stem
    if (stem > 0f) { line(Fx.green, 20f, 650f, 640f, 640f + 20f * sin(t), (640f + top) / 2, 600f, top); if (stem > 0.4f) { val s = seg(stem, 0.4f, 1f); leaf(600f, top + 6f, 150f * s, -30f + 4f * sin(t * 2)); leaf(600f, top + 6f, 150f * s, 205f - 4f * sin(t * 2)) }; if (stem > 0.7f) leaf(628f, 380f, 90f, 20f) }
    glass(glassPath(500f, TABLE, 460f, 480f, 1f)) {
        val f = seg(q(0), 0f, 0.7f); at(0f, -500f * (1 - f)) { shape(rect(290f, 420f, 420f, 440f, 10f), lerp(Color.White, Color(0xFFDDF1F8), if (step == 0) seg(p, 0.7f, 1f) else 1f)); for (i in 0..5) for (j in 0..5) dot(330f + i * 68f, 460f + j * 70f, 6f, Color(0xFFC8DDE8)) }
        if (step >= 1) { val y = mix(200f, 660f, put); if (grow > 0f) { val r = seg(grow, 0f, 0.5f); for (k in -1..1) line(Color(0xFFFFF6DD), 13f, 650f, 690f, 650f + k * 50f * r + 14f, 690f + 70f * r, 640f + k * 70f * r, 690f + 150f * r) }; bean(650f, y, 0.95f, -20f) }
        if (q(0) > 0.7f || step > 0) liquid(500f, 240f, 835f, 860f, Fx.water)
    }
    if (step == 0) for (i in 0..5) if (p > 0.7f) { val f = (t + i / 6f) % 1f; drop(340f + i * 64f, mix(260f, 440f, f * f), 14f, Fx.blue) }
    if (step == 1 && p < 0.95f) at(700f, mix(200f, 650f, put), -60f, 0.9f) { mitten() }
    if (step == 2) { sun(830f, 200f, 90f); for (i in 0..3) { val f = (t * 0.9f + i / 4f) % 1f; drop(380f + i * 60f, mix(180f, 420f, f * f), 14f, Fx.blue) } }
    if (step == 3) dayAndNight(830f, 200f, 110f, p, 4f)
}

internal fun Stage.magicArrow() {
    fun arrow(x: Float, y: Float, s: Float, dir: Float, c: Color) = shape(poly(x - dir * 170f * s, y - 40f * s, x + dir * 40f * s, y - 40f * s, x + dir * 40f * s, y - 100f * s, x + dir * 180f * s, y, x + dir * 40f * s, y + 100f * s, x + dir * 40f * s, y + 40f * s, x - dir * 170f * s, y + 40f * s), c, shadow = 0f)
    val draw = if (step == 0) p else 1f; val fill = level(if (step == 2) p else if (wow) 1f else 0f); val gl = seg(q(1), 0.2f, 0.9f)
    shape(rect(150f, 220f, 700f, 630f, 10f), Color.White, 12f); val ay = 640f
    inside(rect(150f, 220f, 40f + 660f * draw, 640f, 0f)) { arrow(500f, ay, 1.15f, 1f, Fx.red) }
    if (step == 0 && p < 1f) marker(190f + 640f * p, 640f + 50f * sin(p * 40f))
    if (step >= 1) { val x = mix(1300f, 500f, gl); val g = glassPath(x, TABLE, 500f, 540f, 0.94f); val top = mix(860f, 370f, fill)
        glass(g) { if (step == 1) { inside(rect(150f, 220f, 700f, 640f, 0f)) { arrow(500f, ay, 1.15f, 1f, Fx.red) } } else { arrow(500f, ay, 1.15f, 1f, Fx.red); inside(Path().apply { addRect(Rect(200f, top, 800f, 860f)) }) { d.drawRect(Color(0xFFD6EFF8), Offset(200f, top), Size(600f, 600f)); arrow(500f, ay, 1.0f, -1f, Fx.red) }; liquid(500f, 260f, top, 860f, Fx.water, 0.28f) } }
        if (step == 2) pour(p, 500f, 270f, top, Fx.water) { water() } }
    if (wow) sparkles(500f, 640f, 320f, 210f)
}

internal fun Stage.parachute() {
    val fall = if (step == 3) seg(p, 0.15f, 1f) * 0.5f else if (wow) (t * 0.16f + 0.3f) % 1f else 0f
    val open = step >= 3; val y = if (open) mix(170f, 560f, fall) else 260f; val x = if (open) 500f + 60f * sin(t * 1.4f) else 500f; val rot = if (open) 7f * cos(t * 1.4f) else 0f
    if (!open) { // flat on the table
        val u = seg(q(0), 0.1f, 0.9f); val s = 230f; at(500f, 400f) { shape(rect(-s, -s * mix(0.3f, 1f, u), s * 2, s * 2 * mix(0.3f, 1f, u), 6f), Color.White); line(Color(0xFFD5DEEA), 5f, -s, 0f, s, 0f); line(Color(0xFFD5DEEA), 5f, 0f, -s * u, 0f, s * u)
            if (step >= 1) for (i in 0..3) { val f = seg(q(1), i * 0.2f, i * 0.2f + 0.3f); if (f <= 0f) continue; val cx = if (i % 2 == 0) -s else s; val cy = if (i < 2) -s else s; val tie = seg(q(2), 0f, 0.6f); line(Fx.red, 8f, cx, cy, cx * 1.2f, mix(cy + 160f, 340f, tie), mix(cx * 1.1f, 0f, tie), mix(cy + 230f, 370f, tie)); at(cx, cy, 45f) { shape(rect(-34f, -16f, 68f, 32f, 3f), Fx.yellow, shadow = 2f) } } }
        if (step == 2) bear(500f, mix(1150f, 830f, seg(p, 0f, 0.5f)), 0.9f); return }
    at(x, y, rot) { for (i in 0..3) line(Fx.red, 6f, -240f + i * 160f, 30f, 0f, 290f); shape(Path().apply { moveTo(-260f, 40f); cubicTo(-250f, -200f, 250f, -200f, 260f, 40f); cubicTo(200f, 0f, 120f, 0f, 87f, 40f); cubicTo(50f, 0f, -50f, 0f, -87f, 40f); cubicTo(-120f, 0f, -200f, 0f, -260f, 40f); close() }, Color.White); for (k in listOf(-1f, 1f)) line(Color(0xFFD5DEEA), 6f, k * 87f, 34f, k * 70f, -60f, k * 20f, -136f); bear(0f, 370f, 0.85f) }
    if (step == 3 && p < 0.3f) hand(500f, 60f, 1.2f, rot = 180f)
    for (i in -1..1) { val f = (t * 0.8f + i * 0.33f + 1f) % 1f; line(Color(0xFF8CBFE0).copy(alpha = 1 - f), 12f, 500f + i * 330f, 800f - 180f * f, 500f + i * 330f, 730f - 180f * f); line(Color(0xFF8CBFE0).copy(alpha = 1 - f), 12f, 480f + i * 330f, 755f - 180f * f, 500f + i * 330f, 730f - 180f * f, 520f + i * 330f, 755f - 180f * f) }
}

internal fun Stage.shinyCoins() {
    val clean = if (wow) 1f else seg(q(3), 0.2f, 0.9f); val dull = Color(0xFF7A5238); val top = mix(860f, 640f, level(q(1)))
    if (wow) { plate(500f, 600f, 390f, Color(0xFFBFE3F2)); for (i in 0..6) { val a = i * 1.047f; val x = if (i == 6) 500f else 500f + cos(a) * 210f; val y = if (i == 6) 600f else 600f + sin(a) * 180f; coin(x, y, 88f, Color(0xFFF59A55)); line(Color.White, 12f, x - 40f, y - 20f, x - 34f, y - 40f, x - 14f, y - 48f) }; sparkles(500f, 600f, 300f, 260f, 12); return }
    bowl(500f, TABLE, 760f, 420f) { liquid(500f, 400f, top, 860f, Color(0xFFF1EBC4)); for (i in 0..6) { val s = seg(q(0), i * 0.1f, i * 0.1f + 0.3f); if (s > 0f) coin(330f + i * 57f, mix(300f, 822f - i % 2 * 34f, s * s), 56f, lerp(dull, Color(0xFFF59A55), clean), 0.5f) }; if (step >= 2) bubbles(12, 500f, 360f, 820f, 650f, 8f) }
    if (step == 0) for (i in 0..6) { val s = seg(p, i * 0.1f, i * 0.1f + 0.3f); if (s > 0f && s < 0.6f) coin(330f + i * 57f, mix(300f, 822f, s * s), 56f, dull, 0.5f) }
    pour(q(1), 500f, 330f, top, Color(0xFFF1EBC4)) { vinegar() }
    if (step == 2) { spoonful(sub(p, 0f, 0.55f), 500f, 360f, 640f, Color.White); val s = sub(p, 0.55f, 1f); if (s > 0f && s < 1f) at(500f + 140f * sin(s * 20f), 740f, -70f) { spoon(null) } }
    if (step == 3) clock(500f, 220f, 120f, p, 1f)
}

internal fun Stage.dryPaper() {
    val turn = seg(q(1), 0.1f, 0.9f); val down = if (wow) 0f else seg(q(2), 0.1f, 0.9f) * (1 - seg(q(3), 0f, 0.6f)); val dip = step >= 2
    val gx = 500f; val gy = if (dip) mix(270f, 560f, down) else 460f
    fun paper(x: Float, y: Float) { for (i in 0..6) dot(x + cos(i * 0.9f) * 62f, y + sin(i * 0.9f) * 46f, 44f, lerp(Color.White, Navy, 0.12f)); shape(oval(x, y, 92f, 68f), Color.White, shadow = 0f); line(Color(0xFFC9D4E2), 6f, x - 40f, y - 10f, x, y + 20f, x + 40f, y - 14f) }
    if (dip) basin(1f) {}
    at(gx, gy, 180f * (if (dip) 1f else turn)) { val g = glassPath(0f, 190f, 300f, 380f); glass(g) { val f = seg(q(0), 0.1f, 0.7f); paper(0f, mix(-330f, 116f, f)) }; if (step == 0) { val f = seg(p, 0.1f, 0.7f); if (f < 0.5f) paper(0f, mix(-330f, 116f, f)); at(0f, mix(-330f, 116f, f) - 80f - 260f * seg(p, 0.8f, 1f), 180f) { mitten() } } }
    if (dip && down > 0.35f) { d.drawRect(Fx.water, Offset(gx - 150f, mix(870f, 700f, 1f)), Size(300f, 56f), alpha = 0.0f); for (i in 0..5) d.drawCircle(Color.White, 10f, Offset(gx - 90f + i * 36f, gy + 60f + 24f * sin(t * 2 + i)), style = Stroke(4f)) }
    if (step == 2) hand(500f, gy - 330f, 1.1f, rot = 180f)
    if (wow) sparkles(gx, gy - 90f, 260f, 190f)
}

internal fun Stage.colourSpinner() {
    val cut = seg(q(0), 0f, 0.7f); val n = if (step == 0) 0f else q(1) * 6; val spin = if (step == 3) seg(p, 0.15f, 1f) else 0f; val a = if (step == 3) p * p * 2600f else if (wow) t * 900f else 0f; val white = if (wow) 0.88f else spin * 0.6f
    val y = 520f; val r = 330f
    if (step == 0 && p < 0.7f) shape(rect(130f, 150f, 740f, 740f, 10f), Color(0xFFFFF3DC))
    val pen = seg(q(2), 0.1f, 0.8f); if (step >= 2) at(500f, y) { shape(rect(-24f, mix(500f, 0f, pen), 48f, 360f, 6f), Fx.yellow); shape(poly(-24f, mix(500f, 0f, pen) + 360f, 24f, mix(500f, 0f, pen) + 360f, 0f, mix(500f, 0f, pen) + 420f), Color(0xFFFFE3BE)) }
    shape(oval(500f, y, r), Color.White); at(500f, y, a) { for (i in 0..5) { val f = sub(n, i.toFloat(), i + 1f); if (f > 0f) d.drawArc(lerp(Fx.rainbow[i], Color(0xFFF7F5EF), white), i * 60f - 90f, 60f * f, true, Offset(-r + 8f, -r + 8f), Size(2 * r - 16f, 2 * r - 16f)) }; if (step > 0 || p > 0.7f) for (i in 0..2) at(0f, 0f, i * 60f + 30f + 60f) { line(Navy.copy(alpha = 1 - white), 6f, -r + 10f, 0f, r - 10f, 0f) } }
    if (white > 0.3f) for (k in 0..2) d.drawArc(Fx.orange, t * 500f + k * 120f, 50f, false, Offset(500f - r - 44f, y - r - 44f), Size(2 * r + 88f, 2 * r + 88f), style = Stroke(16f, cap = StrokeCap.Round))
    if (step >= 2 && pen > 0.8f) shape(oval(500f, y, 28f), Fx.pink)
    if (step == 0 && p < 0.7f) { val g = rad(cut * 360f - 90f); scissors(500f + cos(g) * (r + 20f), y + sin(g) * (r + 20f), 1.1f, cut * 360f + 90f, abs(sin(t * 6))) }
    if (step == 1 && p < 1f) { val g = rad(n * 60f - 90f); at(500f + cos(g) * 200f, y + sin(g) * 200f, 30f) { shape(rect(-14f, -260f, 28f, 190f, 10f), Wood); shape(poly(-26f, -76f, 26f, -76f, 0f, 6f), Fx.rainbow[n.toInt().coerceAtMost(5)]) } }
}

internal fun Stage.paperHelicopter() {
    val c = Fx.orange; val cut = seg(q(1), 0f, 0.4f); val bend = if (step == 1) seg(p, 0.5f, 1f) else if (step > 1) 1f else 0f
    val fly = step >= 3; val f = if (step == 3) seg(p, 0.2f, 1f) * 0.6f else if (wow) (t * 0.2f + 0.3f) % 1f else 0f; val y = if (fly) mix(260f, 760f, f) else 500f; val spin = if (fly && (wow || p > 0.2f)) cos(t * 14f) else 1f
    if (step == 0 && p < 0.75f) shape(rect(250f, 120f, 500f, 740f, 8f), Color.White)
    at(if (fly) 500f + 30f * sin(t) else 500f, y, 0f, if (fly) 0.75f else 1f) {
        if (bend <= 0f) { shape(rect(-80f, -340f, 160f, 680f, 4f), c); if (cut > 0f) line(Navy, 6f, 0f, -340f, 0f, -340f + 320f * cut) }
        else { val u = 1 - bend; for (k in listOf(-1f, 1f)) shape(poly(0f, -20f, k * 80f * mix(0.2f, 1f, u) + k * 0f, -20f, k * mix(340f, 80f, u) * spin, mix(-110f, -340f, u), k * mix(300f, 0f, u) * spin, mix(-190f, -340f, u)), if (k > 0) c else lerp(c, Color.White, 0.35f)); shape(rect(-80f * mix(abs(spin), 1f, 0.45f), -26f, 160f * mix(abs(spin), 1f, 0.45f), 366f, 4f), c) }
        if (step >= 2) paperClip(0f, mix(560f, 340f, seg(q(2), 0f, 0.7f)), 0.9f, 180f)
    }
    if (step == 0) scissors(if (p < 0.4f) 430f else 590f, mix(860f, 160f, sub(p, 0f, 0.38f) * (if (p < 0.4f) 1f else 0f) + sub(p, 0.4f, 0.75f) * (if (p >= 0.4f) 1f else 0f)), 1.2f, 0f, abs(sin(t * 6)))
    if (step == 1 && p < 0.45f) scissors(500f, mix(90f, 440f, cut), 1.2f, 180f, abs(sin(t * 6)))
    if (step == 3 && p < 0.3f) hand(500f, 60f, 1.1f, rot = 180f)
    if (fly) for (i in 0..1) d.drawArc(Color(0xFF8CBFE0), t * 400f + i * 180f, 80f, false, Offset(230f, y - 200f), Size(540f, 130f), style = Stroke(12f, cap = StrokeCap.Round))
}

internal fun Stage.bendingWater() {
    if (step == 0) { jumper(540f, 560f, 2.3f); val r = 90f * sin(p * 60f); comb(500f + r, 480f, 1.4f, -12f); at(740f + r, 500f, -70f, 0.9f) { hand(0f, 40f, 1f) }; for (i in 0..5) if (hash(i) < p) { val x = 360f + i * 60f + r; val y = 380f + 30f * sin(t * 5 + i); line(Fx.yellow, 9f, x - 10f, y - 20f, x + 8f, y - 4f, x - 6f, y + 4f, x + 12f, y + 22f) }; return }
    shape(rect(120f, 830f, 760f, 60f, 28f), Color(0xFFDCE6EF)); tap(370f, 210f, 1.2f); val on = seg(q(1), 0.2f, 0.7f); val bend = if (wow) 1f else seg(q(2), 0.4f, 1f) * 0.75f; val x = 478f
    if (on > 0f) { val path = Path().apply { moveTo(x, 300f); if (on < 1f) lineTo(x, mix(300f, 830f, on)) else cubicTo(x, 460f, x + 170f * bend, 480f, x + 150f * bend, 620f).also { quadraticTo(x + 130f * bend, 740f, x + 110f * bend + 3f * sin(t * 9), 832f) } }
        d.drawPath(path, lerp(Fx.water, Navy, 0.25f), style = Stroke(30f, cap = StrokeCap.Round)); d.drawPath(path, Fx.water, style = Stroke(22f, cap = StrokeCap.Round)); if (on >= 1f) for (i in 0..5) { val f = (t * 2 + hash(i)) % 1f; dot(x + 110f * bend + (hash(i + 2) - 0.5f) * 170f * f, 826f - 60f * f * (1 - f) * 2, 8f, Fx.water) } }
    if (step >= 2) { val c = seg(q(2), 0f, 0.45f); val cx = mix(1200f, 800f, c); comb(cx + 20f, 500f, 1.15f, 90f + 180f - 180f); at(cx + 110f, 560f, -80f, 0.9f) { hand(0f, 60f, 1f) }; if (bend > 0.2f) for (i in 0..2) { val yy = 440f + i * 70f; line(Fx.yellow, 8f, cx - 90f, yy, cx - 104f, yy + 18f, cx - 88f, yy + 22f, cx - 102f, yy + 42f) } }
}

internal fun Stage.paperBridge() {
    books(170f, TABLE, 280f, 5); books(830f, TABLE, 280f, 5); val top = 568f; val fold = if (step == 2) seg(p, 0.1f, 0.9f) else if (step > 2) 1f else 0f
    fun fan(y: Float, amp: Float) { val p2 = Path().apply { moveTo(230f, y); for (i in 1..18) lineTo(230f + i * 30f, y - (if (i % 2 == 1) amp else 0f)); for (i in 18 downTo 0) lineTo(230f + i * 30f, y + 12f - (if (i % 2 == 1) amp else 0f)); close() }; shape(p2, Color.White) }
    when (step) {
        0 -> {}
        1 -> { val c = seg(p, 0f, 0.35f); val sag = seg(p, 0.55f, 0.8f); val y = mix(200f, top, c); d.drawPath(Path().apply { moveTo(210f, y); quadraticTo(500f, y + 460f * sag, 790f, y) }, Color(0xFF9FB0C6), style = Stroke(20f)); d.drawPath(Path().apply { moveTo(210f, y); quadraticTo(500f, y + 460f * sag, 790f, y) }, Color.White, style = Stroke(13f)); if (p > 0.35f) coin(500f, mix(160f, top - 26f, seg(p, 0.35f, 0.55f)) + 230f * sag, 50f, Fx.yellow, 0.45f) }
        2 -> { fan(360f, 60f * fold); for (k in listOf(-1f, 1f)) at(500f + k * 320f, 380f, k * -90f, 0.9f) { hand(0f, 0f, 1f) } }
        else -> { val y = if (step == 3) mix(360f, top - 6f, seg(p, 0f, 0.3f)) else top - 6f; fan(y, 60f); val n = if (wow) 9 else (sub(p, 0.35f, 1f) * 7).toInt(); for (i in 0 until n) coin(330f + (i % 6) * 68f + (i / 6) * 60f, y - 72f - (i / 6) * 30f, 44f, listOf(Fx.yellow, Copper, Steel)[i % 3], 0.42f); if (step == 3 && n < 7 && p > 0.35f) { val f = (sub(p, 0.35f, 1f) * 7) % 1f; coin(330f + (n % 6) * 68f, mix(150f, y - 72f, f * f), 44f, listOf(Fx.yellow, Copper, Steel)[n % 3], 0.42f) } }
    }
    if (step == 0) { val f = 1 - seg(p, 0f, 0.7f); if (f > 0f) for (x in listOf(170f, 830f)) at(0f, -500f * f) { books(x, 400f, 280f, 2) }; if (p > 0.7f) { line(Fx.orange, 12f, 340f, 700f, 660f, 700f); line(Fx.orange, 12f, 370f, 670f, 340f, 700f, 340f, 700f, 370f, 730f); line(Fx.orange, 12f, 630f, 670f, 660f, 700f, 660f, 700f, 630f, 730f) } }
    if (wow) sparkles(500f, 480f, 320f, 130f)
}

internal fun Stage.saltCrystals() {
    if (step == 0) { glass(glassPath(500f, TABLE, 420f, 520f)) { liquid(500f, 220f, 470f, 860f, Fx.water); for (i in 0 until 60) { val a = t * 3f + i; dot(500f + cos(a) * 150f * hash(i), 840f - hash(i + 4) * 340f, 6f * (1 - 0.5f * p), Color.White, 0.9f) } }; spoonful(sub(p, 0f, 0.35f), 500f, 270f, 470f, Color.White); spoonful(sub(p, 0.3f, 0.65f), 500f, 270f, 470f, Color.White); val s = sub(p, 0.62f, 1f); if (s > 0f && s < 1f) at(500f + 90f * sin(s * 22f), 720f, -72f) { spoon(null) }; return }
    val dry = if (wow) 1f else seg(q(2), 0.1f, 1f); shape(rect(110f, 330f, 780f, 520f, 50f), Fx.green); shape(rect(160f, 375f, 680f, 430f, 10f), Color(0xFF36406E))
    val f = level(q(1)); if (f > 0f && dry < 1f) d.drawOval(Fx.water, Offset(500f - 300f * f, 590f - 180f * f), Size(600f * f, 360f * f), alpha = 0.6f * (1 - dry))
    if (step >= 2) for (i in 0 until 64) { if (hash(i + 70) > dry) continue; val a = i * 2.4f; val r = kotlin.math.sqrt(i / 64f); val x = 500f + cos(a) * r * 285f; val y = 590f + sin(a) * r * 170f; val s = (12f + 20f * hash(i)) * (if (wow) 1f else dry); at(x, y, 45f * hash(i + 9)) { shape(rect(-s, -s, s * 2, s * 2, 3f), Color(0xFFF2FAFF), shadow = 0f); line(Color(0xFFA9CFE6), 4f, -s, -s, s, s); line(Color(0xFFA9CFE6), 4f, s, -s, -s, s) } }
    pour(q(1), 500f, 250f, 590f, Fx.water) { water() }
    if (step == 2) { dayAndNight(810f, 180f, 120f, p); for (i in 0..4) { val k = (t * 0.5f + hash(i)) % 1f; line(Color(0xFF8CBFE0).copy(alpha = (1 - k) * (1 - dry)), 11f, 320f + i * 90f, 560f - 240f * k, 340f + i * 90f, 530f - 240f * k, 320f + i * 90f, 500f - 240f * k) } }
    if (wow) sparkles(500f, 590f, 240f, 140f, 14)
}

internal fun Stage.appleGuard() {
    val time = if (wow) 1f else seg(q(2), 0.1f, 1f); val y = 610f
    if (step == 0) { shape(rect(130f, 760f, 740f, 60f, 20f), Wood); val s = seg(p, 0.5f, 0.9f); if (p < 0.5f) at(500f, 600f, 0f, 1.5f) { need2(Need.Apple) } else { appleSlice(500f - 190f * s, 690f, 1.35f, 0f); appleSlice(500f + 190f * s, 690f, 1.35f, 0f) }; val k = seg(p, 0.15f, 0.5f) * (1 - seg(p, 0.6f, 0.9f)); at(500f, mix(90f, 560f, k), 0f) { shape(poly(-24f, -210f, 30f, -210f, 30f, 120f, -24f, 60f), Steel); shape(rect(-20f, -350f, 46f, 150f, 14f), Navy) }; return }
    plate(500f, y, 410f, Color(0xFFBFE3F2)); appleSlice(310f, y - 20f, 1.25f, 0f); appleSlice(690f, y - 20f, 1.25f, time)
    if (step >= 1) halfLemon(if (step == 1) 310f + 90f * sin(p * 30f) else 310f, if (step == 1) y - 50f + 20f * sin(p * 18f) - 200f * seg(p, 0.9f, 1f) else y - 200f, if (step == 1) 80f else 58f)
    if (step == 1) for (i in 0..4) { val f = (t + i / 5f) % 1f; dot(230f + i * 40f, y + 50f * f, 7f, Fx.yellow, 1 - f) }
    if (step == 2) clock(500f, 200f, 130f, p)
    if (wow) sparkles(310f, y, 180f, 130f)
}

internal fun Stage.pineCone() {
    val wet = if (wow) 1f else seg(q(2), 0.1f, 1f); val c = seg(q(0), 0f, 0.6f)
    cone(230f, mix(-200f, 700f, c), 1.35f, 1f)
    val y = if (step == 0) mix(-200f, 700f, seg(q(0), 0.2f, 0.8f)) else if (step == 1) mix(300f, 680f, seg(p, 0.1f, 0.7f)) else 680f
    if (step >= 1) { if (!wow) bowl(690f, TABLE, 560f, 420f) { d.drawRect(Fx.water, Offset(380f, 520f), Size(640f, 360f)); cone(690f, y, 1.2f, 1 - wet); d.drawRect(Fx.water, Offset(380f, 520f), Size(640f, 360f), alpha = 0.35f); if (step == 2) bubbles(8, 690f, 160f, 800f, 530f) } else { cone(690f, 700f, 1.35f, 0f); for (i in 0..3) { val f = (t * 0.9f + i / 4f) % 1f; drop(630f + i * 40f, mix(790f, 850f, f), 10f * (1 - f) + 3f, Fx.blue) } } }
    if (step == 0) cone(690f, y, 1.35f, 1f); if (step == 1) above(440f) { cone(690f, y, 1.2f, 1f) }
    if (step == 0) sun(500f, 200f, 90f)
    if (step == 2) clock(690f, 230f, 120f, p)
    if (wow) { sun(230f, 260f, 90f); at(690f, 260f, 0f, 0.8f) { foam(0f, 0f, 0.9f) }; for (i in 0..5) { val f = (t * 0.9f + hash(i)) % 1f; drop(590f + i * 40f, mix(330f, 470f, f), 10f, Fx.blue) } }
}

internal fun Stage.sundial() {
    shape(oval(500f, 1010f, 720f, 420f), Color(0xFF8FD18A)); val day = if (step == 2) p else if (wow) 0.5f - 0.5f * cos(t * 0.8f) else 0f; val a = rad(mix(200f, 340f, day)); val sx = 500f + cos(a) * 365f; val sy = 420f + sin(a) * 330f
    sun(sx, sy + 40f, 78f); val c = seg(q(0), 0f, 0.7f)
    fun tip(f: Float): Offset { val b = rad(mix(200f, 340f, f)); return Offset(500f - cos(b) * 380f, 800f - sin(b) * -20f + 70f * abs(cos(b)) * -1f + 90f) }
    val e = tip(day); if (c > 0.9f) line(Navy.copy(alpha = 0.35f), 30f, 500f, 740f, e.x, e.y)
    for (i in 0..5) { val f = i / 5f; val show = if (step == 1) (i == 0 && p > 0.4f) else if (step == 2) p >= f - 0.01f || i == 0 else wow; if (show) { val o = tip(f); shape(oval(o.x, if (step == 1) mix(300f, o.y, seg(p, 0.4f, 0.8f)) else o.y, 44f, 30f), if (i % 2 == 0) Color.White else Steel) } }
    pot(500f, 790f, 0.95f); at(0f, -500f * (1 - c)) { line(lerp(Fx.brown, Navy, 0.3f), 32f, 500f, 640f, 506f, 360f); line(Fx.brown, 22f, 500f, 640f, 506f, 360f) }
}
