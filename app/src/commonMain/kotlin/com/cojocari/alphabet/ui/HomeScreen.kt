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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.cojocari.alphabet.ui.components.FeltSpeechBubble
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.patch_orange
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
import com.cojocari.alphabet.resources.icon_lion
import com.cojocari.alphabet.resources.icon_memory
import com.cojocari.alphabet.resources.icon_paint
import com.cojocari.alphabet.resources.icon_palette
import com.cojocari.alphabet.resources.icon_paw
import com.cojocari.alphabet.resources.icon_pencil
import com.cojocari.alphabet.resources.icon_rainbow
import com.cojocari.alphabet.resources.icon_read_picture
import com.cojocari.alphabet.resources.icon_shapes
import com.cojocari.alphabet.resources.icon_speaker
import com.cojocari.alphabet.resources.icon_spell
import com.cojocari.alphabet.resources.icon_star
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
    val owlBob by anim.animateFloat(-5f, 5f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "owl")

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Wide screens (landscape tablet / iPad) get the wide felt scene and a
        // side-by-side greeting; portrait keeps the tall scene and layout.
        val wide = maxWidth > maxHeight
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
            // The owl mascot: tap it for a friendly word.
            if (roomy) {
                FeltHupi(
                    Modifier
                        .size(62.dp)
                        .offset(y = owlBob.dp)
                        .bouncyClick { speaker.say(t.mascotLines.random()) },
                )
                Spacer(Modifier.weight(1f))
            }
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

        // Hupi's greeting in the felt speech bubble (same words the voice says).
        // In landscape the friends stand beside the bubble instead of the
        // scene being cropped around a centred column.
        val greeting: @Composable () -> Unit = {
            // Redesigned greeting: a proper felt speech bubble with the hello
            // big and warm on line one, the question smaller beneath it, a
            // felt star accent, and room to breathe. Same words the voice
            // says (t.greet), split for presentation only.
            val words = t.greet(progress.childName)
            val split = words.indexOfFirst { it == '!' || it == '.' }
            val hello = if (split >= 0) words.substring(0, split + 1) else words
            val question = if (split >= 0) words.substring(split + 1).trim() else ""
            FeltSpeechBubble(
                Modifier
                    .padding(top = 10.dp)
                    .width(if (roomy) 560.dp else 340.dp)
                    .height(if (roomy) 128.dp else 104.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 44.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FeltIcon(Res.drawable.icon_star, Modifier.size(if (roomy) 40.dp else 32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            hello,
                            fontSize = if (roomy) 32.sp else 25.sp,
                            fontWeight = FontWeight.Black,
                            color = FeltColors.Ink,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (question.isNotEmpty()) {
                            Text(
                                question,
                                fontSize = if (roomy) 23.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = FeltColors.Sky,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    FeltIcon(Res.drawable.icon_star, Modifier.size(if (roomy) 40.dp else 32.dp))
                }
            }
        }
        if (wide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
            ) {
                greeting()
                Spacer(Modifier.width(24.dp))
                FeltFox(Modifier.size(72.dp))
                FeltHupi(Modifier.size(104.dp))
                FeltBunny(Modifier.size(76.dp))
                FeltHedgehog(Modifier.size(62.dp))
            }
        } else {
            greeting()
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
            val wide = maxWidth > maxHeight
            val columns = when {
                !wide -> 2
                maxWidth > 900.dp -> 4
                else -> 3
            }
            val rows = World.entries.chunked(columns)
            val gap = 16.dp
            val tileWidth = (maxWidth - gap * (columns - 1)) / columns
            val tileHeight = ((maxHeight - gap * (rows.size - 1)) / rows.size).coerceIn(140.dp, 360.dp)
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
                                WorldTile(world.symbol, world.emoji, worldIcon(world), world.colors, world.label(t), tileHeight, delayIndex = world.ordinal) {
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
 * A big colourful felt world pillow: a solid felt card with a stitched border, a large symbol
 * ("ABC", "123"…) and a mascot emoji that bobs up and down.
 */
@Composable
private fun WorldTile(
    symbol: String,
    emoji: String,
    icon: DrawableResource?,
    colors: List<Color>,
    label: String,
    height: Dp,
    delayIndex: Int,
    onClick: () -> Unit,
) {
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
            .bouncyClick(onClick),
    ) {
        // Real felt patch, washed with the world's colour.
        FeltPatchImage(
            resource = Res.drawable.patch_square,
            tint = colors.first().copy(alpha = 0.5f),
            modifier = Modifier.fillMaxSize(),
        )
        // Decorative bubbles.
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.16f), radius = size.minDimension * 0.42f, center = Offset(size.width * 0.92f, size.height * 0.08f))
            drawCircle(Color.White.copy(alpha = 0.12f), radius = size.minDimension * 0.25f, center = Offset(size.width * 0.05f, size.height * 0.95f))
            drawCircle(Color.White.copy(alpha = 0.18f), radius = size.minDimension * 0.07f, center = Offset(size.width * 0.18f, size.height * 0.2f))
            drawCircle(Color.White.copy(alpha = 0.14f), radius = size.minDimension * 0.05f, center = Offset(size.width * 0.75f, size.height * 0.85f))
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text(
                symbol,
                fontSize = (height.value * 0.26f).coerceIn(40f, 86f).sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.rotate(tilt),
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(4f, 6f), 8f)),
            )
            com.cojocari.alphabet.ui.components.FitText(
                label,
                fontSize = (height.value * 0.12f).coerceIn(22f, 38f).sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.2f), Offset(2f, 3f), 4f)),
            )
        }
        // Felt icon where one fits the world; the mascot emoji otherwise.
        if (icon != null) {
            FeltIcon(
                icon,
                Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .offset(y = bob.dp)
                    .size((height.value * 0.24f).coerceIn(40f, 76f).dp),
            )
        } else {
            Text(
                emoji,
                fontSize = (height.value * 0.18f).coerceIn(30f, 60f).sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .offset(y = bob.dp),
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
                            .border(5.dp, color, RoundedCornerShape(32.dp))
                            .bouncyClick {
                                feltSounds.pop()
                                speaker.say(game.label(t))
                                onGame(game)
                            },
                    ) {
                        FeltPatchImage(
                            resource = Res.drawable.patch_square,
                            tint = FeltColors.Cream.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxSize(),
                        )
                        Column(
                            Modifier.fillMaxSize().padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            FeltIcon(gameIcon(game), Modifier.size((tileHeight.value * 0.36f).coerceIn(52f, 104f).dp))
                            Text(
                                game.label(t),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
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
    val height = if (roomy) 130.dp else 104.dp
    Box(
        modifier = Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .height(height)
            .shadow(12.dp, RoundedCornerShape(36.dp))
            .clip(RoundedCornerShape(36.dp))
            .bouncyClick(onClick),
    ) {
        // The wide orange felt patch, live text over it.
        FeltPatchImage(resource = Res.drawable.patch_orange, modifier = Modifier.fillMaxSize())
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
            .bouncyClick(onClick),
    ) {
        FeltPatchImage(
            resource = Res.drawable.patch_orange,
            tint = world.colors.first().copy(alpha = 0.45f),
            modifier = Modifier.fillMaxSize(),
        )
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
    GameId.Shapes -> Res.drawable.icon_shapes
    GameId.FreeDraw -> Res.drawable.icon_paint
    GameId.AnimalsFarm -> Res.drawable.icon_cow
    GameId.AnimalsWild -> Res.drawable.icon_lion
    GameId.AnimalsAll -> Res.drawable.icon_animals_all
}
