package com.cojocari.alphabet.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Text that shrinks until it fits, instead of being cut off with "…"
 * (e.g. "Hupi's Adventure" on a narrow phone). Drawn only once the size fits, so it
 * never flickers. With [maxLines] above 1 it may first wrap at spaces ("Colors &" /
 * "Shapes" on a narrow world tile), and shrinks rather than break a word in two.
 */
@Composable
fun FitText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    style: TextStyle = LocalTextStyle.current,
    minSize: TextUnit = 12.sp,
    maxLines: Int = 1,
) {
    var size by remember(text, fontSize) { mutableStateOf(fontSize) }
    var ready by remember(text, fontSize) { mutableStateOf(false) }
    Text(
        text,
        modifier.drawWithContent { if (ready) drawContent() },
        color = color,
        fontSize = size,
        lineHeight = if (maxLines > 1) size * 1.1f else TextUnit.Unspecified,
        fontWeight = fontWeight,
        textAlign = if (maxLines > 1) TextAlign.Center else null,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        style = style,
        onTextLayout = { r ->
            val tooBig = r.didOverflowWidth || r.didOverflowHeight || brokeAWord(text, r)
            if (tooBig && size.value > minSize.value) size = (size.value * 0.92f).sp else ready = true
        },
    )
}

/** True if a line ends in the middle of a word (the text wrapped somewhere other than a space). */
private fun brokeAWord(text: String, r: TextLayoutResult): Boolean =
    (0 until r.lineCount - 1).any { i ->
        val end = r.getLineEnd(i)
        end in 1 until text.length && text[end - 1] != ' ' && text[end] != ' '
    }
