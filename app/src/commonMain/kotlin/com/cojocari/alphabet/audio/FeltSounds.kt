package com.cojocari.alphabet.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Original felt UI sounds (WAV files in composeResources/files/sounds, made by Muse to
 * recreate the felt video's soft music-box feeling; see docs/felt-design.md).
 * Adrian's call (2026-12-10): the music-box loop plays quietly on the home
 * screen and story map only, and stops in games and story scenes so it never
 * competes with the voice or the task. [enabled] is checked on every play so the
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
    /** Start/stop the quiet music-box loop (home + story map only). */
    fun music(on: Boolean)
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
    override fun music(on: Boolean) {}
    override fun stop() {}
}

val LocalFeltSounds = staticCompositionLocalOf<FeltSounds> { NoFeltSounds }

/** File names under composeResources/files/sounds/. */
internal val FeltSoundFiles = listOf("poof", "pop", "success", "try-again", "sparkle", "stitch-zip")

/**
 * Plays the music-box loop while this composable is on screen (home, story
 * map) and stops it when the screen leaves or the parent sound setting turns
 * off. [enabled] is the parent sound-effects setting, passed as state so
 * toggling it applies at once.
 */
@Composable
fun FeltMusic(enabled: Boolean) {
    val sounds = LocalFeltSounds.current
    DisposableEffect(sounds, enabled) {
        sounds.music(enabled)
        onDispose { sounds.music(false) }
    }
}

/** A player for the whole app; it stops when the app composition goes away. */
@Composable
expect fun rememberFeltSounds(enabled: () -> Boolean): FeltSounds
