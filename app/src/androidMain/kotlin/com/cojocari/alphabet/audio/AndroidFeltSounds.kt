package com.cojocari.alphabet.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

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

    override fun poof() = play("poof", 0.3f)
    override fun pop() = play("pop", 0.4f)
    override fun success() = play("success", 0.45f)
    override fun tryAgain() = play("try-again", 0.35f)
    override fun sparkle() = play("sparkle", 0.45f)
    override fun stitchZip() = play("stitch-zip", 0.35f)

    private var musicPlayer: MediaPlayer? = null
    private var musicPrepared = false
    private var musicWanted = false
    private var inForeground = true

    override fun music(on: Boolean) {
        musicWanted = on
        applyMusic()
    }

    /** The app went to the background (Home button, screen off) or came back: the music box follows. */
    fun setForeground(foreground: Boolean) {
        inForeground = foreground
        applyMusic()
    }

    // start() and pause() are only legal once the player is prepared: start() while it is still
    // preparing puts a MediaPlayer into its error state and the loop never plays.
    private fun applyMusic() {
        val play = musicWanted && inForeground && enabled()
        val player = musicPlayer
        if (!play) {
            if (musicPrepared) runCatching { if (player?.isPlaying == true) player.pause() }
            return
        }
        if (player == null) {
            val created = MediaPlayer()
            musicPlayer = created
            runCatching {
                context.assets.openFd(
                    "composeResources/com.cojocari.alphabet.resources/files/sounds/music-box-loop.wav"
                ).use { fd -> created.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length) }
                created.isLooping = true
                created.setVolume(MUSIC_VOLUME, MUSIC_VOLUME)
                created.setOnPreparedListener { musicPrepared = true; applyMusic() }
                created.setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (musicPlayer === mp) { musicPlayer = null; musicPrepared = false }
                    true
                }
                created.prepareAsync()
            }.onFailure {
                runCatching { created.release() }
                musicPlayer = null
            }
            return
        }
        if (musicPrepared && !player.isPlaying) runCatching { player.start() }
    }

    override fun stop() {
        musicWanted = false
        musicPrepared = false
        runCatching { musicPlayer?.release() }
        musicPlayer = null
        runCatching { pool.release() }
        ids.clear()
    }

    private companion object {
        const val MUSIC_VOLUME = 0.15f
    }
}

@Composable
actual fun rememberFeltSounds(enabled: () -> Boolean): FeltSounds {
    val context = LocalContext.current
    val player = remember { AndroidFeltSounds(context, enabled) }
    DisposableEffect(player) { onDispose { player.stop() } }
    // Pause the music box while the app is in the background, resume it when the app comes back.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(player, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> player.setForeground(true)
                Lifecycle.Event.ON_STOP -> player.setForeground(false)
                else -> {}
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return player
}
