package com.cojocari.alphabet.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Original felt UI sounds (composeResources/files/sounds/*.wav, made by Muse to
 * recreate the felt video's soft music-box feeling; see docs/felt-design.md).
 * Short effects only for now: the music-box loop stays off until Adrian asks
 * for background music by default. [enabled] is checked on every play so the
 * parent sound-effects setting applies at once, and effects are kept quieter
 * than the voice. Playing an effect never stops or delays the voice.
 */
interface FeltSounds {
    fun poof()
    fun pop()
    fun success()
    fun tryAgain()
    fun sparkle()
    fun stitchZip()
    fun stop()
}

/** Silent fallback where no player is provided (previews, tests). */
object NoFeltSounds : FeltSounds {
    override fun poof() {}
    override fun pop() {}
    override fun success() {}
    override fun tryAgain() {}
    override fun sparkle() {}
    override fun stitchZip() {}
    override fun stop() {}
}

val LocalFeltSounds = staticCompositionLocalOf<FeltSounds> { NoFeltSounds }

/** File names under composeResources/files/sounds/. */
internal val FeltSoundFiles = listOf("poof", "pop", "success", "try-again", "sparkle", "stitch-zip")

/** A player for the whole app; it stops when the app composition goes away. */
@Composable
expect fun rememberFeltSounds(enabled: () -> Boolean): FeltSounds
