package com.example.nameindexbar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nameindexbar.ui.theme.BubbleBottom
import com.example.nameindexbar.ui.theme.BubbleStroke
import com.example.nameindexbar.ui.theme.BubbleTop
import com.example.nameindexbar.ui.theme.IndexNavy
import com.example.nameindexbar.ui.theme.RailPressed

@Composable
fun IndexRail(
    letters: List<String>,
    activeLetter: String?,
    railDescription: String,
    onLetter: (String) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pressed = activeLetter != null
    val shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
    BoxWithConstraints(
        modifier = modifier
            .width(32.dp)
            .fillMaxHeight()
            .semantics { contentDescription = railDescription }
            .background(if (pressed) RailPressed else Color.Transparent, shape)
            .pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    selectLetter(down.position.y, size.height, letters, onLetter)
                    val pointerId = down.id
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: continue
                        if (!change.pressed) {
                            onRelease()
                            break
                        }
                        selectLetter(change.position.y, size.height, letters, onLetter)
                        change.consume()
                    }
                }
            },
    ) {
        val fontSize = if (letters.isEmpty()) {
            10.sp
        } else {
            with(LocalDensity.current) { (maxHeight / letters.size * 0.62f).toSp() }
        }
        Column(Modifier.fillMaxSize()) {
            letters.forEach { letter ->
                val selected = letter == activeLetter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letter,
                        color = if (selected) Color.White else IndexNavy,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = fontSize,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun LetterBubble(
    letter: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .size(80.dp)
            .semantics { contentDescription = description }
            .clip(shape)
            .background(Brush.verticalGradient(listOf(BubbleTop, BubbleBottom)))
            .border(width = 1.dp, color = BubbleStroke, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun selectLetter(
    y: Float,
    height: Int,
    letters: List<String>,
    onLetter: (String) -> Unit,
) {
    if (height <= 0 || letters.isEmpty()) return
    val index = ((y / height) * letters.size).toInt().coerceIn(letters.indices)
    onLetter(letters[index])
}
