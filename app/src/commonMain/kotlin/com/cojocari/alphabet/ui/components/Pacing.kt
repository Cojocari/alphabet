package com.cojocari.alphabet.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.cojocari.alphabet.audio.Speaker
import com.cojocari.alphabet.data.Progress
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The skip button's state: while a game is done and only waiting for the voice
 * (see [waitUntilSaid]), [waiting] is true and the app shows a big ➡️ button.
 * Tapping it bumps [skipCount], which cuts the wait (and the voice) short.
 */
object PacingGate {
    var waiting by mutableStateOf(false)
        private set
    var skipCount by mutableIntStateOf(0)
        private set

    internal fun begin() {
        waiting = true
    }

    internal fun end() {
        waiting = false
    }

    fun requestSkip() {
        if (waiting) skipCount++
    }
}

/**
 * The big ➡️ button shown while a game is waiting for the voice to finish.
 * Placed once, over every screen, in the app root.
 */
@Composable
fun SkipButtonOverlay() {
    AnimatedVisibility(
        visible = PacingGate.waiting,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(Modifier.fillMaxSize()) {
            RoundButton(
                emoji = "➡️",
                color = Color(0xFF43AA8B),
                onClick = { PacingGate.requestSkip() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .semantics { contentDescription = "Skip" },
                size = 84.dp,
            )
        }
    }
}

/**
 * Before a game moves on (next round, end of a demo): waits at least [minMs] so the celebration
 * can be seen, then until the voice has finished (praise, or counting "one, two, … ten!"), then
 * until a new sticker's reward is over, then [pauseMs] more. A fixed delay cut long sentences off.
 *
 * The child (or parent) can tap the ➡️ skip button at any point during the wait: the voice
 * stops and the game moves on at once.
 */
suspend fun Speaker.waitUntilSaid(progress: Progress, minMs: Long = 2000, pauseMs: Long = 500) {
    val start = PacingGate.skipCount
    PacingGate.begin()
    try {
        coroutineScope {
            val wait = async {
                delay(minMs)
                awaitQuiet(15_000)
                awaitSticker(progress)
                delay(pauseMs)
            }
            val skip = async {
                snapshotFlow { PacingGate.skipCount }.first { it > start }
            }
            val skipped = select {
                wait.onAwait { false }
                skip.onAwait { true }
            }
            wait.cancel()
            skip.cancel()
            if (skipped) {
                stop()
                // Moving on also dismisses a sticker reward that is still showing.
                progress.newSticker = null
            }
        }
    } finally {
        PacingGate.end()
    }
}

/** Waits while a new sticker is being shown (and said), so nothing talks over it. */
suspend fun Speaker.awaitSticker(progress: Progress) {
    if (progress.newSticker == null) return
    withTimeoutOrNull(20_000) { snapshotFlow { progress.newSticker }.first { it == null } }
    awaitQuiet(8_000)
}
