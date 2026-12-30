package com.cojocari.alphabet.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.LocalProgress
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FeltBlocks
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltHupi
import com.cojocari.alphabet.ui.components.FeltIcon
import com.cojocari.alphabet.ui.components.FeltPatchImage
import com.cojocari.alphabet.ui.components.FeltPillow
import com.cojocari.alphabet.ui.components.FeltPlayTriangle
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
import com.cojocari.alphabet.resources.icon_fish
import com.cojocari.alphabet.resources.icon_flower
import com.cojocari.alphabet.resources.icon_gear
import com.cojocari.alphabet.resources.icon_gift
import com.cojocari.alphabet.resources.icon_grapes
import com.cojocari.alphabet.resources.icon_ice_cream
import com.cojocari.alphabet.resources.icon_lion
import com.cojocari.alphabet.resources.icon_key
import com.cojocari.alphabet.resources.icon_memory
import com.cojocari.alphabet.resources.icon_moon
import com.cojocari.alphabet.resources.icon_music
import com.cojocari.alphabet.resources.icon_paint
import com.cojocari.alphabet.resources.icon_palette
import com.cojocari.alphabet.resources.icon_paw
import com.cojocari.alphabet.resources.icon_pencil
import com.cojocari.alphabet.resources.icon_read_picture
import com.cojocari.alphabet.resources.icon_rocket
import com.cojocari.alphabet.resources.icon_rainbow
import com.cojocari.alphabet.resources.icon_speaker
import com.cojocari.alphabet.resources.icon_spell
import com.cojocari.alphabet.resources.icon_star
import com.cojocari.alphabet.resources.shape_circle
import com.cojocari.alphabet.resources.shape_star
import com.cojocari.alphabet.resources.icon_subtract
import com.cojocari.alphabet.resources.icon_sun
import com.cojocari.alphabet.resources.icon_trace_big
import com.cojocari.alphabet.resources.icon_trace_small
import com.cojocari.alphabet.resources.icon_which_word
import org.jetbrains.compose.resources.DrawableResource
import com.cojocari.alphabet.ui.components.FitText
import com.cojocari.alphabet.ui.components.LanguagePicker
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.asFixedSp
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.stitchedRing
import com.cojocari.alphabet.ui.components.isCompactWidth
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.theme.Ink

/**
 * The first screen (design A1, picked by Adrian 2026-12-15): a big Hupi in front of his adventure,
 * the seven worlds as felt buttons and nothing in the background. The stars open the sticker book;
 * language and settings are in the grown-ups' corner (the small gear).
 *
 * Every size is a share of the window, so everything fits without scrolling on any phone or tablet.
 */
@Composable
fun HomeScreen(
    onWorld: (World) -> Unit,
    onStory: () -> Unit,
    onStickers: () -> Unit,
    onParent: () -> Unit,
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

    val openStory = {
        sfx.tap()
        speaker.say(language.story.title)
        onStory()
    }
    val talk = { speaker.say(t.mascotLines.random()) }
    val worldButton: @Composable (World, Dp, Dp, Boolean) -> Unit = { world, width, height, wide ->
        WorldButton(world, world.label(t), width, height, wide) {
            feltSounds.pop()
            speaker.say(world.label(t))
            onWorld(world)
        }
    }

    // A calmer, lighter linen than on the other screens, with no scenery: nothing competes with the buttons.
    Box(Modifier.fillMaxSize().background(Color(0xFFFBF1E3).copy(alpha = 0.6f)))
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        HomeTopBar(onStickers, onParent)
        if (!speaker.hasVoice) {
            Text(t.missingVoice, fontSize = 16.sp, color = Ink, modifier = Modifier.padding(top = 6.dp))
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val w = maxWidth
            val h = maxHeight
            val gap = if (w < 480.dp) 12.dp else 16.dp
            // The first 6 worlds go in a 2×3 or 3×2 grid; Animals and Experiments are wide buttons.
            val grid = World.entries.dropLast(2)
            val wide1 = World.Animals
            val wide2 = World.Experiments
            if (w > h) {
                // Landscape tablets: Hupi on the left, the worlds on the right.
                val panel = w * 0.34f
                val right = w - panel - gap * 1.5f
                val tileHeight = (h - gap * 4) / 3.4f
                Row(Modifier.padding(top = gap), horizontalArrangement = Arrangement.spacedBy(gap * 1.5f)) {
                    StoryCardTall(language.story.title, panel, h - gap, openStory, talk)
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        grid.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                row.forEach { worldButton(it, (right - gap * 2) / 3, tileHeight, false) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            worldButton(wide1, (right - gap) / 2, tileHeight * 0.72f, true)
                            worldButton(wide2, (right - gap) / 2, tileHeight * 0.72f, true)
                        }
                    }
                }
            } else {
                val hero = minOf(h * 0.26f, w * 0.56f)
                val tileHeight = (h - hero - gap * 5) / 4.5f
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    StoryCard(language.story.title, w, hero, openStory, talk)
                    grid.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            row.forEach { worldButton(it, (w - gap) / 2, tileHeight, false) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        worldButton(wide1, (w - gap) / 2, tileHeight * 0.82f, true)
                        worldButton(wide2, (w - gap) / 2, tileHeight * 0.82f, true)
                    }
                }
            }
        }
    }
}

/** The grown-ups' gear and the language flags on the left; the stars (sticker book), day streak and daily gift on the right. */
@Composable
private fun HomeTopBar(onStickers: () -> Unit, onParent: () -> Unit) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val progress = LocalProgress.current
    val t = LocalLanguage.current.strings
    val roomy = com.cojocari.alphabet.ui.components.windowWidthDp() >= 600
    val compact = isCompactWidth()
    val anim = rememberInfiniteTransition(label = "gift")
    val giftWiggle by anim.animateFloat(-12f, 12f, infiniteRepeatable(tween(300), RepeatMode.Reverse), label = "gift")
    val pill: @Composable (() -> Unit, @Composable () -> Unit) -> Unit = { onClick, content ->
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(FeltColors.Cream)
                .stitchedBorder(color = FeltColors.LinenDark, corner = 32.dp, inset = 4.dp)
                .bouncyClick { onClick() }
                .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        // Small and out of the way, behind the parental gate.
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(FeltColors.Cream)
                .stitchedRing(color = FeltColors.LinenDark)
                .semantics { contentDescription = t.parentTitle }
                .bouncyClick(onParent),
            contentAlignment = Alignment.Center,
        ) { FeltIcon(Res.drawable.icon_gear, Modifier.size(34.dp)) }
        LanguagePicker(height = 48.dp, modifier = Modifier.padding(start = 8.dp))
        Spacer(Modifier.weight(1f))
        pill({ sfx.tap(); onStickers() }) {
            FeltIcon(Res.drawable.icon_star, Modifier.size(32.dp))
            Text(
                "${progress.stars}",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFF77F00),
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        if (roomy && progress.streak > 0) {
            Spacer(Modifier.width(10.dp))
            pill({ sfx.tap(); speaker.say(t.streak(progress.streak)) }) {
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
                    .padding(start = if (compact) 6.dp else 10.dp)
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
    }
}

private val StoryOrange = Color(0xFFF9731A)
private val OnFelt = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.25f), Offset(1f, 2f), 4f))

/** Hupi's Adventure on phones and portrait tablets: Hupi, the main character, stands in front of the card. */
@Composable
private fun StoryCard(title: String, width: Dp, height: Dp, onStory: () -> Unit, onHupi: () -> Unit) {
    val card = height * 0.56f
    val hupi = height * 0.97f
    Box(Modifier.size(width, height)) {
        FeltPillow(StoryOrange, width, card, Modifier.align(Alignment.BottomCenter).bouncyClick(onStory)) {
            Row(
                Modifier.fillMaxSize().padding(start = hupi * 0.95f, end = card * 0.18f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FitText(
                    title,
                    modifier = Modifier.weight(1f),
                    fontSize = (card * 0.185f).asFixedSp(),
                    maxLines = 2,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    style = OnFelt,
                )
                FeltPlayTriangle(card * 0.34f)
            }
        }
        FeltHupi(
            Modifier.align(Alignment.BottomStart).offset(y = -card * 0.05f).size(hupi * 0.95f, hupi).bouncyClick(onHupi),
            outline = HupiWithoutFloor,
        )
    }
}

/** The same card for landscape tablets: Hupi above, the title and ▶ under his feet. */
@Composable
private fun StoryCardTall(title: String, width: Dp, height: Dp, onStory: () -> Unit, onHupi: () -> Unit) {
    val words = height * 0.18f
    val hupi = minOf(height * 0.76f, width * 0.98f)
    Box(Modifier.size(width, height)) {
        FeltPillow(
            StoryOrange, width, words + hupi * 0.48f,
            Modifier.align(Alignment.BottomCenter).bouncyClick(onStory),
            roundness = 0.18f,
        ) {
            Row(
                Modifier.align(Alignment.BottomCenter).height(words).padding(start = width * 0.09f, end = width * 0.09f, bottom = words * 0.14f),
                horizontalArrangement = Arrangement.spacedBy(width * 0.04f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FitText(
                    title,
                    modifier = Modifier.weight(1f, fill = false),
                    fontSize = minOf(words * 0.36f, width * 0.10f).asFixedSp(),
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    style = OnFelt,
                )
                FeltPlayTriangle(words * 0.46f)
            }
        }
        FeltHupi(
            Modifier.align(Alignment.BottomCenter).offset(y = -words).size(hupi * 0.95f, hupi).bouncyClick(onHupi),
            outline = HupiWithoutFloor,
        )
    }
}

/** A world on the home screen: its picture on a white felt circle and its name; [wide] puts them side by side. */
@Composable
private fun WorldButton(world: World, label: String, width: Dp, height: Dp, wide: Boolean, onClick: () -> Unit) {
    val disc = if (wide) minOf(height * 0.74f, width * 0.32f) else minOf(height * 0.58f, width * 0.56f)
    val picture: @Composable () -> Unit = {
        Box(Modifier.size(disc).clip(CircleShape).background(Color(0xFFFFFDF6)), contentAlignment = Alignment.Center) {
            when (world) {
                World.Letters ->
                    FeltBlocks("ABC", listOf(Color(0xFFF08A24), Color(0xFF2E9E4F), Color(0xFFE4572E)), disc * 0.62f)
                World.Numbers ->
                    FeltBlocks("123", listOf(Color(0xFF7B4B94), Color(0xFFE4572E), Color(0xFF17A398)), disc * 0.62f)
                else -> FeltIcon(worldIcon(world), Modifier.size(disc * 0.74f))
            }
        }
    }
    val name: @Composable (Dp) -> Unit = { size ->
        FitText(
            label,
            fontSize = size.asFixedSp(),
            fontWeight = FontWeight.Black,
            color = Color.White,
            style = OnFelt,
        )
    }
    FeltPillow(homeColor(world), width, height, Modifier.bouncyClick(onClick), roundness = 0.26f) {
        if (wide) {
            // The side margins keep long names ("Experiments") inside the stitching on phones.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = height * 0.17f),
                horizontalArrangement = Arrangement.spacedBy(minOf(height * 0.22f, width * 0.05f), Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                picture()
                name(minOf(height * 0.26f, width * 0.088f))
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(start = height * 0.19f, end = height * 0.19f, top = height * 0.09f, bottom = height * 0.135f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                picture()
                name(minOf(height * 0.155f, width * 0.12f))
            }
        }
    }
}

/** Strong felt colours for the home buttons, all different, with white names on them. */
private fun homeColor(world: World): Color = when (world) {
    World.Letters -> Color(0xFFE63E7B)
    World.Numbers -> Color(0xFF1E88D8)
    World.Reading -> Color(0xFF8E5BD0)
    World.Writing -> Color(0xFF3FAE52)
    World.Math -> Color(0xFFF2542D)
    World.Art -> Color(0xFFF5A000)
    World.Animals -> Color(0xFF17A398)
    World.Experiments -> Color(0xFF7048E8)
}

/** Hupi's outline in hupi.webp from the wings down: leaves out the pale photo floor around the feet. */
private val HupiWithoutFloor = GenericShape { size, _ ->
    // Points in the picture's own pixels (855 × 900), from the bottom right, around the feet, to the left wing.
    val points = listOf(
        855 to 0, 855 to 700, 735 to 805, 680 to 818, 700 to 850, 696 to 868, 655 to 876, 635 to 886, 590 to 888, 558 to 884,
        545 to 868, 542 to 855, 440 to 855, 433 to 880, 415 to 887, 350 to 886, 325 to 880, 320 to 874, 285 to 870,
        276 to 855, 282 to 840, 300 to 828, 285 to 815, 262 to 796, 250 to 777, 238 to 750, 0 to 750, 0 to 0,
    )
    points.forEachIndexed { i, (x, y) ->
        val px = size.width * x / 855f
        val py = size.height * y / 900f
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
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
    World.Experiments -> Res.drawable.icon_rocket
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
