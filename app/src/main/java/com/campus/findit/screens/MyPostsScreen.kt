package com.campus.findit.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.findit.model.Item
import com.campus.findit.model.ItemStatus
import com.campus.findit.ui.components.CampusLocationTag
import com.campus.findit.ui.components.DateFormatter
import com.campus.findit.ui.components.EmptyStateView
import com.campus.findit.ui.components.ItemThumbnail
import com.campus.findit.ui.components.StatusBadge
import com.campus.findit.ui.theme.LostRed
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.RecoveredGreen
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.ui.theme.TextSecondary
import com.campus.findit.viewmodel.FindItViewModel

private enum class MyPostTab(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    RECOVERED("Recovered")
}

@Composable
fun MyPostsScreen(
    viewModel: FindItViewModel,
    onNavigateToItemDetails: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToAddLost: () -> Unit,
    onNavigateToAddFound: () -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoDeleteMessage: (String) -> Unit
) {
    val myPosts by viewModel.myPosts.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(MyPostTab.ALL) }
    var itemPendingDelete by remember { mutableStateOf<Item?>(null) }

    val displayedPosts = remember(myPosts, selectedTab) {
        when (selectedTab) {
            MyPostTab.ALL -> myPosts
            MyPostTab.ACTIVE -> myPosts.filter { !it.isClaimed }
            MyPostTab.RECOVERED -> myPosts.filter { it.isClaimed }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhiteSurface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Posts",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage, update, or mark items as recovered",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Button(
                    onClick = onNavigateToAddLost,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Post", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MyPostTab.entries.forEach { tab ->
                    val count = when (tab) {
                        MyPostTab.ALL -> myPosts.size
                        MyPostTab.ACTIVE -> myPosts.count { !it.isClaimed }
                        MyPostTab.RECOVERED -> myPosts.count { it.isClaimed }
                    }
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text("${tab.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (displayedPosts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Inventory2,
                title = if (myPosts.isEmpty()) "You haven't posted anything yet" else "No posts in this tab",
                subtitle = if (myPosts.isEmpty()) {
                    "Report a lost or found item on campus and track its recovery status here."
                } else {
                    "Switch tabs or create a new campus report."
                },
                actionLabel = "Report Found Item",
                onActionClick = onNavigateToAddFound
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedPosts, key = { it.id }) { item ->
                    MyPostManageCard(
                        item = item,
                        onCardClick = { onNavigateToItemDetails(item.id) },
                        onEditClick = { onNavigateToEdit(item.id) },
                        onToggleRecoveredClick = {
                            viewModel.toggleClaimedStatus(item)
                            onShowMessage(
                                if (item.isClaimed) "Post reopened as active"
                                else "Marked as recovered!"
                            )
                        },
                        onSwitchStatusClick = {
                            val nextLabel = if (item.status == ItemStatus.LOST.value) "Found" else "Lost"
                            viewModel.toggleLostFoundStatus(item)
                            onShowMessage("Status switched to $nextLabel")
                        },
                        onDeleteClick = { itemPendingDelete = item }
                    )
                }
            }
        }
    }

    itemPendingDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { itemPendingDelete = null },
            title = { Text("Delete Post?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to delete \"${pending.name}\"? You can undo immediately after deleting.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteItem(pending)
                        itemPendingDelete = null
                        onShowUndoDeleteMessage("Deleted \"${pending.name}\"")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LostRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MyPostManageCard(
    item: Item,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleRecoveredClick: () -> Unit,
    onSwitchStatusClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhiteSurface),
        border = BorderStroke(1.dp, OutlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                ItemThumbnail(
                    imageUri = item.imageUri,
                    categoryName = item.category,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(status = item.status, isClaimed = item.isClaimed)
                        Text(
                            text = DateFormatter.formatRelative(item.datePosted),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    CampusLocationTag(location = item.campusLocation)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = OutlineSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            // Primary Management Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleRecoveredClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (item.isClaimed) NavyPrimary else RecoveredGreen
                    ),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (item.isClaimed) "Reopen" else "Recovered",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onSwitchStatusClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (item.status == ItemStatus.LOST.value) "Set Found" else "Set Lost",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Secondary Edit & Delete Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Post", color = NavyPrimary)
                }
                TextButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = LostRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", color = LostRed)
                }
            }
        }
    }
}
