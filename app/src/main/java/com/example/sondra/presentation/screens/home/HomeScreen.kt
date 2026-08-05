package com.example.sondra.presentation.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.sondra.domain.model.Category
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.sondra.presentation.components.RecordingCard
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText
import com.example.sondra.presentation.theme.SpaceGroteskFamily

@Composable
fun HomeScreen(
    onNavigateToRecording: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val recordings by viewModel.recordings.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val isSelectionMode by viewModel.isSelectionMode.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val colorScheme = MaterialTheme.colorScheme

    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var filtersExpanded by remember { mutableStateOf(false) }

    if (isSelectionMode) {
        BackHandler { viewModel.clearSelection() }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "fab")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "rotation"
    )

    val bgColor = colorScheme.background
    val dotColor = colorScheme.onBackground.copy(alpha = 0.07f)
    val fabRingColor = colorScheme.onBackground.copy(alpha = 0.3f)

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
            // Top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SONDRA",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = colorScheme.onBackground
                )
            }

            Spacer(Modifier.height(12.dp))

            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(colorScheme.onBackground.copy(alpha = 0.04f))
                    .border(1.dp, colorScheme.onBackground.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = MutedText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search recordings...",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = colorScheme.onBackground.copy(alpha = 0.28f),
                            letterSpacing = 1.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = colorScheme.onBackground,
                            letterSpacing = 1.sp
                        ),
                        cursorBrush = SolidColor(colorScheme.onBackground),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Filter bar
            val activeLabel = if (selectedCategoryId == null) "ALL"
                else categories.find { it.id == selectedCategoryId }?.name?.uppercase() ?: "ALL"

            val filterPanelBorderColor = colorScheme.onBackground.copy(alpha = 0.15f)
            val filterPanelTopLineColor = colorScheme.onBackground.copy(alpha = 0.12f)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, filterPanelBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { filtersExpanded = !filtersExpanded }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FILTER",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = MutedText,
                            letterSpacing = 1.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(colorScheme.onBackground)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = activeLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = colorScheme.background,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (categories.isNotEmpty()) {
                            Text(
                                text = "${categories.size} TAGS",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = MutedText,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = if (filtersExpanded) "↑" else "↓",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = MutedText
                        )
                    }
                }

                if (filtersExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                drawLine(
                                    color = filterPanelTopLineColor,
                                    start = Offset(0f, 0f),
                                    end = Offset(size.width, 0f),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .padding(12.dp)
                    ) {
                        androidx.compose.foundation.layout.FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IndustrialFilterChip(
                                label = "ALL",
                                selected = selectedCategoryId == null,
                                onClick = {
                                    viewModel.onCategorySelected(null)
                                    filtersExpanded = false
                                }
                            )
                            categories.forEach { category ->
                                IndustrialFilterChip(
                                    label = category.name.uppercase(),
                                    selected = category.id == selectedCategoryId,
                                    onClick = {
                                        viewModel.onCategorySelected(category.id)
                                        filtersExpanded = false
                                    },
                                    onLongClick = { categoryToDelete = category }
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .border(1.dp, colorScheme.onBackground.copy(alpha = 0.22f))
                                    .clickable { showCreateCategoryDialog = true }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+ NEW",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.sp,
                                    color = MutedText,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }

            // Create category dialog
            if (showCreateCategoryDialog) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { showCreateCategoryDialog = false; newCategoryName = "" }) {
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
                                Text("// NEW CATEGORY", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { showCreateCategoryDialog = false; newCategoryName = "" })
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, colorScheme.onBackground)
                                        .padding(horizontal = 10.dp, vertical = 9.dp)
                                ) {
                                    if (newCategoryName.isEmpty()) {
                                        Text("category name...", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground.copy(alpha = 0.3f))
                                    }
                                    BasicTextField(
                                        value = newCategoryName,
                                        onValueChange = { newCategoryName = it },
                                        textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = colorScheme.onBackground),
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
                                        .clickable { showCreateCategoryDialog = false; newCategoryName = "" }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(colorScheme.onBackground)
                                        .clickable {
                                            if (newCategoryName.isNotBlank()) viewModel.createCategory(newCategoryName.trim())
                                            showCreateCategoryDialog = false
                                            newCategoryName = ""
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CREATE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = colorScheme.background, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Delete recordings dialog
            if (showDeleteConfirm) {
                androidx.compose.ui.window.Dialog(onDismissRequest = { showDeleteConfirm = false }) {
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
                                Text("// DELETE RECORDINGS", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { showDeleteConfirm = false })
                            }
                            Text(
                                text = "This will permanently remove selected recordings and their files.",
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
                                        .clickable { showDeleteConfirm = false }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDC2626))
                                        .clickable { showDeleteConfirm = false; viewModel.deleteSelected() }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("DELETE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = Color.White, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Delete category dialog
            categoryToDelete?.let { category ->
                androidx.compose.ui.window.Dialog(onDismissRequest = { categoryToDelete = null }) {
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
                                Text("// DELETE CATEGORY", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = colorScheme.onBackground)
                                Text("×", fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, color = MutedText, modifier = Modifier.clickable { categoryToDelete = null })
                            }
                            Text(
                                text = "Remove \"${category.name}\"?",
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
                                        .clickable { categoryToDelete = null }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("CANCEL", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MutedText, letterSpacing = 1.5.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDC2626))
                                        .clickable { viewModel.deleteCategory(category.id); categoryToDelete = null }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("DELETE", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = Color.White, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (isSelectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedIds.size} selected",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = colorScheme.onBackground,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "SELECT ALL",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        color = colorScheme.onBackground,
                        letterSpacing = 1.sp,
                        modifier = Modifier.clickable { viewModel.selectAll() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = "DELETE",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = Color(0xFFDC2626),
                            letterSpacing = 1.sp,
                            modifier = Modifier.clickable { showDeleteConfirm = true }
                        )
                        Text(
                            text = "CANCEL",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MutedText,
                            letterSpacing = 1.sp,
                            modifier = Modifier.clickable { viewModel.clearSelection() }
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECORDINGS",
                        fontFamily = SpaceGroteskFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onBackground,
                        letterSpacing = 0.sp
                    )
                    Spacer(Modifier.width(12.dp))
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = colorScheme.onBackground.copy(alpha = 0.12f),
                        thickness = 1.dp
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (recordings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "NO RECORDINGS FOUND",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            color = MutedText,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Tap the mic to start",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MutedText.copy(alpha = 0.6f),
                            letterSpacing = 1.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(recordings, key = { it.id }) { recording ->
                        RecordingCard(
                            recording = recording,
                            onClick = {
                                if (isSelectionMode) viewModel.toggleSelection(recording.id)
                                else onNavigateToDetail(recording.id)
                            },
                            onLongClick = {
                                if (!isSelectionMode) viewModel.enterSelectionMode(recording.id)
                            },
                            isSelectionMode = isSelectionMode,
                            isSelected = recording.id in selectedIds
                        )
                    }
                }
            }
        }

        // Settings FAB (bottom-left)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .rotate(rotation)
                    .drawBehind {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        drawCircle(
                            color = fabRingColor,
                            radius = size.minDimension / 2 - 2.dp.toPx(),
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash)
                        )
                    }
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colorScheme.onBackground, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable { onNavigateToSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = colorScheme.background,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Mic FAB (bottom-right)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, end = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .rotate(rotation)
                    .drawBehind {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        drawCircle(
                            color = fabRingColor,
                            radius = size.minDimension / 2 - 2.dp.toPx(),
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = dash)
                        )
                    }
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colorScheme.onBackground, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable { onNavigateToRecording() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Mic,
                    contentDescription = "New recording",
                    tint = colorScheme.background,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IndustrialFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(30.dp)
            .background(if (selected) colorScheme.onBackground else Color.Transparent)
            .border(1.dp, if (selected) colorScheme.onBackground else colorScheme.onBackground.copy(alpha = 0.22f))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colorScheme.background else MutedText,
            letterSpacing = 1.5.sp
        )
    }
}
