package com.example.sondra.presentation.screens.detail

import android.app.Activity
import android.content.Intent
import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.core.utils.DateUtils
import com.example.sondra.domain.model.RecordingStatus
import com.example.sondra.presentation.components.ActionItemRow
import com.example.sondra.presentation.components.PlaybackBar
import com.example.sondra.presentation.components.TranscriptView
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import com.example.sondra.presentation.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
fun RecordingDetailScreen(
    recordingId: String,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: RecordingDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val transcriptSegments = uiState.transcriptSegments
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(recordingId) {
        viewModel.load(recordingId)
    }

    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.volumeControlStream = AudioManager.STREAM_MUSIC
        onDispose {
            activity?.volumeControlStream = AudioManager.USE_DEFAULT_STREAM_TYPE
        }
    }

    LaunchedEffect(uiState.audioShareUri) {
        uiState.audioShareUri?.let { uri ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/wav"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share audio"))
            viewModel.clearAudioUri()
        }
    }

    LaunchedEffect(uiState.pdfShareUri) {
        uiState.pdfShareUri?.let { uri ->
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share recording"))
            viewModel.clearPdfUri()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }

    var processingDots by remember { mutableStateOf("") }
    LaunchedEffect(uiState.recording?.status) {
        if (uiState.recording?.status == RecordingStatus.PROCESSING) {
            while (true) {
                processingDots = ""
                delay(400)
                processingDots = "."
                delay(400)
                processingDots = ".."
                delay(400)
                processingDots = "..."
                delay(400)
            }
        }
    }

    // Capture colors for drawBehind lambdas
    val bgColor = colorScheme.background
    val dotColor = colorScheme.onBackground.copy(alpha = 0.07f)
    val toolbarTopLine = colorScheme.onBackground.copy(alpha = 0.1f)
    val toolbarBottomLine = colorScheme.onBackground
    val footerDotColor = colorScheme.onBackground.copy(alpha = 0.15f)
    val tabUnderlineColor = colorScheme.onBackground

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = bgColor)
                val dotSpacing = 20.dp.toPx()
                val dotRadius = 1.dp.toPx()
                var x = dotSpacing
                while (x < size.width) {
                    var y = dotSpacing
                    while (y < size.height) {
                        drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                        y += dotSpacing
                    }
                    x += dotSpacing
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Nav row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "←",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 18.sp,
                    color = colorScheme.onBackground,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clickable { onNavigateBack() }
                )
                Text(
                    text = "SONDRA / DETAIL",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    letterSpacing = 2.sp
                )
            }

            // Action toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(toolbarTopLine, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                        drawLine(toolbarBottomLine, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx())
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { renameText = uiState.recording?.title ?: ""; showRenameDialog = true }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("RENAME", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = colorScheme.onBackground, letterSpacing = 1.5.sp)
                }
                Box(Modifier.width(1.dp).height(24.dp).background(colorScheme.onBackground.copy(alpha = 0.12f)))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.exportToPdf() }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("EXPORT", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = colorScheme.onBackground, letterSpacing = 1.5.sp)
                }
                Box(Modifier.width(1.dp).height(24.dp).background(colorScheme.onBackground.copy(alpha = 0.12f)))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.shareAudio() }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("SHARE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = colorScheme.onBackground, letterSpacing = 1.5.sp)
                }
                Box(Modifier.width(1.dp).height(24.dp).background(colorScheme.onBackground.copy(alpha = 0.12f)))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDeleteDialog = true }
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("DELETE", fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp, color = Color(0xFFDC2626), letterSpacing = 1.5.sp)
                }
            }

            // Subheader
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = (uiState.recording?.title ?: "Recording").let {
                        if (it.length > 24) it.take(24) + "…" else it
                    },
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onBackground
                )
                uiState.recording?.let { rec ->
                    Text(
                        text = when (rec.status) {
                            RecordingStatus.DONE -> "Status: Indexed"
                            RecordingStatus.PROCESSING -> "Status: Processing"
                            RecordingStatus.RECORDING -> "Status: Recording"
                            RecordingStatus.ERROR -> "Status: Error"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = MutedText,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Metadata row
            uiState.recording?.let { rec ->
                val metaParts = buildList {
                    add(DateUtils.formatFull(rec.createdAt))
                    if (rec.durationMs > 0) add(DateUtils.formatDuration(rec.durationMs))
                    if (rec.speakerCount > 0) add("${rec.speakerCount} SPK")
                }
                Text(
                    text = metaParts.joinToString("  //  "),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 0.3.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            // Categories row
            val recordingCategories = uiState.recording?.categories ?: emptyList()
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(recordingCategories) { category ->
                    Box(
                        modifier = Modifier
                            .background(colorScheme.onBackground)
                            .clickable { viewModel.removeCategoryFromRecording(category.id) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#${category.name}  ×",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = colorScheme.background,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
                item {
                    Box(
                        modifier = Modifier
                            .border(1.dp, colorScheme.onBackground.copy(alpha = 0.25f))
                            .clickable { showCategoryDialog = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+ ADD CATEGORY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = MutedText,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = colorScheme.onBackground.copy(alpha = 0.1f), thickness = 1.dp)

            // Playback bar or processing state
            if (uiState.recording?.status == RecordingStatus.DONE) {
                PlaybackBar(
                    isPlaying = uiState.isPlaying,
                    currentPositionMs = uiState.currentPositionMs,
                    durationMs = uiState.recording?.durationMs ?: 0L,
                    speed = uiState.playbackSpeed,
                    onPlayPause = { viewModel.togglePlayback() },
                    onSeek = { viewModel.seekTo(it) },
                    onSpeedChange = { viewModel.cycleSpeed() },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HorizontalDivider(color = colorScheme.onBackground.copy(alpha = 0.1f), thickness = 1.dp)
            } else if (uiState.recording?.status == RecordingStatus.PROCESSING) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "PROCESSING$processingDots",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = MutedText,
                        letterSpacing = 1.sp
                    )
                }
                HorizontalDivider(color = colorScheme.onBackground.copy(alpha = 0.1f), thickness = 1.dp)
            }

            // Tab bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    listOf("TRANSCRIPT", "SUMMARY", "TASKS", "MARKS").forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Text(
                            text = title,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) colorScheme.onBackground else MutedText,
                            letterSpacing = 1.sp,
                            modifier = Modifier
                                .clickable { selectedTab = index }
                                .drawBehind {
                                    if (isSelected) {
                                        val dotStep = 4.dp.toPx()
                                        val y = size.height - 1.dp.toPx()
                                        var x = 0f
                                        while (x < size.width) {
                                            drawCircle(
                                                color = tabUnderlineColor,
                                                radius = 1.dp.toPx(),
                                                center = Offset(x, y)
                                            )
                                            x += dotStep
                                        }
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }
                }
                Text(
                    text = "REPORT",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.sp,
                    color = colorScheme.onBackground.copy(alpha = 0.35f),
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clickable { viewModel.showReportDialog() }
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                )
            }

            HorizontalDivider(color = colorScheme.onBackground.copy(alpha = 0.1f), thickness = 1.dp)

            when (selectedTab) {
                0 -> when {
                    uiState.transcriptError -> Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "TRANSCRIPTION FAILED",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = Color(0xFFFF4444),
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .border(1.dp, colorScheme.onBackground)
                                    .clickable { viewModel.retryProcessing() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "RETRY",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = colorScheme.onBackground,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                    uiState.recording?.status == RecordingStatus.PROCESSING && transcriptSegments.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = "TRANSCRIBING$processingDots",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MutedText,
                            letterSpacing = 1.sp
                        )
                    }
                    transcriptSegments.isEmpty() && uiState.recording?.status == RecordingStatus.DONE
                        && uiState.subscriptionStatus?.canUseAi == false -> Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        QuotaExceededMessage(colorScheme, onUpgrade = onNavigateToPaywall)
                    }
                    else -> TranscriptView(
                        segments = transcriptSegments,
                        activeSegmentId = transcriptSegments
                            .filter { it.startMs <= uiState.currentPositionMs }
                            .maxByOrNull { it.startMs }?.id,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        autoScrollToEnd = false,
                        onSegmentClick = { viewModel.seekTo(it) }
                    )
                }

                1 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when {
                    uiState.summaryError -> item {
                        val quotaExceeded = uiState.subscriptionStatus?.canUseAi == false
                        if (quotaExceeded) {
                            QuotaExceededMessage(colorScheme, onUpgrade = onNavigateToPaywall)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "SUMMARY FAILED",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = Color(0xFFFF4444),
                                    letterSpacing = 1.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colorScheme.onBackground)
                                        .clickable { viewModel.retryProcessing() }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "RETRY",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = colorScheme.onBackground,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    }
                    uiState.summary == null -> item {
                        val quotaExceeded = uiState.subscriptionStatus?.canUseAi == false
                        if (quotaExceeded) {
                            QuotaExceededMessage(colorScheme, onUpgrade = onNavigateToPaywall)
                        } else {
                            Text(
                                text = "NO SUMMARY YET",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedText,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    else -> {
                        item {
                            SectionLabel("SUMMARY")
                            Spacer(Modifier.height(8.dp))
                            Text(
                                uiState.summary!!.fullSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onBackground
                            )
                        }
                        if (uiState.summary!!.keyPoints.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(12.dp))
                                SectionLabel("KEY POINTS")
                                Spacer(Modifier.height(8.dp))
                            }
                            items(uiState.summary!!.keyPoints) { point ->
                                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                    Text(
                                        text = "→ ",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = colorScheme.onBackground
                                    )
                                    Text(
                                        text = point,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        color = colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                2 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.actionItems.isEmpty()) {
                        item {
                            val quotaExceeded = uiState.subscriptionStatus?.canUseAi == false
                            if (quotaExceeded) {
                                QuotaExceededMessage(colorScheme, onUpgrade = onNavigateToPaywall)
                            } else {
                                Text(
                                    text = "NO TASKS YET",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = MutedText,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    } else {
                        items(uiState.actionItems, key = { it.id }) { item ->
                            ActionItemRow(
                                item = item,
                                onToggle = { viewModel.toggleActionItem(it) }
                            )
                        }
                    }
                }

                3 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (uiState.marks.isEmpty()) {
                        item {
                            Text(
                                text = "NO MARKS YET",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedText,
                                letterSpacing = 1.sp
                            )
                        }
                    } else {
                        items(uiState.marks, key = { it.id }) { mark ->
                            val contextSegment = uiState.transcriptSegments
                                .filter { it.startMs <= mark.timestampMs }
                                .maxByOrNull { it.startMs }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "[${DateUtils.formatDuration(mark.timestampMs)}]${if (mark.note.isNotEmpty()) "  ${mark.note}" else ""}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = colorScheme.onBackground,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                viewModel.seekTo(mark.timestampMs)
                                                selectedTab = 0
                                            }
                                            .padding(vertical = 4.dp)
                                    )
                                    Text(
                                        text = "×",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 14.sp,
                                        color = MutedText,
                                        modifier = Modifier
                                            .clickable { viewModel.deleteMark(mark.id) }
                                            .padding(4.dp)
                                    )
                                }
                                if (contextSegment != null) {
                                    val snippet = contextSegment.text.let {
                                        if (it.length > 80) it.take(80) + "…" else it
                                    }
                                    Text(
                                        text = snippet,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = MutedText,
                                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Delete confirm dialog
            if (showDeleteDialog) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { showDeleteDialog = false }) {
                    val dialogBg = colorScheme.background
                    val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
                    val dialogBorder = colorScheme.onBackground
                    val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, dialogBorder)
                            .drawBehind {
                                drawRect(color = dialogBg)
                                val dotSpacing = 20.dp.toPx()
                                val dotRadius = 1.dp.toPx()
                                var x = dotSpacing
                                while (x < size.width) {
                                    var y = dotSpacing
                                    while (y < size.height) {
                                        drawCircle(color = dialogDot, radius = dotRadius, center = Offset(x, y))
                                        y += dotSpacing
                                    }
                                    x += dotSpacing
                                }
                            }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind { drawLine(dialogBorder, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx()) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("// DELETE RECORDING", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { showDeleteDialog = false })
                            }
                            Text(
                                text = "This will permanently remove the recording and all associated data.",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MutedText,
                                modifier = Modifier.padding(14.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind { drawLine(dialogDivider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colorScheme.onBackground.copy(alpha = 0.3f))
                                        .clickable { showDeleteDialog = false }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDC2626))
                                        .clickable { showDeleteDialog = false; viewModel.deleteRecording { onNavigateBack() } }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("DELETE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = Color.White, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Rename dialog
            if (showRenameDialog) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { showRenameDialog = false }) {
                    val dialogBg = colorScheme.background
                    val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
                    val dialogBorder = colorScheme.onBackground
                    val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, dialogBorder)
                            .drawBehind {
                                drawRect(color = dialogBg)
                                val dotSpacing = 20.dp.toPx()
                                val dotRadius = 1.dp.toPx()
                                var x = dotSpacing
                                while (x < size.width) {
                                    var y = dotSpacing
                                    while (y < size.height) {
                                        drawCircle(color = dialogDot, radius = dotRadius, center = Offset(x, y))
                                        y += dotSpacing
                                    }
                                    x += dotSpacing
                                }
                            }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind { drawLine(dialogBorder, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx()) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("// RENAME", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { showRenameDialog = false })
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, colorScheme.onBackground)
                                        .padding(horizontal = 10.dp, vertical = 9.dp)
                                ) {
                                    BasicTextField(
                                        value = renameText,
                                        onValueChange = { renameText = it },
                                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground),
                                        cursorBrush = SolidColor(colorScheme.onBackground),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind { drawLine(dialogDivider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colorScheme.onBackground.copy(alpha = 0.3f))
                                        .clickable { showRenameDialog = false }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(colorScheme.onBackground)
                                        .clickable { viewModel.renameRecording(renameText); showRenameDialog = false }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CONFIRM", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = colorScheme.background, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Category assignment dialog
            if (showCategoryDialog) {
                val assignedCategoryIds = (uiState.recording?.categories ?: emptyList()).map { it.id }.toSet()
                var newCategoryName by remember { mutableStateOf("") }
                androidx.compose.ui.window.Dialog(onDismissRequest = { showCategoryDialog = false }) {
                    val dialogBg = colorScheme.background
                    val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
                    val dialogBorder = colorScheme.onBackground
                    val dialogFooterLine = colorScheme.onBackground
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, dialogBorder)
                            .drawBehind {
                                drawRect(color = dialogBg)
                                val dotSpacing = 20.dp.toPx()
                                val dotRadius = 1.dp.toPx()
                                var x = dotSpacing
                                while (x < size.width) {
                                    var y = dotSpacing
                                    while (y < size.height) {
                                        drawCircle(color = dialogDot, radius = dotRadius, center = Offset(x, y))
                                        y += dotSpacing
                                    }
                                    x += dotSpacing
                                }
                            }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        drawLine(
                                            color = dialogBorder,
                                            start = Offset(0f, size.height),
                                            end = Offset(size.width, size.height),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "// CATEGORIES",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onBackground,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = "×",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 18.sp,
                                    color = MutedText,
                                    modifier = Modifier.clickable { showCategoryDialog = false }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, colorScheme.onBackground)
                                        .padding(horizontal = 10.dp, vertical = 9.dp)
                                ) {
                                    if (newCategoryName.isEmpty()) {
                                        Text(
                                            text = "new category...",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = colorScheme.onBackground.copy(alpha = 0.3f)
                                        )
                                    }
                                    BasicTextField(
                                        value = newCategoryName,
                                        onValueChange = { newCategoryName = it },
                                        textStyle = androidx.compose.ui.text.TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = colorScheme.onBackground
                                        ),
                                        cursorBrush = SolidColor(colorScheme.onBackground),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .border(1.dp, colorScheme.onBackground)
                                        .clickable {
                                            if (newCategoryName.isNotBlank()) {
                                                viewModel.createCategory(newCategoryName.trim())
                                                newCategoryName = ""
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = "CREATE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        color = colorScheme.onBackground,
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            if (uiState.allCategories.isNotEmpty()) {
                                androidx.compose.foundation.layout.FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    uiState.allCategories.forEach { category ->
                                        val isAssigned = category.id in assignedCategoryIds
                                        Box(
                                            modifier = Modifier
                                                .background(if (isAssigned) colorScheme.onBackground else Color.Transparent)
                                                .border(1.dp, if (isAssigned) colorScheme.onBackground else colorScheme.onBackground.copy(alpha = 0.3f))
                                                .clickable {
                                                    if (isAssigned) viewModel.removeCategoryFromRecording(category.id)
                                                    else viewModel.addCategoryToRecording(category.id)
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "#${category.name}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                color = if (isAssigned) colorScheme.background else MutedText,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind {
                                        drawLine(
                                            color = dialogFooterLine,
                                            start = Offset(0f, 0f),
                                            end = Offset(size.width, 0f),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(colorScheme.onBackground)
                                        .clickable { showCategoryDialog = false }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "DONE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = colorScheme.background,
                                        letterSpacing = 1.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Report issue dialog
            if (uiState.showReportDialog) {
                val dialogBg = colorScheme.background
                val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
                val dialogBorder = colorScheme.onBackground
                val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
                androidx.compose.ui.window.Dialog(onDismissRequest = { viewModel.dismissReportDialog() }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, dialogBorder)
                            .drawBehind {
                                drawRect(color = dialogBg)
                                val dotSpacing = 20.dp.toPx()
                                val dotRadius = 1.dp.toPx()
                                var x = dotSpacing
                                while (x < size.width) {
                                    var y = dotSpacing
                                    while (y < size.height) {
                                        drawCircle(color = dialogDot, radius = dotRadius, center = Offset(x, y))
                                        y += dotSpacing
                                    }
                                    x += dotSpacing
                                }
                            }
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .drawBehind { drawLine(dialogBorder, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx()) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("// REPORT ISSUE", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { viewModel.dismissReportDialog() })
                            }

                            if (uiState.reportSuccess) {
                                LaunchedEffect(uiState.reportSuccess) {
                                    delay(1500)
                                    viewModel.dismissReportDialog()
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "REPORT SUBMITTED",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onBackground,
                                        letterSpacing = 1.5.sp
                                    )
                                }
                            } else {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    // Report type selector
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, colorScheme.onBackground.copy(alpha = 0.25f))
                                    ) {
                                        listOf("TRANSCRIPT", "SUMMARY", "OTHER").forEachIndexed { i, type ->
                                            val isSelected = uiState.reportType == type
                                            if (i > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(colorScheme.onBackground.copy(alpha = 0.25f))
                                                        .width(1.dp)
                                                        .height(32.dp)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(if (isSelected) colorScheme.onBackground else Color.Transparent)
                                                    .clickable { viewModel.setReportType(type) }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = type,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 8.sp,
                                                    letterSpacing = 1.sp,
                                                    color = if (isSelected) colorScheme.background else colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    // Notes field
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, colorScheme.onBackground)
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        if (uiState.reportNotes.isEmpty()) {
                                            Text(
                                                text = "Add details (optional)",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                color = colorScheme.onBackground.copy(alpha = 0.3f)
                                            )
                                        }
                                        BasicTextField(
                                            value = uiState.reportNotes,
                                            onValueChange = { viewModel.setReportNotes(it) },
                                            textStyle = androidx.compose.ui.text.TextStyle(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 11.sp,
                                                color = colorScheme.onBackground
                                            ),
                                            cursorBrush = SolidColor(colorScheme.onBackground),
                                            maxLines = 4,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                uiState.reportError?.let { reportErr ->
                                    Text(
                                        text = reportErr,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = Color(0xFFDC2626),
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .drawBehind { drawLine(dialogDivider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, colorScheme.onBackground.copy(alpha = 0.3f))
                                            .clickable(enabled = !uiState.reportSubmitting) { viewModel.dismissReportDialog() }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(colorScheme.onBackground)
                                            .clickable(enabled = !uiState.reportSubmitting) { viewModel.submitReport() }
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = if (uiState.reportSubmitting) "SUBMITTING..." else "SUBMIT",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = colorScheme.background,
                                            letterSpacing = 1.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dot-matrix footer accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .drawBehind {
                        val dotStep = 6.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawCircle(
                                color = footerDotColor,
                                radius = 1.5.dp.toPx(),
                                center = Offset(x, size.height / 2)
                            )
                            x += dotStep
                        }
                    }
            )
        }
    }
}

@Composable
private fun QuotaExceededMessage(colorScheme: ColorScheme, onUpgrade: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "AI QUOTA REACHED",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground,
            letterSpacing = 1.sp
        )
        Text(
            text = "You've used all 5 free AI analyses this month.",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MutedText,
            letterSpacing = 0.3.sp
        )
        Text(
            text = "Resets on the 1st of next month, or upgrade to Pro for unlimited access.",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = MutedText,
            letterSpacing = 0.3.sp
        )
        Box(
            modifier = Modifier
                .border(1.dp, colorScheme.onBackground)
                .clickable { onUpgrade() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "UPGRADE",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = colorScheme.onBackground,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 9.sp,
        color = MutedText,
        letterSpacing = 2.sp,
        fontWeight = FontWeight.Bold
    )
}
