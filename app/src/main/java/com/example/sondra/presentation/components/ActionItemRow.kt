package com.example.sondra.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sondra.domain.model.ActionItem
import com.example.sondra.presentation.theme.JetBrainsMonoFontFamily
import com.example.sondra.presentation.theme.MutedText

@Composable
fun ActionItemRow(
    item: ActionItem,
    onToggle: (ActionItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .background(if (item.isDone) colorScheme.onBackground else colorScheme.surface)
                .border(
                    1.5.dp,
                    if (item.isDone) colorScheme.onBackground else colorScheme.onBackground.copy(alpha = 0.3f)
                )
                .clickable { onToggle(item.copy(isDone = !item.isDone)) },
            contentAlignment = Alignment.Center
        ) {
            if (item.isDone) {
                Text(
                    text = "✓",
                    fontSize = 10.sp,
                    color = colorScheme.background
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text = item.text,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = if (item.isDone) MutedText else colorScheme.onBackground,
            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
            lineHeight = 18.sp
        )
    }
}
