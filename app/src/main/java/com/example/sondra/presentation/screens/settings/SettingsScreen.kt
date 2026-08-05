package com.example.sondra.presentation.screens.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.domain.model.SubscriptionTier
import com.example.sondra.domain.model.ThemeMode
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import androidx.compose.ui.window.Dialog

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onSignedOut: () -> Unit,
    onNavigateToPaywall: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(uiState.isSignedOut) {
        if (uiState.isSignedOut) onSignedOut()
    }

    val bgColor = colorScheme.background
    val dotColor = colorScheme.onBackground.copy(alpha = 0.07f)
    val headerLineColor = colorScheme.onBackground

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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(
                            color = headerLineColor,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                        text = "SONDRA / SETTINGS",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground,
                        letterSpacing = 2.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .background(colorScheme.onBackground)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "V2.0",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = colorScheme.background,
                        letterSpacing = 1.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Spacer(Modifier.height(20.dp))

                SectionHeader("PROFILE")
                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colorScheme.onBackground.copy(alpha = 0.15f))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "EMAIL",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 8.sp,
                            color = MutedText,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (uiState.userEmail.isNotBlank()) uiState.userEmail else "—",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = colorScheme.onBackground,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Subscription section
                SectionHeader("SUBSCRIPTION")
                Spacer(Modifier.height(8.dp))
                uiState.subscriptionStatus?.let { status ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, colorScheme.onBackground.copy(alpha = 0.15f))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "PLAN",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.sp,
                                        color = MutedText,
                                        letterSpacing = 1.5.sp
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (status.tier == SubscriptionTier.PRO) "PRO" else "FREE",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        color = colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                                if (status.tier == SubscriptionTier.FREE) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "AI ANALYSES",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 8.sp,
                                            color = MutedText,
                                            letterSpacing = 1.5.sp
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${status.aiUsageCount} / ${status.aiUsageLimit}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 13.sp,
                                            color = if (status.remainingUses == 0) Color(0xFFDC2626) else colorScheme.onBackground,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            if (status.tier == SubscriptionTier.FREE) {
                                Spacer(Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, colorScheme.onBackground)
                                        .clickable { onNavigateToPaywall() }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "UPGRADE TO PRO",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onBackground,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                SectionHeader("APPEARANCE")
                Spacer(Modifier.height(8.dp))
                ThemeSelector(current = uiState.themeMode, onSelect = viewModel::setThemeMode)
                Spacer(Modifier.height(20.dp))

                HorizontalDivider(
                    color = colorScheme.onBackground.copy(alpha = 0.1f),
                    thickness = 1.dp
                )
                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFDC2626))
                        .clickable { viewModel.signOut() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SIGN OUT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        letterSpacing = 2.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFDC2626))
                        .clickable { viewModel.showDeleteAccountDialog() }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "DELETE ACCOUNT",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        letterSpacing = 2.sp
                    )
                }

                Spacer(Modifier.height(40.dp))
            }
        }

        if (uiState.showDeleteAccountDialog) {
            val dialogBg = colorScheme.background
            val dialogDot = colorScheme.onBackground.copy(alpha = 0.07f)
            val dialogBorder = colorScheme.onBackground
            val dialogDivider = colorScheme.onBackground.copy(alpha = 0.15f)
            Dialog(onDismissRequest = { viewModel.dismissDeleteAccountDialog() }) {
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
                            Text("// DELETE ACCOUNT", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                            Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { viewModel.dismissDeleteAccountDialog() })
                        }
                        Text(
                            text = "This will permanently delete your account and all recordings, transcripts, and data. This cannot be undone.",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = MutedText,
                            modifier = Modifier.padding(14.dp)
                        )
                        uiState.deleteAccountError?.let { deleteError ->
                            Text(
                                text = deleteError,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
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
                                    .clickable(enabled = !uiState.isDeletingAccount) { viewModel.dismissDeleteAccountDialog() }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFDC2626))
                                    .clickable(enabled = !uiState.isDeletingAccount) { viewModel.deleteAccount() }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (uiState.isDeletingAccount) "DELETING..." else "DELETE",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = Color.White,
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
}

@Composable
private fun ThemeSelector(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colorScheme.onBackground.copy(alpha = 0.25f))
    ) {
        ThemeMode.entries.forEachIndexed { i, mode ->
            val isSelected = mode == current
            if (i > 0) {
                Box(
                    modifier = Modifier
                        .background(colorScheme.onBackground.copy(alpha = 0.25f))
                        .width(1.dp)
                        .height(36.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (isSelected) colorScheme.onBackground else Color.Transparent)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.name,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp,
                    color = if (isSelected) colorScheme.background else colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        color = MutedText,
        letterSpacing = 2.sp
    )
}
