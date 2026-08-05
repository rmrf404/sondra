package com.example.sondra.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sondra.core.utils.DateUtils
import com.example.sondra.domain.model.TranscriptSegment
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText

@Composable
fun TranscriptView(
    segments: List<TranscriptSegment>,
    activeSegmentId: String? = null,
    interimText: String? = null,
    interimSpeakerId: Int = 0,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    autoScrollToEnd: Boolean = true,
    onSegmentClick: ((Long) -> Unit)? = null
) {
    LaunchedEffect(segments.size) {
        if (autoScrollToEnd && segments.isNotEmpty()) {
            listState.animateScrollToItem(segments.size - 1)
        }
    }

    LaunchedEffect(activeSegmentId) {
        if (activeSegmentId != null) {
            val index = segments.indexOfFirst { it.id == activeSegmentId }
            if (index >= 0) listState.animateScrollToItem(index)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(segments, key = { it.id }) { segment ->
            val isActive = segment.id == activeSegmentId
            TranscriptSegmentRow(
                speakerId = segment.speakerId,
                text = segment.text,
                startMs = segment.startMs,
                isInterim = false,
                isActive = isActive,
                onClick = onSegmentClick?.let { { it(segment.startMs) } }
            )
        }

        if (!interimText.isNullOrBlank()) {
            item(key = "interim") {
                TranscriptSegmentRow(
                    speakerId = interimSpeakerId,
                    text = interimText,
                    startMs = 0L,
                    isInterim = true
                )
            }
        }
    }
}

@Composable
private fun TranscriptSegmentRow(
    speakerId: Int,
    text: String,
    startMs: Long,
    isInterim: Boolean = false,
    isActive: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val textAlpha = if (isInterim) 0.45f else if (isActive) 1f else 0.8f
    val bgColor = if (isActive) colorScheme.surface else Color.Transparent
    val activeLineColor = colorScheme.onBackground

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .background(bgColor)
            .then(
                if (isActive) Modifier.drawBehind {
                    drawLine(
                        color = activeLineColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 3.dp.toPx()
                    )
                } else Modifier
            )
            .padding(start = if (isActive) 8.dp else 4.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .background(if (isActive) colorScheme.onBackground else colorScheme.onBackground.copy(alpha = 0.08f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = "[SPK_${speakerId + 1}]",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 8.sp,
                color = if (isActive) colorScheme.background else MutedText,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            if (startMs > 0) {
                Text(
                    text = DateUtils.formatTimestamp(startMs),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.sp,
                    color = MutedText,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = text,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = colorScheme.onBackground.copy(alpha = textAlpha),
                lineHeight = 18.sp
            )
        }
    }
}
