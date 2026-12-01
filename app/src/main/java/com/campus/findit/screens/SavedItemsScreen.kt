package com.campus.findit.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.findit.ui.components.EmptyStateView
import com.campus.findit.ui.components.ItemListCard
import com.campus.findit.ui.theme.LostRed
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.viewmodel.FindItViewModel

@Composable
fun SavedItemsScreen(
    viewModel: FindItViewModel,
    onNavigateToItemDetails: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val savedItems by viewModel.savedItems.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhiteSurface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Saved Items",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${savedItems.size} bookmarked ${if (savedItems.size == 1) "item" else "items"} to track",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            if (savedItems.isNotEmpty()) {
                TextButton(onClick = { showClearDialog = true }) {
                    Text("Clear All", color = LostRed)
                }
            }
        }

        if (savedItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.BookmarkBorder,
                title = "No saved items yet",
                subtitle = "Tap the bookmark icon on any lost or found listing to keep track of it here.",
                actionLabel = "Browse Campus Items",
                onActionClick = onNavigateToSearch
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(savedItems, key = { it.id }) { item ->
                    ItemListCard(
                        item = item,
                        onClick = { onNavigateToItemDetails(item.id) },
                        onBookmarkClick = {
                            viewModel.toggleBookmark(item)
                            onShowMessage("Removed \"${item.name}\" from Saved Items")
                        }
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear Saved Items?", fontWeight = FontWeight.Bold) },
            text = { Text("This will remove all bookmarked items from your Saved list.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllSavedItems()
                        showClearDialog = false
                        onShowMessage("Cleared all saved items")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LostRed)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
