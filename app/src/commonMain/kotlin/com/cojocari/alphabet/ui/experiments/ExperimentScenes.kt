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

/**
 * Draws one moment of an experiment. Steps are counted from 0 in the order of [ExpText.steps]; the page after the
 * last one is "Wow!". q(i) is how far step i has got, so every scene is a plain function of where we are.
 */
internal fun Stage.scene(e: Exp) = when (e) {
    Exp.LavaLamp -> lavaLamp(); Exp.Volcano -> volcano(); Exp.MagicMilk -> magicMilk(); Exp.WalkingWater -> walkingWater()
    Exp.FloatingEgg -> floatingEgg(); Exp.RunawayPepper -> runawayPepper(); Exp.RainCloud -> rainCloud(); Exp.CandyRainbow -> candyRainbow()
    Exp.BalloonRocket -> balloonRocket(); Exp.MagicBalloon -> magicBalloon(); Exp.Oobleck -> oobleck(); Exp.DancingRaisins -> dancingRaisins()
    Exp.CupPhone -> cupPhone(); Exp.SecretMessage -> secretMessage(); Exp.ColourTower -> colourTower(); Exp.BouncyEgg -> bouncyEgg()
    Exp.PaperFlowers -> paperFlowers(); Exp.IceFishing -> iceFishing(); Exp.Catapult -> catapult(); Exp.BubbleSnake -> bubbleSnake()
    Exp.OrangeVest -> orangeVest(); Exp.BottleTornado -> bottleTornado(); Exp.GlassMusic -> glassMusic(); Exp.ButterJar -> butterJar()
    Exp.FoilBoat -> foilBoat(); Exp.PaperButterflies -> paperButterflies(); Exp.CabbageColours -> cabbageColours(); Exp.UpsideDownWater -> upsideDownWater()
    Exp.MagnetFishing -> magnetFishing(); Exp.ColourFlower -> colourFlower(); Exp.JumpingRice -> jumpingRice(); Exp.BouncyBubble -> bouncyBubble()
    Exp.IceDig -> iceDig(); Exp.GlassRainbow -> glassRainbow(); Exp.RampRace -> rampRace(); Exp.SoapBoat -> soapBoat()
    Exp.MarkerColours -> markerColours(); Exp.BeanSprout -> beanSprout(); Exp.MagicArrow -> magicArrow(); Exp.Parachute -> parachute()
    Exp.ShinyCoins -> shinyCoins(); Exp.DryPaper -> dryPaper(); Exp.ColourSpinner -> colourSpinner(); Exp.PaperHelicopter -> paperHelicopter()
    Exp.BendingWater -> bendingWater(); Exp.PaperBridge -> paperBridge(); Exp.SaltCrystals -> saltCrystals(); Exp.AppleGuard -> appleGuard()
    Exp.PineCone -> pineCone(); Exp.Sundial -> sundial()
}

/** How far "Wow!" has got. */
private val Stage.w get() = if (wow) p else 0f

/** A see-through dish seen from the side, full of water, for things that float and sink. */
internal fun Stage.basin(water: Float, inside: () -> Unit) = glass(rect(110f, 430f, 780f, 430f, 60f)) {
    liquid(500f, 420f, mix(870f, 540f, water), 870f, Fx.water, 0.75f); inside()
}

private fun Stage.lavaLamp() {
    val fill = sub(q(0), 0f, 0.6f); val tint = sub(q(0), 0.6f, 1f); val top = mix(860f, 470f, level(fill)); val oil = level(q(1))
    glass(glassPath(500f, TABLE, 400f, 610f)) {
        liquid(500f, 210f, mix(top, 370f, oil), top + 8f, Fx.oil)
        liquid(500f, 210f, top, 860f, lerp(Fx.water, Color(0xFFEF5B7C), tint))
        val go = seg(q(2), 0.45f, 0.75f)
        if (go > 0f) for (i in 0..9) {
            val f = (t * (0.13f + hash(i) * 0.06f) + hash(i + 40)) % 1f
            val down = f < 0.35f
            val y = if (down) mix(455f, 830f, f / 0.35f) else mix(830f, 455f, (f - 0.35f) / 0.65f)
            val x = 500f + (hash(i + 7) - 0.5f) * 270f + sin(t * 1.5f + i) * 8f
            val r = (15f + hash(i + 2) * 22f) * go
            shape(oval(x, y, r, r * 1.12f), Fx.oil, shadow = 0f)
            if (down) for (k in 0..3) dot(x + (hash(k + i) - 0.5f) * r * 1.3f, y + r * 0.6f + k * 4f, 4.5f, Color.White)
        }
        for (i in 0 until 40) dot(320f + hash(i) * 360f, 856f - hash(i + 3) * 12f, 6f, Color.White, go)
    }
    pour(fill, 500f, 215f, top, Fx.water) { water() }
    drops(tint, listOf(440f, 520f, 580f), 200f, 470f, listOf(Color(0xFFE0315B)))
    pour(q(1), 500f, 215f, mix(470f, 370f, oil), Fx.oil) { oil() }
    sprinkle(q(2), 500f, 150f, 380f, 260f, Color.White, 34) { salt() }
}

private fun Stage.volcano() {
    val up = seg(q(0), 0f, 0.8f); val go = if (step == 3) seg(p, 0.35f, 1f) else w.coerceAtLeast(if (wow) 0.6f else 0f)
    shape(rect(90f, 836f, 820f, 40f, 20f), Fx.green)
    val peak = mix(800f, 440f, up)
    shape(Path().apply { moveTo(150f, 846f); cubicTo(260f, mix(846f, 760f, up), 370f, mix(846f, 560f, up), 420f, peak); lineTo(580f, peak); cubicTo(630f, mix(846f, 560f, up), 740f, mix(846f, 760f, up), 850f, 846f); close() }, Fx.brown)
    for (i in 0..5) if (up > 0.7f) line(lerp(Fx.brown, Navy, 0.25f), 9f, 270f + i * 86f, 800f - (i % 2) * 90f, 290f + i * 86f, 770f - (i % 2) * 90f, 316f + i * 86f, 800f - (i % 2) * 90f)
    shape(oval(500f, peak, 82f, 24f), Color.White); shape(oval(500f, peak, 64f, 16f), lerp(Color.White, Fx.red, maxOf(q(2), go)), shadow = 0f)
    val foam = Color(0xFFF0483E)
    if (go > 0f) {
        for (s in 0..4) {
            val len = go * (0.75f + 0.25f * hash(s)); val side = (s - 2) / 2f
            for (k in 0..11) {
                val f = k / 11f; if (f > len) continue
                val x = 500f + side * (56f + 250f * f * f + 40f * f) + sin(t * 2 + k + s) * 4f; val y = peak + 8f + f * 360f
                shape(oval(x, y, 34f - 7f * f + 4f * sin(t * 5 + k * 2 + s)), lerp(foam, Color(0xFFFFA24D), hash(k + s) * 0.5f), shadow = 0f)
            }
        }
        for (i in 0..13) { val f = (t * 0.9f + hash(i)) % 1f; val vx = (hash(i + 8) - 0.5f) * 420f; dot(500f + vx * f, peak - 20f - go * 420f * f * (1.15f - f) * 2f, 12f + 12f * hash(i + 5), lerp(foam, Fx.yellow, hash(i + 2)), 1f - f * 0.5f) }
        for (i in -1..1) shape(oval(500f + i * 46f, peak - 14f + 6f * sin(t * 6 + i), 42f), foam, shadow = 0f)
    }
    spoonful(q(1), 500f, 330f, peak, Color.White)
    pour(sub(q(2), 0f, 0.55f), 500f, 300f, peak, Color(0xFF7ED3A0), 14f) { soap() }
    drops(sub(q(2), 0.55f, 1f), listOf(490f, 510f), 240f, peak, listOf(Fx.red))
    if (step == 3) pour(sub(p, 0f, 0.6f), 500f, 270f, peak, Color(0xFFF1EBC4)) { vinegar() }
}

private fun Stage.magicMilk() {
    plate(500f, 560f, 400f, Color(0xFF9ED7EC))
    val fill = level(q(0))
    if (fill > 0f) shape(oval(500f, 560f, 330f * fill, 284f * fill), Fx.milk, shadow = 0f)
    val cs = listOf(Fx.red, Fx.yellow, Fx.blue, Fx.green)
    val n = drops(q(1), listOf(440f, 560f, 450f, 555f), 210f, 560f, cs)
    val run = if (wow) 0.6f + 0.4f * p else seg(q(3), 0.45f, 1f) * 0.6f
    if (n > 0) inside(oval(500f, 560f, 326f, 280f)) {
        for (i in 0 until n) {
            val a0 = i * PI.toFloat() / 2 + 0.7f
            if (run <= 0f) shape(oval(500f + cos(a0) * 70f, 560f + sin(a0) * 60f, 52f, 46f), cs[i], shadow = 0f)
            else for (ring in 0..1) for (k in 0..13) {
                val f = k / 13f; val a = a0 + ring * 0.75f + f * 2.3f * run + t * 0.22f * run; val r = 70f + f * 240f * run
                val c = if (ring == 0) cs[i] else lerp(cs[i], cs[(i + 1) % 4], 0.5f)
                dot(500f + cos(a) * r, 560f + sin(a) * r * 0.86f, (44f - 22f * f) * (1f - 0.35f * ring) + 5f * sin(t * 2 + k), c, 0.9f)
            }
        }
    }
    if (step == 2) { shape(rect(690f, 790f, 230f, 90f, 40f), Color(0xFF7ED3A0)); at(mix(900f, 800f, seg(p, 0f, 0.4f)), mix(480f, 660f, seg(p, 0f, 0.4f)) - 200f * seg(p, 0.75f, 1f), 18f) { bud(if (p > 0.45f) Color(0xFF7ED3A0) else Color.White) } }
    pour(q(0), 500f, 270f, 560f, Fx.milk, 30f) { at(0f, 130f, 0f, 1.1f) { milkCarton(0f, 0f, 1f) } }
    if (step == 3) { val c = seg(p, 0f, 0.4f); at(500f + 330f * (1 - c) + 30f, 560f - 420f * (1 - c) - 140f, 14f) { bud(Color(0xFF7ED3A0)) } }
}

private fun Stage.walkingWater() {
    val fill = level(q(0)); val dye = seg(q(1), 0.4f, 1f); val mid = if (wow) mix(0.45f, 1f, p) else seg(q(3), 0.2f, 1f) * 0.45f
    val climb = seg(q(3), 0f, 0.35f)
    val xs = listOf(200f, 500f, 800f); val full = 610f - 0f
    val side = mix(860f, full + 100f * mid, fill)
    for (i in 0..2) glass(glassPath(xs[i], TABLE, 250f, 390f)) {
        if (i == 1) liquid(500f, 130f, mix(860f, 710f, mid), 860f, Fx.green) else liquid(xs[i], 130f, side, 860f, lerp(Fx.water, if (i == 0) Fx.blue else Fx.yellow, dye))
    }
    if (step == 0) { pour(sub(p, 0f, 0.55f), 200f, 420f, side, Fx.water) { water() }; pour(sub(p, 0.45f, 1f), 800f, 420f, side, Fx.water) { water() } }
    drops(q(1), listOf(200f, 205f, 800f, 795f), 370f, 610f, listOf(Fx.blue, Fx.blue, Fx.yellow, Fx.yellow))
    val drop = (1 - seg(q(2), 0f, 0.7f)) * -420f
    if (step >= 2) for (k in 0..1) {
        val a = if (k == 0) 220f else 780f; val b = if (k == 0) 455f else 545f; val c = if (k == 0) Fx.blue else Fx.yellow
        fun strip(col: Color, from: Float, to: Float, width: Float) { val m = Path(); var on = false
            for (i in 0..30) { val f = i / 30f; if (f < from || f > to) continue
                val x = mix(a, b, seg(f, 0.3f, 0.7f)); val y = drop + if (f < 0.3f) mix(770f, 440f, f / 0.3f) else if (f > 0.7f) mix(440f, 690f, (f - 0.7f) / 0.3f) else 440f - 70f * sin((f - 0.3f) / 0.4f * PI.toFloat())
                if (on) m.lineTo(x, y) else { m.moveTo(x, y); on = true } }
            d.drawPath(m, col, style = Stroke(width, cap = StrokeCap.Butt, join = StrokeJoin.Round)) }
        strip(Color(0xFFB9C6D6), 0f, 1f, 54f); strip(Color.White, 0f, 1f, 46f)
        if (climb > 0f) { strip(lerp(c, Color.White, 0.25f), 0f, climb * 0.6f, 46f); if (climb > 0.95f) strip(lerp(c, Color.White, 0.25f), 0.55f, 1f, 46f) }
    }
    if (step == 3) clock(500f, 190f, 105f, p)
    if (wow) sparkles(500f, 760f, 130f, 110f, 6)
}

private fun Stage.floatingEgg() {
    val f1 = level(sub(q(0), 0f, 0.55f)); val f2 = level(sub(q(0), 0.45f, 1f)); val salt = q(1)
    for (i in 0..1) glass(glassPath(if (i == 0) 270f else 730f, TABLE, 360f, 520f)) {
        val x = if (i == 0) 270f else 730f
        liquid(x, 190f, mix(860f, 450f, if (i == 0) f1 else f2), 860f, if (i == 0) Fx.water else lerp(Fx.water, Color(0xFFC9E6EE), salt))
        if (i == 1 && salt > 0f) for (k in 0 until 40) { val s = seg(salt, 0.5f, 1f); dot(x + sin(t * 3 * (1 - s) + k * 2.4f) * 140f * hash(k), 850f - hash(k + 4) * 380f * salt, 5f, Color.White, 0.9f) }
        if (i == 0 && step == 2) egg(270f, mix(120f, 775f, seg(p, 0.1f, 0.85f)), 66f)
        if (i == 0 && step == 3 && p < 0.15f) egg(270f, 775f, 66f)
        if (i == 1 && (wow || (step == 3 && p > 0.75f))) egg(730f, 480f + 10f * sin(t * 2f), 66f, rot = 6f * sin(t * 1.4f))
        if (i == 0 && step == 2 && p > 0.4f) bubbles(5, 270f, 90f, 740f, 460f)
    }
    if (step == 2) above(340f) { egg(270f, mix(120f, 775f, seg(p, 0.1f, 0.85f)), 66f) }
    if (step == 0) { pour(sub(p, 0f, 0.55f), 270f, 270f, mix(860f, 450f, f1), Fx.water) { water() }; pour(sub(p, 0.45f, 1f), 730f, 270f, mix(860f, 450f, f2), Fx.water) { water() } }
    if (step == 1) { spoonful(sub(p, 0f, 0.32f), 730f, 250f, 470f, Color.White); spoonful(sub(p, 0.3f, 0.62f), 730f, 250f, 470f, Color.White)
        val s = sub(p, 0.62f, 1f); if (s > 0f && s < 1f) at(730f + 80f * sin(s * 25f), 760f, -72f) { spoon(null) } }
    if (step == 3 && p in 0.15f..0.75f) { val m = sub(p, 0.15f, 0.75f); egg(mix(270f, 730f, seg(m, 0.3f, 0.75f)), if (m < 0.3f) mix(775f, 190f, seg(m, 0f, 0.3f)) else if (m > 0.75f) mix(190f, 480f, seg(m, 0.75f, 1f)) else 190f, 66f) }
    if (wow) sparkles(730f, 470f, 150f, 130f)
}

private fun Stage.runawayPepper() {
    shape(oval(500f, 560f, 400f, 344f), Color(0xFFFFA658)); val f = level(q(0)); shape(oval(500f, 560f, 340f, 292f), lerp(Color.White, Navy, 0.06f), shadow = 0f)
    if (f > 0f) dot(0f, 0f, 0f, Navy).also { shape(oval(500f, 560f, 336f * f, 288f * f), Fx.water, shadow = 0f) }
    val run = if (wow) 1f else seg(q(3), 0.5f, 0.72f)
    val shown = q(1)
    for (i in 0 until 130) { if (hash(i + 90) * 0.7f + 0.2f > shown) continue
        val a = i * 2.39996f; val r0 = kotlin.math.sqrt(i / 130f) * 0.9f; val r = mix(r0, 0.93f + 0.05f * hash(i), run)
        dot(500f + cos(a) * r * 326f + 3f * sin(t + i), 560f + sin(a) * r * 278f, 5f + 5f * hash(i + 3), if (i % 5 == 0) Fx.brown else Navy) }
    if (run > 0f && run < 1f) d.drawOval(Color.White, Offset(500f - 326f * run, 560f - 278f * run), Size(652f * run, 556f * run), style = Stroke(10f))
    pour(q(0), 500f, 250f, 560f, Fx.water) { water() }
    sprinkle(q(1), 500f, 120f, 560f, 460f, Navy, 40, 7f) { pepper() }
    if (step == 2) { val c = seg(p, 0f, 0.3f); at(560f, mix(1100f, 480f, c), 0f, 1.5f) { mitten(if (p > 0.72f) Color(0xFF7ED3A0) else null) }; val dq = sub(p, 0.3f, 1f); drops(dq, listOf(560f), 200f, 470f, listOf(Color(0xFF7ED3A0))) }
    if (step >= 3) { val c = seg(q(3), 0f, 0.48f) * (1 - seg(w, 0.1f, 0.5f)); if (c > 0.01f) at(mix(980f, 510f, c), mix(1100f, 560f, c), -10f, 1.4f) { mitten(Color(0xFF7ED3A0)) } }
    if (wow) sparkles(500f, 560f, 200f, 170f)
}

private fun Stage.rainCloud() {
    val f = level(q(0)); val top = mix(860f, 430f, f); val cloud = seg(q(1), 0.2f, 0.9f); val rain = if (wow) 1f else seg(q(2), 0.55f, 1f) * 0.6f
    glass(glassPath(500f, TABLE, 480f, 610f, 1f)) {
        liquid(500f, 240f, top, 860f, lerp(Fx.water, Color(0xFF6DB6E4), rain * 0.5f))
        if (rain > 0f) for (i in 0..11) { val k = (t * 0.16f + hash(i)) % 1f; val x = 310f + i * 34f + 14f * sin(k * 6 + i); val y = 470f + k * 390f * rain
            line(Fx.blue.copy(alpha = 0.55f * (1 - k)), 12f, x, 460f, x + 8f * sin(i * 2f), (460f + y) / 2, x, y); dot(x, y, 15f * (1 - k * 0.4f), Fx.blue, 1f - k * k) }
    }
    if (cloud > 0f) { at(500f, 420f, 0f, 1.05f * cloud) { foam(0f, 0f, 1f) } }
    val n = drops(q(2), listOf(400f, 520f, 600f, 450f, 560f), 130f, 360f, listOf(Fx.blue))
    for (i in 0 until n) shape(oval(listOf(400f, 520f, 600f, 450f, 560f)[i], listOf(385f, 340f, 390f, 420f, 425f)[i], 34f, 24f), Fx.blue, shadow = 0f)
    pour(q(0), 500f, 205f, top, Fx.water) { water() }
    if (step == 1 && p < 0.98f) at(500f, mix(-60f, 210f, seg(p, 0f, 0.2f)) - 300f * seg(p, 0.9f, 1f), 180f, 1.1f) { shape(rect(-60f, -20f, 120f, 210f, 22f), Fx.pink); shape(rect(-34f, -60f, 68f, 46f, 12f), Color.White); shape(rect(-60f, 60f, 120f, 60f, 4f), Color.White, shadow = 0f) }
}

private fun Stage.candyRainbow() {
    plate(500f, 560f, 410f); val n = 24; val water = level(q(1)); val go = if (wow) 1f else seg(q(2), 0.1f, 1f) * 0.8f
    if (water > 0f) shape(oval(500f, 560f, 320f * water, 276f * water), lerp(Fx.water, Color.White, 0.55f), shadow = 0f)
    if (go > 0f) for (i in 0 until n) { val a = i * 2 * PI.toFloat() / n; val h = PI.toFloat() / n * 1.02f; val ri = mix(0.98f, 0.06f, go) + 0.02f * sin(t * 1.4f + i)
        d.drawPath(Path().apply { moveTo(500f + cos(a - h) * 312f, 560f + sin(a - h) * 268f); lineTo(500f + cos(a + h) * 312f, 560f + sin(a + h) * 268f); lineTo(500f + cos(a + h * 0.8f) * 312f * ri, 560f + sin(a + h * 0.8f) * 268f * ri); lineTo(500f + cos(a - h * 0.8f) * 312f * ri, 560f + sin(a - h * 0.8f) * 268f * ri); close() }, Fx.rainbow[i % 6], alpha = 0.8f) }
    for (i in 0 until n) { val s = seg(q(0), i / 30f, i / 30f + 0.2f); if (s <= 0f) continue; val a = i * 2 * PI.toFloat() / n; candy(500f + cos(a) * 316f, mix(100f, 560f + sin(a) * 272f, s), 36f, lerp(Fx.rainbow[i % 6], Color.White, 0.35f * go)) }
    pour(q(1), 500f, 270f, 560f, Fx.water) { warm() }
    if (wow) sparkles(500f, 560f, 400f, 340f, 10)
}

private fun Stage.balloonRocket() {
    val y = 330f; val zoom = if (wow) (t * 0.55f) % 1.5f else seg(q(3), 0.4f, 1f)
    for (x in listOf(90f, 910f)) { shape(rect(x - 16f, 250f, 32f, 600f, 10f), Wood); shape(rect(x - 70f, 610f, 140f, 34f, 10f), Wood); for (k in listOf(-56f, 56f)) shape(rect(x + k - 12f, 640f, 24f, 214f, 8f), Wood) }
    val pull = seg(q(0), 0.45f, 0.9f); line(Fx.red, 8f, 90f, y, 500f, y + 90f * (1 - pull), mix(200f, 910f, seg(q(0), 0.1f, 0.6f)), y)
    val sx = mix(250f, 780f, zoom.coerceAtMost(1f)); val sy = y + if (q(0) < 1f) 45f * (1 - pull) else 0f
    if (q(0) > 0.3f) { shape(rect(sx - 80f, sy - 15f, 160f, 30f, 8f), Color.White); for (i in 0..3) shape(rect(sx - 70f + i * 40f, sy - 15f, 18f, 30f, 2f), Fx.blue, shadow = 0f) }
    if (step >= 1) {
        val size = if (step == 1) mix(34f, 118f, seg(p, 0.1f, 0.9f)) else mix(118f, 70f, zoom.coerceAtMost(1f))
        val near = seg(q(2), 0f, 0.5f)
        val bx = if (step >= 2) mix(470f, sx + 10f, near) else 500f; val by = if (step >= 2) mix(600f, y + 26f + size * 0.98f, near) else 600f
        balloon(bx, by, size, Fx.red, 90f)
        val kx = bx - size * 1.4f
        if (step < 3 || (step == 3 && p < 0.4f)) at(kx - 6f, by + 6f, 68f, 0.62f) { mitten() }
        else if (zoom < 1.05f) for (i in 0..7) { val f = (t * 2.2f + hash(i)) % 1f; line(Color(0xFF9CCBE4), 9f, kx - 10f - f * 130f, by + (hash(i + 4) - 0.5f) * 90f * (0.3f + f), kx - 50f - f * 130f, by + (hash(i + 4) - 0.5f) * 110f * (0.3f + f)) }
        if (step >= 2 && q(2) > 0.55f) for (k in listOf(-44f, 44f)) shape(rect(sx + k - 14f, sy - 20f, 28f, 74f, 3f), Fx.yellow, shadow = 2f)
    }
    if (step == 3 && p < 0.4f) { val n = 3 - (p / 0.134f).toInt().coerceAtMost(2); for (i in 0 until n) shape(oval(430f + i * 70f, 150f, 26f), listOf(Fx.green, Fx.yellow, Fx.red)[i]) }
}

private fun Stage.magicBalloon() {
    val top = mix(860f, 740f, level(q(0))); val on = seg(q(2), 0f, 0.7f); val lift = if (wow) 1f else seg(q(3), 0f, 0.3f); val blow = if (wow) mix(0.75f, 1f, p) else seg(q(3), 0.4f, 1f) * 0.75f
    clearBottle(400f, TABLE, 270f, 520f, false) {
        liquid(400f, 140f, top, 860f, Color(0xFFF1EBC4))
        if (lift > 0.4f) { bubbles(22, 400f, 220f, 850f, 560f, 13f, speed = 0.9f); for (i in 0..9) if (blow < 0.9f) { val f = (t * 1.6f + hash(i)) % 1f; dot(400f + (hash(i + 2) - 0.5f) * 50f, mix(360f, 740f, f), 6f, Color.White, 1 - blow) } ; for (i in 0..8) shape(oval(280f + i * 30f, top - 10f + 6f * sin(t * 5 + i), 24f), Color(0xFFFFFBE6), shadow = 0f) }
    }
    val y = mix(120f, 345f, on)
    if (step >= 1) when {
        blow > 0.03f -> { val r = 40f + 95f * blow; balloon(400f, 345f - r * 1.25f, r, Fx.red); shape(rect(350f, 322f, 100f, 40f, 12f), Fx.red, shadow = 3f) }
        else -> { // hanging to the side with the powder in it, then lifted
            val hx = if (step == 1) 700f else 400f; val hy = if (step == 1) 420f else y
            at(hx, hy, mix(if (step == 1) 180f else 128f, 0f, lift)) { shape(Path().apply { moveTo(-46f, 14f); lineTo(-40f, -50f); cubicTo(-84f, -120f, -70f, -220f, 0f, -220f); cubicTo(70f, -220f, 84f, -120f, 40f, -50f); lineTo(46f, 14f); close() }, Fx.red); shape(rect(-50f, -8f, 100f, 28f, 12f), Fx.red, shadow = 0f) }
            if (step == 2 && on > 0.9f) shape(rect(350f, 322f, 100f, 40f, 12f), Fx.red, shadow = 3f)
        }
    }
    pour(q(0), 400f, 300f, top, Color(0xFFF1EBC4), 16f) { vinegar() }
    spoonful(sub(q(1), 0f, 0.5f), 700f, 330f, 430f, Color.White); spoonful(sub(q(1), 0.5f, 1f), 700f, 330f, 430f, Color.White)
    if (step == 3) at(462f, 440f, -80f, 0.8f) { mitten() }
    if (wow) sparkles(400f, 160f, 230f, 170f)
}

private fun Stage.oobleck() {
    val goo = Color(0xFF9BE0B4); val powder = seg(q(0), 0.2f, 0.9f); val wet = seg(q(1), 0.3f, 1f)
    val tapping = step == 2 || (wow && p < 0.5f); val beat = if (tapping) abs(sin(t * 5f)) else 0f; val sink = if (step == 3) seg(p, 0.1f, 0.9f) else if (wow) seg(p, 0.55f, 1f) else 0f
    bowl(500f, TABLE, 760f, 400f) { liquid(500f, 400f, mix(860f, mix(600f, 580f, wet), powder), 860f, lerp(Color.White, goo, wet), ripple = if (wet > 0f) 2f else 12f) }
    if (q(0) > 0f && step == 0) at(500f, 270f, mix(0f, 130f, seg(p, 0.1f, 0.3f)), 1f) { shape(rect(-84f, -112f, 168f, 230f, 16f), Fx.yellow); shape(rect(-84f, -112f, 168f, 50f, 12f), Fx.green, shadow = 0f) }
    if (step == 0) for (i in 0 until 40) { val f = (t * 1.4f + hash(i)) % 1f; if (p in 0.3f..0.95f) dot(570f + (hash(i + 3) - 0.5f) * 120f, mix(350f, 620f, f), 9f, Color.White) }
    if (step == 1) { pour(sub(p, 0f, 0.6f), 500f, 330f, 600f, Fx.water) { water() }; val s = sub(p, 0.55f, 1f); if (s > 0f) at(500f + 150f * cos(s * 18f), 500f, 180f, 1f) { hand(0f, -60f, 1.1f) } }
    if (tapping || sink > 0f) {
        val tip = if (tapping) 576f - 120f * beat else 576f + 170f * sink
        inside(Path().apply { addRect(Rect(0f, 0f, 1000f, if (sink > 0f) 584f else 1000f)) }) { at(500f, tip, 180f, 1.6f) { mitten() } }
        if (tapping && beat < 0.25f) for (k in listOf(-1f, 1f)) { line(Fx.orange, 12f, 500f + k * 80f, 540f, 500f + k * 130f, 500f); line(Fx.orange, 12f, 500f + k * 100f, 570f, 500f + k * 165f, 560f) }
        if (sink > 0f) shape(oval(500f, 584f, 90f + 40f * sink, 20f), lerp(goo, Navy, 0.12f), shadow = 0f)
    }
}

private fun Stage.dancingRaisins() {
    val top = mix(860f, 350f, level(q(0))); val dance = step >= 1 && (wow || p > 0.6f)
    glass(glassPath(500f, TABLE, 420f, 620f)) {
        liquid(500f, 220f, top, 860f, Color(0xFFBDE8F0))
        if (q(0) > 0.4f) bubbles(34, 500f, 330f, 850f, top, 9f, speed = 0.4f)
        if (step >= 1) for (i in 0..5) {
            val x = 370f + i * 52f
            val y = if (!wow) mix(150f, 825f, seg(p, 0.06f * i, 0.06f * i + 0.55f)) else mix(825f, 385f, 0.5f - 0.5f * cos(t * (0.8f + 0.25f * hash(i)) + i * 1.3f))
            raisin(x, y, 32f, 30f * sin(t + i)); if (dance) for (k in 0..4) dot(x + cos(k * 1.3f) * 32f, y + sin(k * 1.3f) * 22f, 8f, Color.White, 0.9f)
        }
    }
    pour(q(0), 500f, 205f, top, Color(0xFFBDE8F0)) { fizzy() }
}

private fun Stage.cupPhone() {
    val apart = seg(q(2), 0f, 0.9f); val sag = if (step < 2) 150f else 150f * (1 - apart); val lx = mix(330f, 215f, apart); val rx = mix(670f, 785f, apart)
    if (step >= 2) { face(mix(180f, 100f, apart), 470f, 120f, Color(0xFF8A5A35), if (step >= 3) 0.4f + 0.5f * abs(sin(t * 6)) else 0f); face(mix(820f, 900f, apart), 470f, 120f, Color(0xFFF2B63C)); }
    val y = 500f
    if (step >= 1) { val s = seg(q(1), 0f, 0.6f); val shake = if (step >= 3) 7f * sin(t * 40f) else 0f; line(Fx.red, 8f, lx + 70f, y, 500f, y + sag * 2 + shake, mix(lx + 80f, rx - 70f, s), y) }
    for ((x, r, c) in listOf(Triple(lx, -90f, Fx.blue), Triple(rx, 90f, Fx.green))) at(x, y, r) { at(0f, -70f + 140f) { paperCup(0f, 0f, 0.8f, c) } }
    if (step == 0) { val m = seg(p, 0f, 0.35f) * (1 - seg(p, 0.45f, 0.5f)) ; val m2 = seg(p, 0.5f, 0.8f); if (p < 0.5f) at(lx + 70f + 200f * (1 - m), y, 90f) { pencil(0f, 0f, 190f) } else at(rx - 70f - 200f * (1 - m2), y, -90f) { pencil(0f, 0f, 190f) } }
    if (step == 1 && p > 0.6f) for (x in listOf(lx - 20f, rx + 20f)) dot(x, y, 18f, Fx.red)
    if (step >= 3) { waves(210f, 330f, 1f); if (wow || p > 0.4f) waves(790f, 330f, -1f, Fx.pink) }
}

private fun Stage.secretMessage() {
    at(500f, 520f, -2f) { shape(rect(-330f, -300f, 660f, 640f, 10f), Color.White, 14f) }
    val art = Path().apply { // a smiling sun over waves
        addOval(Rect(400f, 330f, 600f, 530f)); for (i in 0 until 10) { val a = i * 0.6283f; moveTo(500f + cos(a) * 125f, 430f + sin(a) * 125f); lineTo(500f + cos(a) * 175f, 430f + sin(a) * 175f) }
        moveTo(455f, 455f); quadraticTo(500f, 500f, 545f, 455f); moveTo(460f, 405f); lineTo(461f, 406f); moveTo(540f, 405f); lineTo(541f, 406f)
        for (r in 0..1) { moveTo(240f, 690f + r * 60f); for (i in 0..4) { quadraticTo(265f + i * 104f, 650f + r * 60f, 292f + i * 104f, 690f + r * 60f); quadraticTo(318f + i * 104f, 720f + r * 60f, 344f + i * 104f, 690f + r * 60f) } } }
    val wax = Stroke(20f, cap = StrokeCap.Round, join = StrokeJoin.Round); val paint = if (wow) 1f else q(2)
    if (paint > 0f) inside(rect(176f, 226f, 648f, 624f, 8f)) {
        val rows = 7; for (r in 0 until rows) { val f = sub(paint, r / rows.toFloat(), (r + 1) / rows.toFloat()); if (f > 0f) line(listOf(Fx.blue, Color(0xFF4F7FD6), Fx.purple, Color(0xFFB45AA8), Fx.pink, Fx.orange, Fx.red)[r].copy(alpha = 0.9f), 112f, if (r % 2 == 0) 150f else 850f, 270f + r * 90f, if (r % 2 == 0) mix(150f, 850f, f) else mix(850f, 150f, f), 270f + r * 90f) }
    }
    inside(if (step == 0) rect(170f, 200f, 660f, 40f + 620f * p, 0f) else rect(170f, 200f, 660f, 680f, 0f)) { d.drawPath(art, if (paint > 0f) Color.White else Color(0xFFF0F2F6), style = wax) }
    if (step == 0) crayon(500f + 200f * sin(p * 30f), 250f + 560f * p)
    if (step == 1) { val a = sin(t * 1.5f); d.drawCircle(Color(0x55BFE6F7), 120f, Offset(500f + 160f * a, 480f)); d.drawCircle(Navy, 120f, Offset(500f + 160f * a, 480f), style = Stroke(20f)); line(Navy, 32f, 590f + 160f * a, 570f, 690f + 160f * a, 680f) }
    if (step == 2 && p < 1f) { val r = (p * 7).toInt().coerceAtMost(6); val f = p * 7 - r; at(if (r % 2 == 0) mix(150f, 850f, f) else mix(850f, 150f, f), 270f + r * 90f, 24f) { shape(rect(-14f, -300f, 28f, 220f, 10f), Wood); shape(rect(-24f, -90f, 48f, 40f, 4f), Steel); shape(poly(-26f, -52f, 26f, -52f, 0f, 30f), Fx.blue) } }
}

private fun Stage.colourTower() {
    val cs = listOf(Fx.honey, Color(0xFF63C08A), Fx.red, Fx.oil); val tops = listOf(740f, 620f, 480f, 370f); val froms = listOf(860f, 740f, 620f, 480f)
    glass(glassPath(500f, TABLE, 370f, 620f)) { for (i in 3 downTo 0) if (step >= i) liquid(500f, 190f, mix(froms[i], tops[i], level(q(i))), froms[i] + 8f, cs[i], ripple = if (i == 0) 2f else 4f) }
    if (step < 4) pour(p, 500f, 205f, mix(froms[step], tops[step], level(p)), cs[step], if (step == 0) 26f else 16f) { when (step) { 0 -> honey(); 1 -> soap(); 2 -> dye(Fx.red); else -> oil() } }
    if (wow) sparkles(500f, 590f, 290f, 300f, 10)
}

private fun Stage.bouncyEgg() {
    val vin = mix(860f, 420f, level(q(1))); val melt = q(2)
    if (step < 3) glass(glassPath(420f, TABLE, 400f, 560f)) {
        liquid(420f, 210f, vin, 860f, Color(0xFFF1EBC4))
        egg(420f, mix(120f, 750f, seg(q(0), 0f, 0.8f)), 84f + 14f * melt, lerp(Color(0xFFF7DDBE), Color(0xFFFFD27A), melt), a = mix(1f, 0.85f, melt))
        if (step >= 1 && q(1) > 0.5f) { bubbles(18, 420f, 190f, 760f, vin, 9f, speed = 0.3f); for (i in 0..15) dot(420f + cos(i * 0.4f) * 90f, 755f + sin(i * 0.4f) * 104f, 7f, Color.White, 1 - melt) }
    }
    if (step == 0) above(300f) { egg(420f, mix(120f, 750f, seg(p, 0f, 0.8f)), 84f) }
    pour(q(1), 420f, 240f, vin, Color(0xFFF1EBC4)) { vinegar() }
    if (step == 2) dayAndNight(800f, 260f, 140f, p, 2f)
    if (step >= 3) {
        shape(rect(140f, 800f, 720f, 70f, 30f), Color(0xFFDCE6EF)); val b = if (wow) abs(sin(t * 3.2f)) else 0f; val sq = if (wow && b < 0.2f) 1f - b * 5 else 0f
        if (step == 3) { tap(330f, 250f, 1f); line(Fx.water, 30f, 420f, 330f, 424f + 4 * sin(t * 9), 500f, 420f, 640f); for (i in 0..7) { val f = (t * 1.6f + hash(i)) % 1f; dot(420f + (hash(i + 1) - 0.5f) * 260f * f, 650f + 150f * f * f, 9f, Fx.water) } }
        val x = if (wow) 500f else 420f
        at(x, 740f - 210f * b) { d.drawOval(Color(0x55FFD27A), Offset(-150f, -150f), Size(300f, 300f)); shape(oval(0f, 18f * sq, 96f + 16f * sq, 108f - 18f * sq), Color(0xFFFFDF95), alpha = 0.92f); shape(oval(8f, 14f, 44f), Color(0xFFF59B2C), shadow = 0f); d.drawOval(Color.White.copy(alpha = 0.7f), Offset(-62f, -70f), Size(34f, 54f)) }
        if (wow) sparkles(500f, 560f, 270f, 250f)
    }
}

private fun Stage.paperFlowers() {
    val fold = if (step == 1) p else if (step == 2) 1f - 0.15f * seg(p, 0.7f, 1f) else if (wow) 0.85f * (1 - seg(p, 0f, 0.8f)) else 0f
    if (step >= 2) { shape(oval(500f, 580f, 410f, 330f), Fx.blue); shape(oval(500f, 580f, 360f, 284f), Fx.water, shadow = 0f); for (i in 0..1) { val f = (t * 0.4f + i * 0.5f) % 1f; d.drawOval(Color.White, Offset(500f - 340f * f, 580f - 268f * f), Size(680f * f, 536f * f), alpha = 1 - f, style = Stroke(6f)) } }
    val y = if (step == 2) mix(120f, 580f, seg(p, 0f, 0.6f)) else 560f; val s = if (step >= 2) 0.9f else 1.15f
    fun petal(c: Color, f: Float) = shape(Path().apply { moveTo(-44f, -56f); cubicTo(-90f, -56f - 90f * f, -60f, -56f - 190f * f, 0f, -56f - 190f * f); cubicTo(60f, -56f - 190f * f, 90f, -56f - 90f * f, 44f, -56f); close() }, c, shadow = 4f)
    val cut = if (step == 0) seg(p, 0.45f, 1f) else 1f
    if (cut < 1f) at(500f, 560f) { shape(rect(-330f, -320f, 660f, 640f, 8f), Color.White); }
    at(500f, y, 8f * sin(t * 0.6f) * (if (step >= 2) 1f else 0f), s) {
        for (i in 0 until 6) at(0f, 0f, i * 60f) { val c = Fx.rainbow[i]; val open = cos(fold * PI.toFloat()); val a = if (step == 0) sub(p, i * 0.07f, i * 0.07f + 0.1f) else 1f; if (a > 0f && open > 0.02f) petal(lerp(Color.White, c, a), open) }
        shape(oval(0f, 0f, 74f), Fx.yellow)
        for (i in 0 until 6) at(0f, 0f, i * 60f) { val open = cos(fold * PI.toFloat()); if (open <= -0.02f) at(0f, -112f) { shape(Path().apply { moveTo(-44f, 56f); cubicTo(-80f, 56f - 60f * open, -50f, 56f - 128f * open, 0f, 56f - 128f * open); cubicTo(50f, 56f - 128f * open, 80f, 56f - 60f * open, 44f, 56f); close() }, lerp(Fx.rainbow[i], Color.White, 0.55f), shadow = 4f) } }
    }
    if (step == 0 && p > 0.45f) { val a = rad(cut * 360f - 90f); scissors(500f + cos(a) * 320f, 560f + sin(a) * 320f, 1f, cut * 360f + 20f, abs(sin(t * 6))) }
    if (step == 1) at(720f - 180f * p, 640f, -40f, 0.9f) { mitten() }
    if (wow) sparkles(500f, 580f, 380f, 300f)
}

private fun Stage.iceFishing() {
    val lift = if (wow) seg(p, 0.05f, 0.7f) else 0f; val y0 = mix(140f, 560f, seg(q(0), 0f, 0.7f)); val y = y0 - 330f * lift + (if (step == 0 && p < 0.7f) 0f else 6f * sin(t * 2f) * (1 - lift))
    val s = seg(q(1), 0f, 0.7f)
    basin(1f) { ice(500f, y, 190f, 3f * sin(t)) }
    above(430f) { ice(500f, y, 190f, 3f * sin(t)) }
    if (step >= 1) { val yy = mix(100f, y - 92f, s); val up = 260f * lift; line(Fx.red, 11f, 130f, yy - 130f - up * 0.4f, 330f, yy + 10f, 420f, yy); line(Fx.red, 11f, 420f, yy, 580f, yy); line(Fx.red, 11f, 580f, yy, 670f, yy + 10f, 870f, yy - 130f - up * 0.4f) }
    if (step >= 2) for (i in 0 until 26) if (hash(i + 7) * 0.8f < q(2) - 0.15f) dot(415f + hash(i) * 170f, y - 100f + hash(i + 2) * 16f, 6f, Color.White)
    sprinkle(q(2), 500f, 150f, y - 95f, 170f, Color.White, 30) { salt() }
    if (step == 3) { clock(500f, 210f, 110f, p, 1f) }
    if (wow) { if (lift > 0.5f) for (i in 0..3) { val f = (t * 0.9f + hash(i)) % 1f; drop(440f + i * 40f, mix(y + 110f, 540f, f * f), 11f, Fx.blue) }; sparkles(500f, y, 210f, 160f) }
}

private fun Stage.catapult() {
    val base = 800f; val stack = 5
    for (i in 0 until stack) { val s = seg(q(0), i * 0.12f, i * 0.12f + 0.2f); if (s > 0f) shape(rect(400f, mix(200f, base - 60f - i * 26f, s) , 210f, 24f, 12f), Wood, shadow = 3f) }
    val band = seg(q(0), 0.75f, 1f); if (band > 0f) for (x in listOf(420f, 566f)) shape(rect(x, base - 170f, 22f, 138f * band, 6f), Fx.red, shadow = 2f)
    if (step >= 1) {
        val s = seg(q(1), 0f, 0.6f); val press = if (step == 3) seg(p, 0.35f, 0.6f) * (1 - seg(p, 0.68f, 0.71f)) else 0f
        val loop = if (wow) (t * 0.5f) % 1f else 0f; val pr = if (wow) seg(loop, 0.1f, 0.35f) * (1 - seg(loop, 0.4f, 0.43f)) else press
        shape(rect(150f - 500f * (1 - s), base - 32f, 700f, 26f, 13f), Wood)
        at(170f - 500f * (1 - s), base - 44f, -mix(20f, 4f, pr)) {
            shape(rect(0f, -13f, 690f, 26f, 13f), Wood); if (q(1) > 0.6f) shape(rect(14f, -24f, 24f, 62f, 8f), Fx.blue, shadow = 2f)
            val c = seg(q(2), 0f, 0.7f); if (step >= 2) shape(rect(580f, -44f - 300f * (1 - c), 100f, 34f, 10f), Fx.green)
            val there = if (step == 3) p < 0.69f else if (wow) loop < 0.41f else false
            if (there) { val f = if (step == 3) seg(p, 0f, 0.3f) else seg(loop, 0f, 0.08f); pompom(630f, -80f - 300f * (1 - f), 44f) }
        }
        val fly = if (step == 3) sub(p, 0.69f, 1f) else if (wow) sub(loop, 0.41f, 0.95f) else 0f
        if (fly > 0f && fly < 1f) pompom(mix(790f, 60f, fly), mix(540f, 700f, fly) - 1500f * fly * (1 - fly), 44f)
        if (pr > 0.02f) at(760f, mix(530f, 700f, pr), 180f, 1f) { mitten() }
    }
}

private fun Stage.bubbleSnake() {
    val cut = seg(q(0), 0.1f, 0.9f); val sock = seg(q(1), 0f, 0.8f); val y = if (step == 2) 430f + 230f * seg(p, 0.1f, 0.4f) * (1 - seg(p, 0.75f, 1f)) else 480f
    val foamLen = if (wow) mix(0.35f, 1f, p) else seg(q(3), 0.35f, 1f) * 0.35f
    if (foamLen > 0f) for (k in 0 until (44 * foamLen).toInt()) { val f = k / 44f; for (j in -1..1) { val x = 430f + f * 520f - 0f; val yy = y + 60f + 90f * sin(f * 7f + t * 0.8f) * f + j * 44f + 40f * f; shape(oval(x, yy, 34f + 8f * hash(k * 3 + j)), lerp(Color.White, listOf(Fx.pink, Fx.water, Fx.yellow)[(k + j + 1) % 3], 0.18f), shadow = 0f) } }
    if (step == 2) { shape(rect(260f, 770f, 480f, 90f, 40f), Fx.purple); shape(oval(500f, 776f, 215f, 30f), Color(0xFFBDE8F0), shadow = 0f); for (i in 0..6) shape(oval(330f + i * 56f, 764f, 26f), Color.White, shadow = 0f) }
    val rot = if (step == 2) 0f else 90f
    at(if (step == 2) 500f else 260f, if (step == 2) y - 330f else y + 60f, -rot) {
        clearBottle(0f, 330f, 210f, 420f, false) {}
        if (cut < 1f) { shape(rect(-108f, 262f, 216f, 74f, 20f), lerp(Fx.glass, Fx.water, 0.4f)) }
        if (step >= 1) at(0f, 400f * (1 - sock)) { shape(rect(-116f, 190f, 232f, 170f, 40f), Fx.orange); for (i in 0..2) shape(rect(-116f, 206f + i * 46f, 232f, 20f, 2f), Color.White, shadow = 0f) }
    }
    if (step == 0) at(mix(700f, 540f, seg(p, 0f, 0.3f)), mix(300f, 640f, cut), 180f, 1.3f) { scissors(0f, 0f, 1f, 0f, abs(sin(t * 6))) }
    if (step >= 3) { face(-20f + 20f, y + 60f, 130f, Color(0xFF8A5A35), 0.35f); if (step == 3) for (i in 0..3) { val f = (t * 1.4f + i / 4f) % 1f; dot(200f + f * 150f, y + 60f + 12f * sin(i * 3f), 8f, Color(0xFF9CCBE4), 1 - f) } }
}
