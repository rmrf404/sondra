package com.example.sondra.presentation.screens.recording

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.core.utils.DateUtils
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ActiveRed = Color(0xFFDC2626)

@Composable
fun RecordingScreen(
    onRecordingComplete: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RecordingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            uiState.currentRecordingId?.let { onRecordingComplete(it) }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startRecording()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "radial")

    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "phase"
    )
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(60000, easing = LinearEasing)),
        label = "ring_rotation"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Restart),
        label = "pulse1_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Restart),
        label = "pulse1_alpha"
    )
    val pulseScale2 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2000, delayMillis = 1000), RepeatMode.Restart),
        label = "pulse2_scale"
    )
    val pulseAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2000, delayMillis = 1000), RepeatMode.Restart),
        label = "pulse2_alpha"
    )

    val isActive = uiState.isRecording && !uiState.isPaused

    // Capture colors for drawBehind lambdas
    val bgColor = colorScheme.background
    val dotColor = colorScheme.onBackground.copy(alpha = 0.07f)
    val pulseRingColor = colorScheme.onBackground.copy(alpha = 0.4f)
    val activeTickColor = colorScheme.onBackground
    val activeControlColor = colorScheme.onBackground
    val timerDivColor = colorScheme.onBackground.copy(alpha = 0.12f)
    val statusTextColor = colorScheme.onBackground.copy(alpha = 0.75f)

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
                        drawCircle(dotColor, dotRadius, Offset(x, y))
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
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SONDRA",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    letterSpacing = 3.sp
                )
            }

            // Status dot row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                if (uiState.isRecording) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(ActiveRed, CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (uiState.isRecording) "LIVE SESSION" else "READY",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = if (uiState.isRecording) ActiveRed else MutedText,
                    letterSpacing = 2.sp
                )
            }

            uiState.error?.let { error ->
                Text(
                    text = error,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = Color(0xFFFF4444),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // Radial visualizer
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Pulse rings
                if (uiState.isRecording) {
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .scale(pulseScale)
                            .graphicsLayer { alpha = pulseAlpha }
                            .drawBehind {
                                drawCircle(
                                    color = pulseRingColor,
                                    radius = size.minDimension / 2,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                    )
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .scale(pulseScale2)
                            .graphicsLayer { alpha = pulseAlpha2 }
                            .drawBehind {
                                drawCircle(
                                    color = pulseRingColor,
                                    radius = size.minDimension / 2,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                    )
                }

                // Radial ticks canvas
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .drawBehind {
                            val centerX = size.width / 2
                            val centerY = size.height / 2
                            val baseRadius = size.minDimension / 2 * 0.62f
                            val tickCount = 120
                            val amplitudes = uiState.amplitudes
                            val tickColor = if (uiState.isRecording) activeTickColor else MutedText

                            for (i in 0 until tickCount) {
                                val angle = (i.toFloat() / tickCount) * 2 * PI.toFloat()
                                var amplitude = 0f
                                val tickLenPx: Float = if (isActive && amplitudes.isNotEmpty()) {
                                    val ampIdx = (i.toFloat() / tickCount * amplitudes.size).toInt()
                                        .coerceIn(0, amplitudes.size - 1)
                                    val rawAmp = amplitudes[ampIdx]
                                    amplitude = Math.pow(rawAmp.toDouble(), 1.0 / 3.0).toFloat()
                                    val spread = 0.7f + 0.3f * kotlin.math.abs(sin(i * 0.25f + animPhase))
                                    4.dp.toPx() + amplitude * 100.dp.toPx() * spread
                                } else {
                                    val idle = 4.dp.toPx() * kotlin.math.abs(sin(i * 0.1f + animPhase))
                                    4.dp.toPx() + idle
                                }

                                val startX = centerX + cos(angle) * baseRadius
                                val startY = centerY + sin(angle) * baseRadius
                                val endX = centerX + cos(angle) * (baseRadius + tickLenPx)
                                val endY = centerY + sin(angle) * (baseRadius + tickLenPx)

                                drawLine(
                                    color = tickColor,
                                    start = androidx.compose.ui.geometry.Offset(startX, startY),
                                    end = androidx.compose.ui.geometry.Offset(endX, endY),
                                    strokeWidth = (1.5.dp + 3.dp * amplitude).toPx()
                                )
                            }
                        }
                )

                // Dashed spinning ring
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .graphicsLayer {
                            rotationZ = if (isActive) rotation else rotationZ
                        }
                        .drawBehind {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                            drawCircle(
                                color = MutedText,
                                radius = size.minDimension / 2 - 1.dp.toPx(),
                                style = Stroke(width = 1.dp.toPx(), pathEffect = dash)
                            )
                        }
                )

                // Center pause/resume button
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .border(1.dp, MutedText, CircleShape)
                        .clickable(enabled = uiState.isRecording) {
                            if (uiState.isPaused) viewModel.resumeRecording()
                            else viewModel.pauseRecording()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isRecording) {
                        if (uiState.isPaused) {
                            Box(modifier = Modifier.size(8.dp).background(colorScheme.onBackground))
                        } else {
                            Box(modifier = Modifier.size(12.dp).background(Color(0xFFFF4444), RoundedCornerShape(2.dp)))
                        }
                    }
                }
            }

            // Status text
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "STATUS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isActive) "Capturing input stream..."
                    else if (uiState.isPaused) "Stream paused."
                    else "Awaiting input...",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = statusTextColor
                )
            }

            // Timer row
            val timeStr = DateUtils.formatDuration(uiState.elapsedMs)
            val parts = timeStr.split(":").let {
                when (it.size) {
                    3 -> it
                    2 -> listOf("00") + it
                    else -> listOf("00", "00", "00")
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${parts.getOrElse(0) { "00" }}:${parts.getOrElse(1) { "00" }}:${parts.getOrElse(2) { "00" }}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(timerDivColor)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "16 kHz",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = MutedText
                )
            }

            // Control row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // PAUSE / RESUME
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .drawBehind {
                                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                drawCircle(
                                    color = if (uiState.isRecording) activeControlColor else MutedText,
                                    radius = size.minDimension / 2 - 1.dp.toPx(),
                                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash)
                                )
                            }
                            .clickable(enabled = uiState.isRecording) {
                                if (uiState.isPaused) viewModel.resumeRecording()
                                else viewModel.pauseRecording()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isPaused) "▶" else "‖",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 16.sp,
                            color = if (uiState.isRecording) colorScheme.onBackground else MutedText
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (uiState.isPaused) "RESUME" else "PAUSE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = MutedText,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.width(32.dp))

                // STOP
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.TopStart) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .graphicsLayer { translationX = 4.dp.toPx(); translationY = 4.dp.toPx() }
                                .background(Color(0xFFCCCCCC))
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(if (uiState.isRecording) colorScheme.onBackground else Color(0xFFDDDDDD))
                                .clickable(enabled = uiState.isRecording) { viewModel.stopRecording() },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        if (uiState.isRecording) colorScheme.background else MutedText
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "STOP",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = MutedText,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.width(32.dp))

                // TAG
                val tagEnabled = uiState.isRecording && !uiState.isPaused
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .drawBehind {
                                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                drawCircle(
                                    color = if (tagEnabled) activeControlColor else MutedText,
                                    radius = size.minDimension / 2 - 1.dp.toPx(),
                                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash)
                                )
                            }
                            .clickable(enabled = tagEnabled) { viewModel.addMark() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "◆",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            color = if (tagEnabled) colorScheme.onBackground else MutedText
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "TAG",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = MutedText,
                        letterSpacing = 1.sp
                    )
                }
            }

            if (uiState.marks.isNotEmpty()) {
                Text(
                    text = "${uiState.marks.size} MARKS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedText,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }

    // Mark dialog
    uiState.pendingMarkTimestamp?.let { pendingTs ->
        var noteText by remember { mutableStateOf("") }
        LaunchedEffect(pendingTs) { noteText = "" }
        val dialogBg = colorScheme.background
        val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
        val dialogBorder = colorScheme.onBackground
        val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
        androidx.compose.ui.window.Dialog(onDismissRequest = { viewModel.skipMark() }) {
            Box(
                modifier = androidx.compose.ui.Modifier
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
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .drawBehind { drawLine(dialogBorder, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx()) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("// ADD NOTE — ${DateUtils.formatDuration(pendingTs)}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                        Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = androidx.compose.ui.Modifier.clickable { viewModel.skipMark() })
                    }
                    Column(modifier = androidx.compose.ui.Modifier.padding(14.dp)) {
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .fillMaxWidth()
                                .border(1.dp, colorScheme.onBackground)
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            if (noteText.isEmpty()) {
                                Text("optional note...", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground.copy(alpha = 0.3f))
                            }
                            BasicTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground),
                                cursorBrush = SolidColor(colorScheme.onBackground),
                                singleLine = true,
                                modifier = androidx.compose.ui.Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(androidx.compose.ui.Modifier.height(12.dp))
                    Row(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .drawBehind { drawLine(dialogDivider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                    ) {
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .border(1.dp, colorScheme.onBackground.copy(alpha = 0.3f))
                                .clickable { viewModel.skipMark() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("SKIP", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                        }
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .background(colorScheme.onBackground)
                                .clickable { viewModel.confirmMark(noteText) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("SAVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = colorScheme.background, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Rename dialog
    if (uiState.showRenameDialog) {
        var textValue by remember { mutableStateOf(uiState.currentTitle) }
        val dialogBg = colorScheme.background
        val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
        val dialogBorder = colorScheme.onBackground
        val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
        androidx.compose.ui.window.Dialog(onDismissRequest = { viewModel.skipRename() }) {
            Box(
                modifier = androidx.compose.ui.Modifier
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
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .drawBehind { drawLine(dialogBorder, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx()) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("// NAME RECORDING", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                        Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = androidx.compose.ui.Modifier.clickable { viewModel.skipRename() })
                    }
                    Column(modifier = androidx.compose.ui.Modifier.padding(14.dp)) {
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .fillMaxWidth()
                                .border(1.dp, colorScheme.onBackground)
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            BasicTextField(
                                value = textValue,
                                onValueChange = { textValue = it },
                                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground),
                                cursorBrush = SolidColor(colorScheme.onBackground),
                                singleLine = true,
                                modifier = androidx.compose.ui.Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Spacer(androidx.compose.ui.Modifier.height(12.dp))
                    Row(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .drawBehind { drawLine(dialogDivider, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                    ) {
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .border(1.dp, colorScheme.onBackground.copy(alpha = 0.3f))
                                .clickable { viewModel.skipRename() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("SKIP", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                        }
                        Box(
                            modifier = androidx.compose.ui.Modifier
                                .background(colorScheme.onBackground)
                                .clickable { viewModel.confirmRename(textValue) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("SAVE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = colorScheme.background, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
