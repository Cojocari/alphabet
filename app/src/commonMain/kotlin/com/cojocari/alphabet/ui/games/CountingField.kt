package com.cojocari.alphabet.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.foundation.layout.fillMaxSize
import com.cojocari.alphabet.ui.components.FeltColors
import com.cojocari.alphabet.ui.components.FeltPicture
import com.cojocari.alphabet.ui.components.stitchedBorder
import androidx.compose.ui.unit.sp
import com.cojocari.alphabet.audio.LocalSfx
import com.cojocari.alphabet.audio.LocalSpeaker
import com.cojocari.alphabet.i18n.LocalLanguage
import com.cojocari.alphabet.ui.components.bouncyClick

/**
 * [n] things to count, five per row. Tapping one gives it the next number and says it
 * out loud ("one", "two"…), which is how children learn to count objects one by one.
 */
@Composable
fun CountingField(thing: String, n: Int) {
    val speaker = LocalSpeaker.current
    val sfx = LocalSfx.current
    val t = LocalLanguage.current.strings
    val counted = remember { mutableStateMapOf<Int, Int>() } // index -> its count number

    // The things fill the middle of the card: the fewer there are, the bigger they get (up to
    // 200 dp), in rows that fit both the width and the height (a phone is 402 dp wide).
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val gap = min(14.dp, maxWidth / 30)
        fun cellFor(c: Int): Dp {
            val r = (n + c - 1) / c
            val byWidth = (maxWidth - gap * (c - 1)) / c
            val byHeight = if (maxHeight == Dp.Infinity) byWidth else (maxHeight - gap * (r - 1)) / r
            return min(200.dp, min(byWidth, byHeight))
        }
        // The number per row that gives the biggest things for this card's shape (at most 5,
        // so the rows stay easy to count); on a tie, the wider row.
        val cols = (minOf(n, 5).coerceAtLeast(1) downTo 1).maxBy { cellFor(it) }
        val cell = cellFor(cols)
        Column(verticalArrangement = Arrangement.spacedBy(gap), horizontalAlignment = Alignment.CenterHorizontally) {
            (0 until n).chunked(cols).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    row.forEach { i ->
                        val number = counted[i]
                        Box(
                            modifier = Modifier
                                .size(cell)
                                .clip(CircleShape)
                                // Cream felt, warm yellow once counted, with a stitched edge.
                                .background(if (number != null) Color(0xFFFFF1C1) else FeltColors.Cream)
                                .stitchedBorder(FeltColors.Ink.copy(alpha = 0.3f), corner = cell / 2, inset = 5.dp)
                                .bouncyClick {
                                    if (number == null) {
                                        val next = counted.size + 1
                                        counted[i] = next
                                        sfx.tap()
                                        speaker.say(t.num(next))
                                    } else {
                                        speaker.say(t.num(number))
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            FeltPicture(thing, cell * 0.7f, fallbackSize = (cell.value * 0.6f).sp)
                            if (number != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-4).dp)
                                        .size(max(32.dp, cell * 0.28f))
                                        .clip(CircleShape)
                                        .background(Color(0xFFF77F00)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$number", fontSize = (max(32.dp, cell * 0.28f).value * 0.56f).sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.padding(0.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
