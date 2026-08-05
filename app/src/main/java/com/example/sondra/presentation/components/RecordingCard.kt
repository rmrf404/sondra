package com.example.sondra.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sondra.core.utils.DateUtils
import com.example.sondra.domain.model.Recording
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import com.example.sondra.presentation.theme.SpaceGroteskFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecordingCard(
    recording: Recording,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val logCode = "#${recording.id.takeLast(5).uppercase()}"
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSelectionMode) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(if (isSelected) colorScheme.onBackground else Color.Transparent)
                            .border(1.dp, colorScheme.onBackground)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = logCode,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 1.sp
                )
            }
            StatusBadge(status = recording.status)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.padding(end = 3.dp, bottom = 3.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .offset(2.dp, 2.dp)
                        .background(colorScheme.onBackground)
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(colorScheme.surface)
                        .border(1.dp, colorScheme.onBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "●",
                        fontSize = 12.sp,
                        color = colorScheme.onBackground
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recording.title.uppercase(),
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                val dateStr = DateUtils.formatFull(recording.createdAt)
                val durationStr = if (recording.durationMs > 0) DateUtils.formatDuration(recording.durationMs) else ""
                Text(
                    text = buildString {
                        append(dateStr)
                        if (durationStr.isNotEmpty()) append("  //  $durationStr")
                        if (recording.speakerCount > 0) append("  //  ${recording.speakerCount} SPK")
                    },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 0.3.sp
                )
            }
        }

        if (recording.categories.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recording.categories.take(3).forEach { tag ->
                    Text(
                        text = "#${tag.name.lowercase()}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MutedText.copy(alpha = 0.7f),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        } else {
            Spacer(Modifier.height(10.dp))
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
            thickness = 1.dp
        )
    }
}

@Composable
private fun StatusBadge(status: RecordingStatus) {
    val onBg = MaterialTheme.colorScheme.onBackground
    val (text, bg, fg) = when (status) {
        RecordingStatus.RECORDING -> Triple("● REC", Color(0xFFDC2626), Color.White)
        RecordingStatus.PROCESSING -> Triple("PROCESSING", onBg.copy(alpha = 0.08f), MutedText)
        RecordingStatus.DONE -> Triple("INDEXED", onBg.copy(alpha = 0.06f), MutedText)
        RecordingStatus.ERROR -> Triple("ERR", Color(0xFFDC2626).copy(alpha = 0.1f), Color(0xFFDC2626))
    }
    Box(
        modifier = Modifier
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.sp,
            color = fg,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
