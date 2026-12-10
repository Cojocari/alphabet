package com.cojocari.alphabet.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * [FeltSounds] on Android: the WAV files ship uncompressed in the APK under
 * assets/composeResources/<package>/files/sounds/ (see docs/felt-design.md),
 * so SoundPool can load them straight from assets. Effects are preloaded;
 * a tap in the first moments may be silent while loading finishes.
 */
class AndroidFeltSounds(private val context: Context, private val enabled: () -> Boolean) : FeltSounds {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val ids = HashMap<String, Int>()

    init {
        for (name in FeltSoundFiles) {
            runCatching {
                context.assets.openFd("composeResources/com.cojocari.alphabet.resources/files/sounds/$name.wav")
                    .use { ids[name] = pool.load(it, 1) }
            }
        }
    }

    private fun play(name: String, volume: Float = 0.55f) {
        if (!enabled()) return
        val id = ids[name] ?: return
        runCatching { pool.play(id, volume, volume, 1, 0, 1f) }
    }

    override fun poof() = play("poof", 0.45f)
    override fun pop() = play("pop")
    override fun success() = play("success", 0.65f)
    override fun tryAgain() = play("try-again", 0.5f)
    override fun sparkle() = play("sparkle", 0.65f)
    override fun stitchZip() = play("stitch-zip", 0.5f)

    private var musicPlayer: MediaPlayer? = null
    private var musicWanted = false

    override fun music(on: Boolean) {
        musicWanted = on && enabled()
        if (!musicWanted) {
            runCatching { if (musicPlayer?.isPlaying == true) musicPlayer?.pause() }
            return
        }
        runCatching {
            val player = musicPlayer ?: MediaPlayer().also { created ->
                context.assets.openFd(
                    "composeResources/com.cojocari.alphabet.resources/files/sounds/music-box-loop.wav"
                ).use { fd -> created.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length) }
                created.isLooping = true
                created.setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
                created.setOnPreparedListener { if (musicWanted) it.start() }
                created.prepareAsync()
                musicPlayer = created
            }
            if (!player.isPlaying) runCatching { player.start() }
        }
    }

    override fun stop() {
        musicWanted = false
        runCatching { musicPlayer?.release() }
        musicPlayer = null
        runCatching { pool.release() }
        ids.clear()
    }

    private companion object {
        const val MUSIC_VOLUME = 0.22f
    }
}

@Composable
actual fun rememberFeltSounds(enabled: () -> Boolean): FeltSounds {
    val context = LocalContext.current
    val player = remember { AndroidFeltSounds(context, enabled) }
    DisposableEffect(player) { onDispose { player.stop() } }
    return player
}
