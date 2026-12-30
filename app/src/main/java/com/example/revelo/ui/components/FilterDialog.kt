package com.example.revelo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.revelo.ui.theme.RelicSmallShape
import com.example.revelo.ui.viewmodels.FeedMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(
    initialKeyword: String,
    initialSubreddit: String,
    isNsfw: Boolean,
    isRemoved: String,
    feedMode: FeedMode,
    availableSubreddits: List<Pair<String, Int>> = emptyList(),
    onDismiss: () -> Unit,
    onApply: (keyword: String, subreddit: String, nsfw: Boolean, removed: String) -> Unit,
    onReset: () -> Unit
) {
    var tempKeyword by remember { mutableStateOf(initialKeyword) }
    var tempSubreddit by remember { mutableStateOf(initialSubreddit) }
    var tempNsfw by remember { mutableStateOf(isNsfw) }
    var tempRemoved by remember { mutableStateOf(isRemoved) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = CutCornerShape(topStart = 14.dp, topEnd = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "FILTER SEARCH",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (feedMode == FeedMode.POSTS) "KEYWORD IN TITLE" else "KEYWORD IN COMMENT",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = tempKeyword,
                    onValueChange = { tempKeyword = it },
                    placeholder = { Text("e.g. update, announcement...") },
                    singleLine = true,
                    shape = RelicSmallShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "SUBREDDIT SCOPE",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = tempSubreddit,
                    onValueChange = { tempSubreddit = it },
                    placeholder = { Text("all subreddits (e.g. technology)") },
                    prefix = {
                        Text("r/", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
                    },
                    singleLine = true,
                    shape = RelicSmallShape,
                    modifier = Modifier.fillMaxWidth()
                )

                if (availableSubreddits.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableSubreddits.forEach { (sub, count) ->
                            val isSelected = tempSubreddit.trim().removePrefix("r/").equals(sub, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = { tempSubreddit = if (isSelected) "" else sub },
                                shape = RelicSmallShape,
                                label = {
                                    Text(
                                        text = "r/$sub ($count)",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RelicSmallShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Include NSFW (18+)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Show mature posts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Switch(checked = tempNsfw, onCheckedChange = { tempNsfw = it })
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DELETED / REMOVED CONTENT",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ALL" to "All",
                        "ACTIVE" to "Active Only",
                        "DELETED" to "Deleted",
                        "REMOVED" to "Removed"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = tempRemoved == key,
                            onClick = { tempRemoved = key },
                            shape = RelicSmallShape,
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        onApply(tempKeyword, tempSubreddit, tempNsfw, tempRemoved)
                        onDismiss()
                    },
                    shape = RelicSmallShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("APPLY FILTERS", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                OutlinedButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    },
                    shape = RelicSmallShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}