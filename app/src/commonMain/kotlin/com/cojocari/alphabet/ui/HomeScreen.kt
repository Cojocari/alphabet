package com.cojocari.alphabet.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.Language
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltBunny
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltFox
import com.cojocari.alphabet.ui.components.FeltHedgehog
import com.cojocari.alphabet.ui.components.FeltHupi
import com.cojocari.alphabet.ui.components.FeltIcon
import com.cojocari.alphabet.ui.components.FeltPatchImage
import com.cojocari.alphabet.ui.components.FeltSceneBackground
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.patch_square
import com.cojocari.alphabet.resources.icon_abacus
import com.cojocari.alphabet.resources.icon_add
import com.cojocari.alphabet.resources.icon_animals_all
import com.cojocari.alphabet.resources.icon_apple
import com.cojocari.alphabet.resources.icon_balloon
import com.cojocari.alphabet.resources.icon_bee
import com.cojocari.alphabet.resources.icon_block
import com.cojocari.alphabet.resources.icon_book
import com.cojocari.alphabet.resources.icon_compare
import com.cojocari.alphabet.resources.icon_count
import com.cojocari.alphabet.resources.icon_cow
import com.cojocari.alphabet.resources.icon_find
import com.cojocari.alphabet.resources.icon_gear
import com.cojocari.alphabet.resources.icon_gift
import com.cojocari.alphabet.resources.icon_grapes
import com.cojocari.alphabet.resources.icon_lion
import com.cojocari.alphabet.resources.icon_memory
import com.cojocari.alphabet.resources.icon_paint
import com.cojocari.alphabet.resources.icon_palette
import com.cojocari.alphabet.resources.icon_paw
import com.cojocari.alphabet.resources.icon_pencil
import com.cojocari.alphabet.resources.icon_read_picture
import com.cojocari.alphabet.resources.icon_rainbow
import com.cojocari.alphabet.resources.icon_speaker
import com.cojocari.alphabet.resources.icon_spell
import com.cojocari.alphabet.resources.icon_star
import com.cojocari.alphabet.resources.shape_circle
import com.cojocari.alphabet.resources.shape_star
import com.cojocari.alphabet.resources.icon_subtract
import com.cojocari.alphabet.resources.icon_trace_big
import com.cojocari.alphabet.resources.icon_trace_small
import com.cojocari.alphabet.resources.icon_which_word
import org.jetbrains.compose.resources.DrawableResource
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.stitchedRing
import com.cojocari.alphabet.ui.components.isCompactWidth
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.theme.Ink

@Composable
fun HomeScreen(
    onWorld: (World) -> Unit,
    onStory: () -> Unit,
    onStickers: () -> Unit,
    onParent: () -> Unit,
    onLanguage: (Language) -> Unit,
) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val feltSounds = com.cojocari.alphabet.audio.LocalFeltSounds.current
    val progress = LocalProgress.current
    val language = LocalLanguage.current
    val t = language.strings
    LaunchedEffect(language) { speaker.say(t.greet(progress.childName)) }
    // Quiet music box on home only; it stops when leaving for a game/story.
    com.cojocari.alphabet.audio.FeltMusic(progress.soundEffects)
    val roomy = com.cojocari.alphabet.ui.components.windowWidthDp() >= 600
    val anim = rememberInfiniteTransition(label = "home")
    val giftWiggle by anim.animateFloat(-12f, 12f, infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "gift")

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Wide screens (landscape tablet / iPad) get the wide felt scene and a
        // side-by-side greeting; portrait keeps the tall scene and layout.
        val wide = maxWidth > maxHeight
        val shortScreen = maxHeight < 560.dp
        FeltSceneBackground(wide = wide)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top bar: stars & sticker book on the left; language and grown-ups on the right.
        // Phones get smaller buttons so the row fits (an iPhone 17 Pro is 402 dp wide).
        val compact = isCompactWidth()
        val gap = if (compact) 6.dp else 10.dp
        val circle = if (compact) 48.dp else 56.dp
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .shadow(4.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(FeltColors.Cream)
                    .stitchedBorder(color = FeltColors.LinenDark, corner = 32.dp, inset = 4.dp)
                    .bouncyClick { sfx.tap(); onStickers() }
                    .padding(horizontal = if (compact) 12.dp else 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("📒", fontSize = if (compact) 26.sp else 32.sp)
                Spacer(Modifier.width(8.dp))
                FeltIcon(Res.drawable.icon_star, Modifier.size(30.dp))
                Text(
                    "${progress.stars}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFF77F00),
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
            // Day streak.
            if (roomy && progress.streak > 0) {
                Row(
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .shadow(4.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(FeltColors.Cream)
                        .stitchedBorder(color = FeltColors.LinenDark, corner = 32.dp, inset = 4.dp)
                        .bouncyClick { sfx.tap(); speaker.say(t.streak(progress.streak)) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🔥", fontSize = 26.sp)
                    Text(
                        "${progress.streak}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE63946),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            // Today's gift, wiggling until it's opened.
            if (progress.giftAvailable) {
                Box(
                    modifier = Modifier
                        .padding(start = gap)
                        .size(if (compact) 52.dp else 60.dp)
                        .rotate(giftWiggle)
                        .bouncyClick {
                            sfx.fanfare()
                            speaker.say(t.giftOpened)
                            progress.openGift()
                        },
                    contentAlignment = Alignment.Center,
                ) { FeltIcon(Res.drawable.icon_gift, Modifier.size(if (compact) 44.dp else 52.dp)) }
            }
            Spacer(Modifier.weight(1f))
            // No second Hupi here: the big Hupi beside the greeting below is
            // the tap-for-a-friendly-word mascot.
            Language.entries.forEach { lang ->
                val isSelected = lang == language
                Box(
                    modifier = Modifier
                        .padding(start = gap)
                        .size(circle)
                        .clip(CircleShape)
                        .background(if (isSelected) FeltColors.Cream else Color.Transparent)
                        .stitchedRing(color = if (isSelected) FeltColors.Sky else Color.Transparent)
                        .border(if (isSelected) 4.dp else 0.dp, FeltColors.Sky, CircleShape)
                        .alpha(if (isSelected) 1f else 0.45f)
                        .bouncyClick { if (!isSelected) onLanguage(lang) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(lang.flag, fontSize = if (compact) 26.sp else 30.sp)
                }
            }
            Box(
                modifier = Modifier
                    .padding(start = gap)
                    .size(circle)
                    .clip(CircleShape)
                    .background(FeltColors.Cream)
                    .stitchedRing(color = FeltColors.LinenDark)
                    .bouncyClick(onParent),
                contentAlignment = Alignment.Center,
            ) {
                FeltIcon(Res.drawable.icon_gear, Modifier.size(if (compact) 34.dp else 40.dp))
            }
        }

        if (!speaker.hasVoice) {
            Text(t.missingVoice, fontSize = 16.sp, color = Ink, modifier = Modifier.padding(top = 6.dp))
        }

        // Hupi's greeting, design 3 (Adrian's pick from mockups): no speech
        // bubble. The hello is live text, each letter a different felt
        // colour, extra-bold, tilted a touch with a soft shadow so it feels
        // like stitched felt letters; the question sits below in warm brown
        // on a soft white cloud patch. Same t.greet words and voice, split
        // for presentation only. Smaller on short landscape phones; the
        // hello shrinks for long names so it always fits on one line.
        // Adrian: the greeting elements are centred on screen (same centre
        // axis as the adventure banner below) in every layout. Hupi and his
        // friends overlay the end of the greeting box instead of sitting in
        // a row beside it, so they no longer pull the text off centre and
        // the greeting keeps its height (the worlds below still fit).
        val phonePortrait = !wide && !shortScreen && compact
        val greeting: @Composable (Modifier) -> Unit = { greetingModifier ->
            val words = t.greet(progress.childName)
            val split = words.indexOfFirst { it == '!' || it == '.' }
            val hello = if (split >= 0) words.substring(0, split + 1) else words
            val question = if (split >= 0) words.substring(split + 1).trim() else ""
            val baseHello = when { shortScreen -> 30f; phonePortrait -> 34f; roomy -> 46f; else -> 38f }
            val helloSize = (baseHello * (12f / hello.length.coerceAtLeast(12)))
                .coerceAtLeast(if (shortScreen) 20f else 24f).sp
            val questionSize = when { shortScreen || phonePortrait -> 16.sp; roomy -> 22.sp; else -> 19.sp }
            // Real vivid colours (Adrian: dusty tones were hard to see):
            // true red, orange, deep yellow (readable on cream), green,
            // blue, purple, pink. Cream halo keeps them popping on linen.
            val letterColors = listOf(
                Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFF9A825),
                Color(0xFF2E9E4F), Color(0xFF1E88E5), Color(0xFF7B1FA2),
                Color(0xFFD81B60),
            )
            Column(
                modifier = greetingModifier.padding(top = if (shortScreen) 4.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.semantics { contentDescription = hello },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    var letterIndex = 0
                    hello.forEach { ch ->
                        if (ch == ' ') {
                            Spacer(Modifier.width((helloSize.value * 0.34f).dp))
                        } else {
                            val i = letterIndex++
                            // Cream halo copy behind each letter, so it reads
                            // as a felt cut-out stitched onto the scene.
                            Box(
                                modifier = Modifier
                                    .offset(y = if (i % 2 == 0) (-1).dp else 1.dp)
                                    .rotate(if (i % 2 == 0) -1.5f else 1.5f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    ch.toString(),
                                    fontSize = helloSize,
                                    lineHeight = helloSize * 1.1f,
                                    fontWeight = FontWeight.Black,
                                    color = FeltColors.Cream,
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = FeltColors.Cream,
                                            offset = Offset(0f, 0f),
                                            blurRadius = 9f,
                                        ),
                                    ),
                                )
                                Text(
                                    ch.toString(),
                                    fontSize = helloSize,
                                    lineHeight = helloSize * 1.1f,
                                    fontWeight = FontWeight.Black,
                                    color = letterColors[i % letterColors.size],
                                    style = TextStyle(
                                        shadow = Shadow(
                                            color = FeltColors.Ink.copy(alpha = 0.30f),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 2f,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
                if (question.isNotEmpty()) {
                    Spacer(Modifier.height(if (shortScreen) 6.dp else 10.dp))
                    // Soft organic cloud patch drawn as one smooth shape
                    // (rounder bumps, not a pill), cream fill, dashed
                    // stitched border following the outline, soft shadow
                    // from a slightly offset grey copy underneath.
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            fun cloudPath(inset: Float): Path {
                                val l = inset
                                val r = w - inset
                                val t = inset
                                val b = h - inset
                                val midY = t + (b - t) * 0.52f
                                return Path().apply {
                                    moveTo(l + (r - l) * 0.16f, b)
                                    cubicTo(l, b, l, midY, l + (r - l) * 0.07f, midY - (b - t) * 0.12f)
                                    cubicTo(l + (r - l) * 0.10f, t + (b - t) * 0.10f, l + (r - l) * 0.26f, t, l + (r - l) * 0.38f, t + (b - t) * 0.10f)
                                    cubicTo(l + (r - l) * 0.46f, t - (b - t) * 0.02f, l + (r - l) * 0.62f, t, l + (r - l) * 0.70f, t + (b - t) * 0.14f)
                                    cubicTo(l + (r - l) * 0.84f, t + (b - t) * 0.06f, r, t + (b - t) * 0.28f, r - (r - l) * 0.03f, midY)
                                    cubicTo(r, b - (b - t) * 0.10f, r - (r - l) * 0.10f, b, r - (r - l) * 0.22f, b)
                                    cubicTo(l + (r - l) * 0.62f, b + (b - t) * 0.02f, l + (r - l) * 0.34f, b, l + (r - l) * 0.16f, b)
                                    close()
                                }
                            }
                            drawPath(cloudPath(7f), FeltColors.Ink.copy(alpha = 0.14f))
                            drawPath(cloudPath(4f), FeltColors.Cream.copy(alpha = 0.97f))
                            drawPath(
                                cloudPath(11f),
                                FeltColors.LinenDark,
                                style = Stroke(
                                    width = 2.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)),
                                ),
                            )
                        }
                        Text(
                            question,
                            fontSize = questionSize,
                            lineHeight = questionSize * 1.25f,
                            letterSpacing = 0.3.sp,
                            fontWeight = FontWeight.Bold,
                            color = FeltColors.Ink,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            modifier = Modifier.padding(
                                horizontal = if (roomy && !shortScreen) 40.dp else if (phonePortrait) 26.dp else 32.dp,
                                vertical = if (shortScreen) 14.dp else 18.dp,
                            ),
                        )
                    }
                }
            }
        }
        // Tapping Hupi says a friendly word (the old top-bar mascot line).
        val tapHupi: @Composable (Dp) -> Unit = { size ->
            FeltHupi(
                Modifier
                    .size(size)
                    .bouncyClick { speaker.say(t.mascotLines.random()) },
            )
        }
        if (shortScreen) {
            // Short landscape phone: centred greeting, Hupi overlaid at the end, so the banner,
            // tiles and controls stay reachable in about 400 dp of height.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                greeting(Modifier.widthIn(max = 520.dp))
                Box(Modifier.align(Alignment.BottomEnd)) { tapHupi(84.dp) }
            }
        } else if (wide) {
            // Landscape tablet / iPad: centred greeting, Hupi and friends overlaid at the end. Stacked, they
            // took so much height that the second row of worlds was pushed off the screen.
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                greeting(Modifier.widthIn(max = 560.dp))
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    FeltFox(Modifier.size(if (roomy) 72.dp else 60.dp))
                    tapHupi(if (roomy) 112.dp else 100.dp)
                    FeltBunny(Modifier.size(if (roomy) 76.dp else 64.dp))
                    FeltHedgehog(Modifier.size(if (roomy) 62.dp else 52.dp))
                }
            }
        } else if (phonePortrait) {
            // Phone held upright: hello + cloud centred on screen, Hupi
            // overlaid at the top end, beside the hello and in front of the sun.
            // (At the bottom end he covered the end of the question: on a
            // 360 dp phone the cloud is nearly as wide as the screen.)
            // The fox, bunny and hedgehog row is left out here: it cost the height the worlds need
            // (Hupi's friends still appear on the story banner and in the story).
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                greeting(Modifier.fillMaxWidth())
                Box(Modifier.align(Alignment.TopEnd).padding(end = 4.dp)) { tapHupi(62.dp) }
            }
        } else {
            // Portrait tablet: greeting centred at the top, Hupi and
            // friends standing beneath it, as in Adrian's chosen mockup.
            greeting(Modifier.fillMaxWidth())
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
            ) {
                FeltFox(Modifier.size(if (roomy) 72.dp else 60.dp))
                tapHupi(if (roomy) 112.dp else 100.dp)
                FeltBunny(Modifier.size(if (roomy) 76.dp else 64.dp))
                FeltHedgehog(Modifier.size(if (roomy) 62.dp else 52.dp))
            }
        }

        StoryBanner(roomy) {
            sfx.tap()
            speaker.say(language.story.title)
            onStory()
        }

        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 14.dp)
        ) {
            // As many columns as gives the biggest tiles in the space that is left (judged by a tile's
            // shorter side), so all seven worlds show at a natural size on phones and tablets alike.
            val gap = if (maxWidth < 480.dp) 12.dp else 16.dp
            // A count whose tiles would fall under the 104 dp minimum loses (they would overflow the screen).
            val columns = (2..4).maxBy { c ->
                val r = (World.entries.size + c - 1) / c
                val w = (maxWidth - gap * (c - 1)) / c
                val h = (maxHeight - gap * (r - 1)) / r
                if (h < 104.dp) h.value - 1000f else minOf(w, h.coerceAtMost(360.dp)).value
            }
            val rows = World.entries.chunked(columns)
            val tileWidth = (maxWidth - gap * (columns - 1)) / columns
            // Tiles share the height that is left so every world shows without scrolling; scrolling is
            // only a last resort below 104 dp a tile (WorldTile shrinks its icon and label to match).
            val tileHeight = ((maxHeight - gap * (rows.size - 1)) / rows.size).coerceIn(104.dp, 360.dp)
            // Rows of world tiles; a shorter last row is centred.
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                    ) {
                        row.forEach { world ->
                            Box(Modifier.width(tileWidth)) {
                                WorldTile(worldIcon(world), world.colors, world.label(t), tileWidth, tileHeight, delayIndex = world.ordinal) {
                                    feltSounds.pop()
                                    speaker.say(world.label(t))
                                    onWorld(world)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

/**
 * A big colourful felt world pillow: one felt icon, big in the middle, over
 * an opaque felt patch in the world's colour, label beneath. No duplicate
 * emoji or glyph beside the icon.
 */
@Composable
private fun WorldTile(
    icon: DrawableResource,
    colors: List<Color>,
    label: String,
    width: Dp,
    height: Dp,
    delayIndex: Int,
    onClick: () -> Unit,
) {
    // Sized from the tile's width as well as its height, with room kept for
    // the label underneath, so the icon (bob and tilt included) always sits
    // fully inside the tile and clear of the stitching on phone and tablet.
    val iconSize = minOf(height * 0.42f, width - 44.dp, height - 58.dp)
        .coerceIn(40.dp, 128.dp)
    val anim = rememberInfiniteTransition(label = "tile")
    val bob by anim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1100 + delayIndex * 130), RepeatMode.Reverse),
        label = "bob",
    )
    val tilt by anim.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1500 + delayIndex * 170), RepeatMode.Reverse),
        label = "tilt",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .shadow(12.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .background(colors.first())
            .bouncyClick(onClick)
            .stitchedBorder(corner = 36.dp, inset = 7.dp),
    ) {
        // Felt patch texture under a strong colour wash, so the tile stays
        // opaque and saturated over the scene (trees no longer show through).
        FeltPatchImage(
            resource = Res.drawable.patch_square,
            tint = colors.first().copy(alpha = 0.94f),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(if (height < 130.dp) 8.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            // Reserved box a little bigger than the icon, so the bob and
            // tilt move inside it instead of pushing into the stitching
            // above or the label below.
            Box(
                modifier = Modifier.size(iconSize + 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                FeltIcon(
                    icon,
                    Modifier
                        .offset(y = bob.dp)
                        .rotate(tilt)
                        .size(iconSize),
                )
            }
            com.cojocari.alphabet.ui.components.FitText(
                label,
                // Side room so a long label ("Colors & Shapes" on a phone) wraps or shrinks before it touches the stitching.
                modifier = Modifier.padding(horizontal = 6.dp),
                fontSize = (height.value * 0.13f).coerceIn(18f, 40f).sp,
                maxLines = 2,
                fontWeight = FontWeight.Black,
                color = Color.White,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.2f), Offset(2f, 3f), 4f)),
            )
        }
    }
}

/** A world's own page: its games as big tiles, paid ones with a lock badge. */
@Composable
fun WorldScreen(world: World, onBack: () -> Unit, onGame: (GameId) -> Unit, onLocked: () -> Unit, onPath: () -> Unit = {}) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val feltSounds = com.cojocari.alphabet.audio.LocalFeltSounds.current
    val progress = LocalProgress.current
    val t = LocalLanguage.current.strings

    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Row(
                modifier = Modifier
                    .shadow(4.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(world.colors.first())
                    .stitchedBorder(corner = 28.dp, inset = 4.dp)
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FeltIcon(worldIcon(world), Modifier.size(38.dp))
                Spacer(Modifier.width(10.dp))
                Text(world.label(t), fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
        world.storyPath?.let { path -> PathBanner(world, path) { sfx.tap(); onPath() } }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(16.dp)) {
            val columns = when {
                maxWidth < 560.dp -> 2
                maxWidth > maxHeight -> 3
                else -> 2
            }
            val rows = (world.games.size + columns - 1) / columns
            val gap = 16.dp
            val tileHeight = ((maxHeight - gap * (rows - 1)) / rows).coerceIn(130.dp, 300.dp)
            val tileWidth = (maxWidth - gap * (columns - 1)) / columns
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalArrangement = Arrangement.spacedBy(gap),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(world.games) { i, game ->
                    // Paid games are playable as a short demo until the unlock.
                    val demo = !game.isFree && !progress.premium
                    val color = world.colors[i % 2]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tileHeight)
                            .shadow(8.dp, RoundedCornerShape(32.dp))
                            .clip(RoundedCornerShape(32.dp))
                            .background(FeltColors.Cream)
                            .border(5.dp, color, RoundedCornerShape(32.dp))
                            .bouncyClick {
                                feltSounds.pop()
                                speaker.say(game.label(t))
                                onGame(game)
                            },
                    ) {
                        FeltPatchImage(
                            resource = Res.drawable.patch_square,
                            tint = FeltColors.Cream.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxSize(),
                        )
                        Column(
                            Modifier.fillMaxSize().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            // Big realistic felt icon, gently bobbing. Sized
                            // from the tile width too, not height alone: on
                            // a phone the tile is far narrower than it is
                            // tall, and a height-only size pushed the icon
                            // past the tile edge where it was cut off. Room
                            // is also kept for the label underneath.
                            val iconSize = minOf(
                                tileHeight * 0.56f,
                                tileWidth - 48.dp,
                                tileHeight - 78.dp,
                            ).coerceIn(64.dp, 176.dp)
                            val tileAnim = rememberInfiniteTransition(label = "gameTile")
                            val iconBob by tileAnim.animateFloat(
                                initialValue = -4f, targetValue = 4f,
                                animationSpec = infiniteRepeatable(tween(1200 + i * 140), RepeatMode.Reverse),
                                label = "iconBob",
                            )
                            val iconTilt by tileAnim.animateFloat(
                                initialValue = -3f, targetValue = 3f,
                                animationSpec = infiniteRepeatable(tween(1600 + i * 160), RepeatMode.Reverse),
                                label = "iconTilt",
                            )
                            // Realistic felt icon directly on the patch, no flat
                            // circle behind it; gentle bob/tilt only. The
                            // reserved box is a little bigger than the icon
                            // so that movement stays inside the tile and
                            // clear of the label.
                            Box(
                                modifier = Modifier.size(iconSize + 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GameTileIcon(
                                    game,
                                    Modifier.offset(y = iconBob.dp).rotate(iconTilt).size(iconSize),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            // Label shrinks with tile width and may wrap to
                            // two lines, so long names ("More or less")
                            // fit whole on a phone; tablet keeps 27sp.
                            Text(
                                game.label(t),
                                fontSize = (tileWidth.value * 0.125f).coerceIn(19f, 27f).sp,
                                lineHeight = (tileWidth.value * 0.14f).coerceIn(21f, 30f).sp,
                                fontWeight = FontWeight.Black,
                                color = FeltColors.Ink,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                        }
                        if (demo) {
                            com.cojocari.alphabet.ui.components.DemoBadge(
                                color = color,
                                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The big entry to Hupi's Adventure, above the worlds: Hupi as he is now and the chapter reached. */
@Composable
private fun StoryBanner(roomy: Boolean, onClick: () -> Unit) {
    val story = com.cojocari.alphabet.story.LocalStory.current
    val s = LocalLanguage.current.story
    val height = if (roomy) 130.dp else if (isCompactWidth()) 92.dp else 104.dp
    Box(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .height(height)
            .shadow(12.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .background(FeltColors.Orange)
            .bouncyClick(onClick)
            .stitchedBorder(corner = 36.dp, inset = 7.dp),
    ) {
        // Solid orange felt with a stitched edge; the patch photo stretched
        // sideways into hair-like stripes at banner aspect ratios.
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Felt Hupi grows with the child's story stage; the badge shows the
        // scarf colour they picked (the photo scarf itself stays red).
        Box(contentAlignment = Alignment.BottomEnd) {
            val grown = (height - 12.dp) * (0.72f + 0.04f * story.stage.coerceAtMost(7))
            FeltHupi(Modifier.size(grown))
            Box(
                Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(com.cojocari.alphabet.story.ScarfColors[story.scarf])
                    .border(3.dp, Color.White, CircleShape),
            )
        }
        if (roomy) {
            FeltFox(Modifier.size(54.dp).align(Alignment.Bottom))
            FeltBunny(Modifier.size(54.dp).align(Alignment.Bottom))
            FeltHedgehog(Modifier.size(48.dp).align(Alignment.Bottom))
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            com.cojocari.alphabet.ui.components.FitText(
                s.title,
                fontSize = if (roomy) 34.sp else 26.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(2f, 3f), 4f)),
            )
            Text(
                if (story.finished) s.storyFinished
                else s.chapterLabel(com.cojocari.alphabet.story.chapterOf(story.done.coerceAtMost(com.cojocari.alphabet.story.TotalScenes - 1))),
                fontSize = if (roomy) 20.sp else 16.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier.size(if (roomy) 70.dp else 56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) { Text("▶", fontSize = if (roomy) 34.sp else 26.sp, color = Color.White) }
    }
    }
}

/** A world's own story path with Hupi, above the world's games: Hupi, the stars won so far and ▶. */
@Composable
private fun PathBanner(world: World, path: List<Int>, onClick: () -> Unit) {
    val story = com.cojocari.alphabet.story.LocalStory.current
    val s = LocalLanguage.current.story
    val scenes = com.cojocari.alphabet.story.pathScenes(path)
    val stars = scenes.count { story.sceneDone(it) }
    Box(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 4.dp)
            .fillMaxWidth()
            .height(96.dp)
            .shadow(8.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(world.colors.first())
            .bouncyClick(onClick)
            .stitchedBorder(corner = 32.dp, inset = 7.dp),
    ) {
        // Solid felt colour, same no-stretched-photo rule as the banner.
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeltHupi(Modifier.size(84.dp))
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            com.cojocari.alphabet.ui.components.FitText(
                s.pathBanner,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(2f, 3f), 4f)),
            )
            Text(
                if (stars == scenes.size) "🏆 ⭐ $stars / ${scenes.size}" else "⭐ $stars / ${scenes.size}",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.95f),
                maxLines = 1,
            )
        }
        Box(
            Modifier.size(60.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) { Text("▶", fontSize = 28.sp, color = Color.White) }
    }
}
}

/** Felt icon for a world tile/header: every world has its own. */
private fun worldIcon(world: World): DrawableResource = when (world) {
    World.Letters -> Res.drawable.icon_bee
    World.Numbers -> Res.drawable.icon_abacus
    World.Reading -> Res.drawable.icon_book
    World.Writing -> Res.drawable.icon_pencil
    World.Math -> Res.drawable.icon_add
    World.Art -> Res.drawable.icon_palette
    World.Animals -> Res.drawable.icon_paw
}

/** Unique felt icon for every mini-game tile, suggesting what the game is. */
private fun gameIcon(game: GameId): DrawableResource = when (game) {
    GameId.LetterCards -> Res.drawable.icon_block
    GameId.LetterBalloons -> Res.drawable.icon_balloon
    GameId.FindLetter -> Res.drawable.icon_find
    GameId.Memory -> Res.drawable.icon_memory
    GameId.FirstLetter -> Res.drawable.icon_apple
    GameId.NumberCards -> Res.drawable.icon_abacus
    GameId.HowMany -> Res.drawable.icon_count
    GameId.FindNumber -> Res.drawable.icon_speaker
    GameId.NumberBalloons -> Res.drawable.icon_balloon
    GameId.ReadPicture -> Res.drawable.icon_read_picture
    GameId.WhichWord -> Res.drawable.icon_which_word
    GameId.TraceUpper -> Res.drawable.icon_trace_big
    GameId.TraceLower -> Res.drawable.icon_trace_small
    GameId.TraceNumbers -> Res.drawable.icon_pencil
    GameId.Spell -> Res.drawable.icon_spell
    GameId.Add -> Res.drawable.icon_add
    GameId.Subtract -> Res.drawable.icon_subtract
    GameId.Compare -> Res.drawable.icon_compare
    GameId.Colors -> Res.drawable.icon_rainbow
    GameId.Shapes -> Res.drawable.shape_star
    GameId.FreeDraw -> Res.drawable.icon_paint
    GameId.AnimalsFarm -> Res.drawable.icon_cow
    GameId.AnimalsWild -> Res.drawable.icon_lion
    GameId.AnimalsAll -> Res.drawable.icon_animals_all
}

/**
 * Icon for a game tile. Shapes and Colors use felt-photo images like the
 * other games (Free Draw's felt brush): Shapes shows the felt toy star with
 * the circle, Colors the felt rainbow with grapes. Every other game keeps
 * its unique felt icon, large and direct on the tile patch.
 *
 * The two-photo tiles keep the photos apart: one big photo and one smaller
 * one in the opposite corner, with a gap between them and an inset from the
 * edge of the icon box. Overlapping them let the top photo's pale felt halo
 * bite a notch out of the one beneath, and photos flush with the box edge
 * were cut off by the tile when the tile was narrow. Nothing here touches
 * or crosses another photo, so both read as whole felt toys on the patch.
 */
@Composable
private fun GameTileIcon(game: GameId, modifier: Modifier = Modifier) {
    when (game) {
        GameId.Shapes -> Box(modifier.padding(6.dp)) {
            FeltIcon(Res.drawable.shape_star, Modifier.fillMaxSize(0.62f).align(Alignment.TopEnd))
            FeltIcon(Res.drawable.shape_circle, Modifier.fillMaxSize(0.32f).align(Alignment.BottomStart))
        }
        GameId.Colors -> Box(modifier.padding(6.dp)) {
            FeltIcon(Res.drawable.icon_rainbow, Modifier.fillMaxSize(0.64f).align(Alignment.TopStart))
            FeltIcon(Res.drawable.icon_grapes, Modifier.fillMaxSize(0.30f).align(Alignment.BottomEnd))
        }
        else -> FeltIcon(gameIcon(game), modifier.padding(4.dp))
    }
}
