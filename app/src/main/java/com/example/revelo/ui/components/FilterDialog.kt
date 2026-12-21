package com.example.revelo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.revelo.ui.theme.RelicCardShape
import com.example.revelo.ui.theme.RelicSmallShape
import com.example.revelo.ui.viewmodels.FeedMode

@Composable
fun FilterDialog(
    initialKeyword: String,
    initialSubreddit: String,
    isNsfw: Boolean,
    isRemoved: String,
    feedMode: FeedMode,
    onDismiss: () -> Unit,
    onApply: (keyword: String, subreddit: String, nsfw: Boolean, removed: String) -> Unit,
    onReset: () -> Unit
) {
    var tempKeyword by remember { mutableStateOf(initialKeyword) }
    var tempSubreddit by remember { mutableStateOf(initialSubreddit) }

    var tempNsfw by remember { mutableStateOf(isNsfw) }
    var tempRemoved by remember { mutableStateOf(isRemoved) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RelicCardShape,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Filter & Search Scope", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (feedMode == FeedMode.POSTS) "Search title keywords" else "Search comment body",
                        style = MaterialTheme.typography.labelMedium,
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
                        text = "Subreddit Scope",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = tempSubreddit,
                        onValueChange = { tempSubreddit = it },
                        placeholder = { Text("all subreddits (e.g. technology)") },
                        prefix = { Text("r/") },
                        singleLine = true,
                        shape = RelicSmallShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Include NSFW (18+)", style = MaterialTheme.typography.bodyMedium)
                        Text("Show mature posts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Switch(
                        checked = tempNsfw,
                        onCheckedChange = { tempNsfw = it }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Deleted / Removed Content", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ALL" to "All", "ONLY_REMOVED" to "Only Deleted", "HIDE_REMOVED" to "Hide Deleted").forEach { (key, label) ->
                            FilterChip(
                                selected = tempRemoved == key,
                                onClick = { tempRemoved = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(tempKeyword, tempSubreddit, tempNsfw, tempRemoved)
                    onDismiss()
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onReset()
                        onDismiss()
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}