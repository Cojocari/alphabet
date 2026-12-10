@file:OptIn(ExperimentalForeignApi::class)

package com.cojocari.alphabet.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.cojocari.alphabet.resources.Res
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSURL

/**
 * [FeltSounds] on iOS: AVAudioPlayer plays the WAV files from the Compose
 * resources bundle (Res.getUri gives their path; see docs/felt-design.md).
 * One player per effect, kept ready so taps answer at once.
 */
class IosFeltSounds(private val enabled: () -> Boolean) : FeltSounds {
    private val players = HashMap<String, AVAudioPlayer>()

    init {
        for (name in FeltSoundFiles) {
            runCatching {
                val url = NSURL.URLWithString(Res.getUri("files/sounds/$name.wav")) ?: return@runCatching
                AVAudioPlayer(contentsOfURL = url, error = null)?.let {
                    it.volume = 0.55f
                    it.prepareToPlay()
                    players[name] = it
                }
            }
        }
    }

    private fun play(name: String, volume: Float = 0.55f) {
        if (!enabled()) return
        val player = players[name] ?: return
        runCatching {
            player.volume = volume
            player.currentTime = 0.0
            player.play()
        }
    }

    override fun poof() = play("poof", 0.45f)
    override fun pop() = play("pop")
    override fun success() = play("success", 0.65f)
    override fun tryAgain() = play("try-again", 0.5f)
    override fun sparkle() = play("sparkle", 0.65f)
    override fun stitchZip() = play("stitch-zip", 0.5f)

    override fun stop() {
        players.values.forEach { runCatching { it.stop() } }
        players.clear()
    }
}

@Composable
actual fun rememberFeltSounds(enabled: () -> Boolean): FeltSounds {
    val player = remember { IosFeltSounds(enabled) }
    DisposableEffect(player) { onDispose { player.stop() } }
    return player
}
