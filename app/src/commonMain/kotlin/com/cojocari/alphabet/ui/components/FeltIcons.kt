package com.cojocari.alphabet.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.resources.Res
import com.cojocari.alphabet.resources.hupi
import com.cojocari.alphabet.resources.fox
import com.cojocari.alphabet.resources.hedgehog
import com.cojocari.alphabet.resources.icon_cow
import com.cojocari.alphabet.resources.shape_heart
import com.cojocari.alphabet.resources.icon_ball
import com.cojocari.alphabet.resources.icon_bed
import com.cojocari.alphabet.resources.icon_butterfly
import com.cojocari.alphabet.resources.icon_castle
import com.cojocari.alphabet.resources.icon_crab
import com.cojocari.alphabet.resources.icon_crown
import com.cojocari.alphabet.resources.icon_cup
import com.cojocari.alphabet.resources.icon_gem
import com.cojocari.alphabet.resources.icon_octopus
import com.cojocari.alphabet.resources.icon_panda
import com.cojocari.alphabet.resources.icon_penguin
import com.cojocari.alphabet.resources.icon_pizza
import com.cojocari.alphabet.resources.icon_sunflower
import com.cojocari.alphabet.resources.icon_tree
import com.cojocari.alphabet.resources.icon_tropical_fish
import com.cojocari.alphabet.resources.icon_unicorn
import com.cojocari.alphabet.resources.icon_bus
import com.cojocari.alphabet.resources.icon_cake
import com.cojocari.alphabet.resources.icon_milk
import com.cojocari.alphabet.resources.icon_apple
import com.cojocari.alphabet.resources.icon_back
import com.cojocari.alphabet.resources.icon_balloon
import com.cojocari.alphabet.resources.icon_banana
import com.cojocari.alphabet.resources.icon_bear
import com.cojocari.alphabet.resources.icon_bee
import com.cojocari.alphabet.resources.icon_bird
import com.cojocari.alphabet.resources.icon_bunny_pic
import com.cojocari.alphabet.resources.icon_car
import com.cojocari.alphabet.resources.icon_cat
import com.cojocari.alphabet.resources.icon_chick
import com.cojocari.alphabet.resources.icon_cloud
import com.cojocari.alphabet.resources.icon_cookie
import com.cojocari.alphabet.resources.icon_cow_full
import com.cojocari.alphabet.resources.icon_cricket
import com.cojocari.alphabet.resources.icon_dog
import com.cojocari.alphabet.resources.icon_dolphin
import com.cojocari.alphabet.resources.icon_donkey
import com.cojocari.alphabet.resources.icon_duck
import com.cojocari.alphabet.resources.icon_egg
import com.cojocari.alphabet.resources.icon_elephant
import com.cojocari.alphabet.resources.icon_fish
import com.cojocari.alphabet.resources.icon_flower
import com.cojocari.alphabet.resources.icon_frog
import com.cojocari.alphabet.resources.icon_gear
import com.cojocari.alphabet.resources.icon_gift
import com.cojocari.alphabet.resources.icon_giraffe
import com.cojocari.alphabet.resources.icon_grapes
import com.cojocari.alphabet.resources.icon_goat
import com.cojocari.alphabet.resources.icon_hen
import com.cojocari.alphabet.resources.icon_hippo
import com.cojocari.alphabet.resources.icon_horse
import com.cojocari.alphabet.resources.icon_house_pic
import com.cojocari.alphabet.resources.icon_ice_cream
import com.cojocari.alphabet.resources.icon_jeans
import com.cojocari.alphabet.resources.icon_key
import com.cojocari.alphabet.resources.icon_koala
import com.cojocari.alphabet.resources.icon_ladybug
import com.cojocari.alphabet.resources.icon_lion_pic
import com.cojocari.alphabet.resources.icon_monkey
import com.cojocari.alphabet.resources.icon_moon
import com.cojocari.alphabet.resources.icon_mouse
import com.cojocari.alphabet.resources.icon_nose
import com.cojocari.alphabet.resources.icon_orange
import com.cojocari.alphabet.resources.icon_parrot
import com.cojocari.alphabet.resources.icon_pig
import com.cojocari.alphabet.resources.icon_queen
import com.cojocari.alphabet.resources.icon_rainbow_pic
import com.cojocari.alphabet.resources.icon_rocket
import com.cojocari.alphabet.resources.icon_rooster
import com.cojocari.alphabet.resources.icon_sheep
import com.cojocari.alphabet.resources.icon_ship
import com.cojocari.alphabet.resources.icon_snake
import com.cojocari.alphabet.resources.icon_speaker
import com.cojocari.alphabet.resources.icon_star
import com.cojocari.alphabet.resources.icon_strawberry
import com.cojocari.alphabet.resources.icon_sun
import com.cojocari.alphabet.resources.icon_tiger
import com.cojocari.alphabet.resources.icon_toy
import com.cojocari.alphabet.resources.icon_train
import com.cojocari.alphabet.resources.icon_top_hat
import com.cojocari.alphabet.resources.icon_turtle
import com.cojocari.alphabet.resources.icon_umbrella
import com.cojocari.alphabet.resources.icon_violin
import com.cojocari.alphabet.resources.icon_waffle
import com.cojocari.alphabet.resources.icon_whale
import com.cojocari.alphabet.resources.icon_which_word
import com.cojocari.alphabet.resources.icon_wolf
import com.cojocari.alphabet.resources.icon_xylophone
import com.cojocari.alphabet.resources.icon_yellow
import com.cojocari.alphabet.resources.icon_yoyo
import com.cojocari.alphabet.resources.icon_zebra
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Felt picture for a letter/animal/UI emoji, or null to keep the emoji.
 * Cloud, toy and yo-yo use the redone felt icons (pale blue cloud,
 * sitting teddy, red/teal yo-yo).
 */
fun feltIconForEmoji(emoji: String): DrawableResource? = when (emoji.trim()) {
    "🍎" -> Res.drawable.icon_apple
    "🐝" -> Res.drawable.icon_bee
    "🐱", "🐈" -> Res.drawable.icon_cat
    "🐶", "🐕" -> Res.drawable.icon_dog
    "🐘" -> Res.drawable.icon_elephant
    "🐟" -> Res.drawable.icon_fish
    "🦒" -> Res.drawable.icon_giraffe
    "🏠" -> Res.drawable.icon_house_pic
    "🍦" -> Res.drawable.icon_ice_cream
    "👖" -> Res.drawable.icon_jeans
    "🔑" -> Res.drawable.icon_key
    "🦁" -> Res.drawable.icon_lion_pic
    "🌙" -> Res.drawable.icon_moon
    "👃" -> Res.drawable.icon_nose
    "🍊" -> Res.drawable.icon_orange
    "🐷", "🐖" -> Res.drawable.icon_pig
    "👸" -> Res.drawable.icon_queen
    "🌈" -> Res.drawable.icon_rainbow_pic
    "☀️", "☀" -> Res.drawable.icon_sun
    "🐢" -> Res.drawable.icon_turtle
    "☂️", "☂" -> Res.drawable.icon_umbrella
    "🎻" -> Res.drawable.icon_violin
    "🐳", "🐋" -> Res.drawable.icon_whale
    "🎼" -> Res.drawable.icon_xylophone
    "💛" -> Res.drawable.icon_yellow
    "🦓" -> Res.drawable.icon_zebra
    "🍌" -> Res.drawable.icon_banana
    "🍪" -> Res.drawable.icon_cookie
    "🚗", "🚙" -> Res.drawable.icon_car
    "🐬" -> Res.drawable.icon_dolphin
    "🌸" -> Res.drawable.icon_flower
    "🦛" -> Res.drawable.icon_hippo
    "🐰" -> Res.drawable.icon_bunny_pic
    "🐨" -> Res.drawable.icon_koala
    "🥚" -> Res.drawable.icon_egg
    "❓" -> Res.drawable.icon_which_word
    "🚀" -> Res.drawable.icon_rocket
    "🚂" -> Res.drawable.icon_train
    "🐻" -> Res.drawable.icon_bear
    "🚢" -> Res.drawable.icon_ship
    "🧇" -> Res.drawable.icon_waffle
    "☁️", "☁" -> Res.drawable.icon_cloud
    "🧸" -> Res.drawable.icon_toy
    "🪀" -> Res.drawable.icon_yoyo
    "🐸" -> Res.drawable.icon_frog
    "🍇" -> Res.drawable.icon_grapes
    "🎩" -> Res.drawable.icon_top_hat
    // Counting pictures in the sums (addition, subtraction, Compare).
    "🐞" -> Res.drawable.icon_ladybug
    "🍓" -> Res.drawable.icon_strawberry
    "⭐", "🌟" -> Res.drawable.icon_star
    "🎈" -> Res.drawable.icon_balloon
    "🐤", "🐥" -> Res.drawable.icon_chick
    "🦆" -> Res.drawable.icon_duck
    // Felt pictures that already exist (Animals world, story friends, shapes), for words, stickers and stories.
    "🐮" -> Res.drawable.icon_cow
    "🐄" -> Res.drawable.icon_cow_full
    "🐔" -> Res.drawable.icon_hen
    "🐓" -> Res.drawable.icon_rooster
    "🐑" -> Res.drawable.icon_sheep
    "🐐" -> Res.drawable.icon_goat
    "🐴", "🐎" -> Res.drawable.icon_horse
    "🐍" -> Res.drawable.icon_snake
    "🐯", "🐅" -> Res.drawable.icon_tiger
    "🐵", "🐒" -> Res.drawable.icon_monkey
    "🐭", "🐁" -> Res.drawable.icon_mouse
    "🦜" -> Res.drawable.icon_parrot
    "🐺" -> Res.drawable.icon_wolf
    "🫏" -> Res.drawable.icon_donkey
    "🦗" -> Res.drawable.icon_cricket
    "🐦" -> Res.drawable.icon_bird
    "🦉" -> Res.drawable.hupi
    "🦊" -> Res.drawable.fox
    "🦔" -> Res.drawable.hedgehog
    "❤️", "❤", "♥" -> Res.drawable.shape_heart
    "★" -> Res.drawable.icon_star
    // Muse's new felt pictures (2026-12-10).
    "⚽" -> Res.drawable.icon_ball
    "🛏️", "🛏" -> Res.drawable.icon_bed
    "🦋" -> Res.drawable.icon_butterfly
    "🏰" -> Res.drawable.icon_castle
    "🦀" -> Res.drawable.icon_crab
    "👑" -> Res.drawable.icon_crown
    "☕", "☕️" -> Res.drawable.icon_cup
    "💎" -> Res.drawable.icon_gem
    "🐙" -> Res.drawable.icon_octopus
    "🐼" -> Res.drawable.icon_panda
    "🐧" -> Res.drawable.icon_penguin
    "🍕" -> Res.drawable.icon_pizza
    "🌻" -> Res.drawable.icon_sunflower
    "🌳" -> Res.drawable.icon_tree
    "🐠" -> Res.drawable.icon_tropical_fish
    "🦄" -> Res.drawable.icon_unicorn
    "🚌" -> Res.drawable.icon_bus
    "🎂" -> Res.drawable.icon_cake
    "🥛" -> Res.drawable.icon_milk
    // UI buttons.
    "🔊" -> Res.drawable.icon_speaker
    "⬅️", "⬅", "➡️", "➡" -> Res.drawable.icon_back
    // "🏠" above (felt house) doubles as the home button.
    "⚙️", "⚙" -> Res.drawable.icon_gear
    "🎁" -> Res.drawable.icon_gift
    else -> null
}

/** Felt animal for an Animals.kt key, or null to keep the emoji. */
fun feltIconForAnimal(key: String): DrawableResource? = when (key) {
    "cow" -> Res.drawable.icon_cow_full
    "pig" -> Res.drawable.icon_pig
    "sheep" -> Res.drawable.icon_sheep
    "goat" -> Res.drawable.icon_goat
    "horse" -> Res.drawable.icon_horse
    "hen" -> Res.drawable.icon_hen
    "rooster" -> Res.drawable.icon_rooster
    "chick" -> Res.drawable.icon_chick
    "duck" -> Res.drawable.icon_duck
    "donkey" -> Res.drawable.icon_donkey
    "dog" -> Res.drawable.icon_dog
    "cat" -> Res.drawable.icon_cat
    "mouse" -> Res.drawable.icon_mouse
    "lion" -> Res.drawable.icon_lion_pic
    "elephant" -> Res.drawable.icon_elephant
    "monkey" -> Res.drawable.icon_monkey
    "wolf" -> Res.drawable.icon_wolf
    "bear" -> Res.drawable.icon_bear
    "tiger" -> Res.drawable.icon_tiger
    "owl" -> Res.drawable.hupi
    "snake" -> Res.drawable.icon_snake
    "frog" -> Res.drawable.icon_frog
    "bee" -> Res.drawable.icon_bee
    "bird" -> Res.drawable.icon_bird
    "cricket" -> Res.drawable.icon_cricket
    "parrot" -> Res.drawable.icon_parrot
    "whale" -> Res.drawable.icon_whale
    "dolphin" -> Res.drawable.icon_dolphin
    else -> null
}

/**
 * A felt picture where [emoji] has one, the emoji itself otherwise.
 * [size] is the felt image box; [fallbackSize] the emoji font size.
 */
@Composable
fun FeltPicture(
    emoji: String,
    size: Dp,
    modifier: Modifier = Modifier,
    fallbackSize: TextUnit = (size.value * 0.85f).sp,
) {
    val icon = feltIconForEmoji(emoji)
    if (icon != null) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit,
        )
    } else {
        Text(emoji, fontSize = fallbackSize, modifier = modifier)
    }
}

/** Felt animal picture by key, emoji fallback. */
@Composable
fun FeltAnimalPicture(
    key: String,
    emoji: String,
    size: Dp,
    modifier: Modifier = Modifier,
    fallbackSize: TextUnit = (size.value * 0.85f).sp,
) {
    val icon = feltIconForAnimal(key)
    if (icon != null) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = modifier.size(size),
            contentScale = ContentScale.Fit,
        )
    } else {
        Text(emoji, fontSize = fallbackSize, modifier = modifier)
    }
}

/** True when [emoji] is the forward arrow, drawn as the felt back icon flipped. */
fun isForwardArrow(emoji: String): Boolean = emoji.trim() == "➡️" || emoji.trim() == "➡"

/** Modifier flipping a felt back-arrow into a forward arrow. */
fun Modifier.flipHorizontally(): Modifier = graphicsLayer { scaleX = -1f }

