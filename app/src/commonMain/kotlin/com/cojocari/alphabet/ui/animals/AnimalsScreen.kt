package com.cojocari.alphabet.ui.animals

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.AnimalSoundPlayer
import com.cojocari.alphabet.audio.rememberAnimalSoundPlayer
import com.cojocari.alphabet.platform.canShowEmoji
import com.cojocari.alphabet.platform.PlatformBackHandler
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.data.Animal
import com.cojocari.alphabet.data.DemoWildAnimals
import com.cojocari.alphabet.data.Habitat
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.FitText
import com.cojocari.alphabet.ui.components.LocalGameAccess
import com.cojocari.alphabet.ui.components.FeltAnimalPicture
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltSpeechBubble
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.RoundButton
import com.cojocari.alphabet.ui.components.TopBar
import com.cojocari.alphabet.ui.components.bouncyClick
import com.cojocari.alphabet.ui.components.stitchedBorder
import com.cojocari.alphabet.ui.components.stitchedRing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Animal sounds. First a grid of animals; tapping one opens it big, plays its sound and
 * says "The cow says moo!". Tapping the big animal plays the sound again. Arrows, swiping
 * and the strip of all animals at the bottom jump straight to any other animal.
 * In the free demo only the farm and the first wild animals are open.
 */
@Composable
fun AnimalsScreen(onBack: () -> Unit, all: List<Animal>, title: String, titleEmoji: String) {
    // Newer emoji (the donkey 🫏 is from 2022) show as empty boxes on older systems:
    // skip those unless a felt picture replaces the emoji (the donkey has one now).
    val animals = remember(all) {
        all.filter { canShowEmoji(it.emoji) || com.cojocari.alphabet.ui.components.feltIconForAnimal(it.key) != null }
    }
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val access = LocalGameAccess.current
    val t = LocalLanguage.current.strings
    val player = rememberAnimalSoundPlayer()
    DisposableEffect(Unit) { onDispose { player.stop() } }

    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var greeted by rememberSaveable { mutableStateOf(false) }

    fun locked(a: Animal) = access.demo && a.habitat == Habitat.Wild && a.key !in DemoWildAnimals

    fun open(i: Int) {
        sfx.tap()
        if (locked(animals[i])) {
            speaker.say(t.askGrownUp)
            access.unlock()
        } else {
            selected = i
        }
    }

    LaunchedEffect(Unit) {
        if (!greeted) {
            greeted = true
            speaker.say(t.animalsHint)
        }
    }

    PlatformBackHandler(enabled = selected >= 0) {
        player.stop()
        selected = -1
    }

    if (selected < 0) {
        AnimalGrid(onBack, animals, title, titleEmoji, ::locked, ::open)
    } else {
        AnimalDetail(
            animals = animals,
            index = selected.coerceAtMost(animals.lastIndex),
            player = player,
            locked = ::locked,
            onSelect = ::open,
            onClose = {
                player.stop()
                selected = -1
            },
        )
    }
}

@Composable
private fun AnimalGrid(
    onBack: () -> Unit,
    animals: List<Animal>,
    title: String,
    titleEmoji: String,
    locked: (Animal) -> Boolean,
    onOpen: (Int) -> Unit,
) {
    val t = LocalLanguage.current.strings
    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = onBack) {
            Row(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(FeltColors.Mint)
                    .stitchedBorder(corner = 28.dp, inset = 5.dp)
                    .padding(horizontal = 22.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FeltPicture(titleEmoji, size = 36.dp, fallbackSize = 28.sp)
                Text(
                    title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = FeltColors.Cream,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(animals) { i, a ->
                val isLocked = locked(a)
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .background(FeltColors.Cream)
                        .bouncyClick { onOpen(i) }
                        .stitchedBorder(color = a.color, corner = 28.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .alpha(if (isLocked) 0.4f else 1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        FeltAnimalPicture(a.key, a.emoji, size = 84.dp, fallbackSize = 64.sp)
                        Text(
                            t.animalName(a),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = a.color,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(38.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(FeltColors.Sunshine)
                                .stitchedRing(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🔒", fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalDetail(
    animals: List<Animal>,
    index: Int,
    player: AnimalSoundPlayer,
    locked: (Animal) -> Boolean,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit,
) {
    val speaker = LocalSpeaker.current
    val t = LocalLanguage.current.strings
    val scope = rememberCoroutineScope()
    val animal = animals[index]
    // 0 → 1 while the animal "talks": drives the wiggle and the bubble pop.
    val talk = remember { Animatable(1f) }

    suspend fun sound(): Long {
        speaker.stop()
        scope.launch {
            talk.snapTo(0f)
            talk.animateTo(1f, tween(900))
        }
        return player.play(animal.key)
    }

    // Arriving at an animal: its sound, then "The cow says moo!".
    LaunchedEffect(index) {
        val ms = sound()
        delay(ms + 200)
        speaker.say(t.animalSays(animal))
    }

    fun go(delta: Int) {
        var i = index
        repeat(animals.size) {
            i = (i + delta + animals.size) % animals.size
            if (!locked(animals[i])) {
                onSelect(i)
                return
            }
        }
    }

    val strip = rememberLazyListState()
    LaunchedEffect(index) { strip.animateScrollToItem((index - 3).coerceAtLeast(0)) }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        TopBar(onBack = onClose) {
            RoundButton("🔊", FeltColors.Sunshine, onClick = { speaker.say(t.animalSays(animal)) }, size = 64.dp)
        }

        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it * dir } + scaleIn(initialScale = 0.8f) + fadeIn())
                    .togetherWith(slideOutHorizontally { -it * dir } + fadeOut())
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .pointerInput(index) {
                    var dragged = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragged = 0f },
                        onDragEnd = { if (dragged < -80f) go(1) else if (dragged > 80f) go(-1) },
                    ) { _, amount -> dragged += amount }
                },
            label = "animal",
        ) { i ->
            val a = animals[i]
            val p = if (i == index) talk.value else 1f
            val wiggle = sin(p * 4 * PI).toFloat() * 12f * (1 - p)
            val pop = 1f + 0.12f * sin(p * PI).toFloat()
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(12.dp, RoundedCornerShape(40.dp))
                    .clip(RoundedCornerShape(40.dp))
                    .background(FeltColors.Cream)
                    .bouncyClick { scope.launch { sound() } }
                    .stitchedBorder(color = a.color, corner = 40.dp, inset = 9.dp),
            ) {
                // Read here: inside the Column below, maxWidth/maxHeight aren't reachable (scope rules).
                val short = maxHeight < 340.dp
                val emojiSize = with(LocalDensity.current) { (minOf(maxWidth, maxHeight) * 0.42f).toSp() }
                val pictureSize = minOf(maxWidth, maxHeight) * if (short) 0.38f else 0.46f
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    // Felt speech bubble with the sound: "Moo!"
                    FeltSpeechBubble(
                        modifier = Modifier.graphicsLayer { scaleX = pop; scaleY = pop },
                    ) {
                        // Shrinks rather than break "Cock-a-doodle-doo!" in the middle of a word.
                        FitText(
                            t.animalSound(a),
                            fontSize = if (short) 28.sp else 40.sp,
                            fontWeight = FontWeight.Black,
                            color = a.color,
                            maxLines = 2,
                            modifier = Modifier.padding(horizontal = 30.dp, vertical = 12.dp),
                        )
                    }
                    FeltAnimalPicture(
                        a.key,
                        a.emoji,
                        size = pictureSize,
                        fallbackSize = emojiSize,
                        modifier = Modifier.graphicsLayer {
                            rotationZ = wiggle
                            scaleX = pop
                            scaleY = pop
                        },
                    )
                    Text(
                        t.animalName(a),
                        fontSize = if (short) 32.sp else 48.sp,
                        fontWeight = FontWeight.Black,
                        color = FeltColors.Cream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .shadow(5.dp, RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(a.color)
                            .stitchedBorder(corner = 30.dp, inset = 5.dp)
                            .padding(horizontal = 30.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RoundButton("⬅️", FeltColors.Sky, onClick = { go(-1) }, size = 80.dp)
            RoundButton("➡️", FeltColors.Sky, onClick = { go(1) }, size = 80.dp)
        }

        // Shortcut to every animal.
        LazyRow(
            state = strip,
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            itemsIndexed(animals) { i, a ->
                val isLocked = locked(a)
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(if (i == index) a.color else FeltColors.Cream)
                        .bouncyClick { onSelect(i) }
                        .stitchedRing(color = if (i == index) FeltColors.StitchCream else a.color),
                    contentAlignment = Alignment.Center,
                ) {
                    FeltAnimalPicture(a.key, a.emoji, size = 44.dp, fallbackSize = 32.sp, modifier = Modifier.alpha(if (isLocked) 0.35f else 1f))
                    if (isLocked) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(FeltColors.Sunshine)
                                .stitchedRing(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🔒", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
