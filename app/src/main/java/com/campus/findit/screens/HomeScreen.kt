package com.campus.findit.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.findit.model.Item
import androidx.compose.material.icons.rounded.LocationOn
import com.campus.findit.model.CampusLocation
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus
import com.campus.findit.ui.components.CompactItemCard
import com.campus.findit.ui.components.EmptyStateView
import com.campus.findit.ui.components.FindItLogoMark
import com.campus.findit.ui.components.ItemListCard
import com.campus.findit.ui.components.LoadingStateView
import com.campus.findit.ui.components.SectionHeader
import com.campus.findit.ui.theme.FoundTeal
import com.campus.findit.ui.theme.LostOrange
import com.campus.findit.ui.theme.LostRed
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.NavyPrimaryLight
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.RecoveredGreen
import com.campus.findit.ui.theme.SkyAccent
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.ui.theme.TextSecondary
import com.campus.findit.viewmodel.FindItViewModel

@Composable
fun HomeScreen(
    viewModel: FindItViewModel,
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToStatusFilter: (String) -> Unit,
    onNavigateToLocationFilter: (String) -> Unit,
    onNavigateToAddLost: () -> Unit,
    onNavigateToAddFound: () -> Unit,
    onNavigateToItemDetails: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    if (isLoading) {
        LoadingStateView()
        return
    }

    val recentItems = allItems.take(6)
    val lostItems = allItems.filter { it.status == ItemStatus.LOST.value && !it.isClaimed }.take(5)
    val foundItems = allItems.filter { it.status == ItemStatus.FOUND.value && !it.isClaimed }.take(5)
    val activeLostCount = allItems.count { it.status == ItemStatus.LOST.value && !it.isClaimed }
    val activeFoundCount = allItems.count { it.status == ItemStatus.FOUND.value && !it.isClaimed }
    val recoveredCount = allItems.count { it.isClaimed }
    val firstName = userProfile.name.trim().substringBefore(" ").ifBlank { "Student" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Brand Header + Welcome Message
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FindItLogoMark(size = 42.dp)
                        Column {
                            Text(
                                text = "FindIt",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NavyPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Campus Lost & Found",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NavyPrimary.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = "${allItems.size} posts",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Welcome Hero Card with Live Campus Stats
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyPrimary, NavyPrimaryLight)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = "Welcome back, $firstName",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Misplaced something on campus or found someone's item? Post or search in seconds.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Interactive Search Bar inside Hero
                        Surface(
                            onClick = onNavigateToSearch,
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhiteSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Search AirPods, ID card, Library...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroStatPill(
                                label = "Lost",
                                count = activeLostCount,
                                dotColor = Color(0xFFFCA5A5),
                                modifier = Modifier.weight(1f)
                            )
                            HeroStatPill(
                                label = "Found",
                                count = activeFoundCount,
                                dotColor = Color(0xFF5EEAD4),
                                modifier = Modifier.weight(1f)
                            )
                            HeroStatPill(
                                label = "Recovered",
                                count = recoveredCount,
                                dotColor = Color(0xFF86EFAC),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Action Buttons (Report Lost / Report Found)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Report Lost",
                    subtitle = "Post missing item",
                    icon = Icons.Rounded.Campaign,
                    gradientColors = listOf(LostRed, LostOrange),
                    onClick = onNavigateToAddLost,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Report Found",
                    subtitle = "Help return item",
                    icon = Icons.Rounded.VolunteerActivism,
                    gradientColors = listOf(FoundTeal, RecoveredGreen),
                    onClick = onNavigateToAddFound,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // 3. Categories Strip (All 8 Required Categories)
        item {
            SectionHeader(
                title = "Browse Categories",
                actionLabel = "All Items",
                onActionClick = onNavigateToSearch,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ItemCategory.entries) { category ->
                    CategoryChipCard(
                        category = category,
                        count = allItems.count { it.category.equals(category.label, ignoreCase = true) },
                        onClick = { onNavigateToCategory(category.label) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // 3b. Campus Zones Quick Filter Strip
        item {
            SectionHeader(
                title = "Campus Zones",
                actionLabel = "Filter",
                onActionClick = onNavigateToSearch,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CampusLocation.entries) { location ->
                    val count = allItems.count {
                        it.campusLocation.equals(location.displayName, ignoreCase = true) && !it.isClaimed
                    }
                    Surface(
                        onClick = { onNavigateToLocationFilter(location.displayName) },
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhiteSurface,
                        border = BorderStroke(1.dp, OutlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = location.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                shape = CircleShape,
                                color = NavyPrimary.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // 4. Recently Posted Items
        if (allItems.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Inventory2,
                    title = "No campus posts yet",
                    subtitle = "Be the first to report a lost or found item on campus.",
                    actionLabel = "Report Lost Item",
                    onActionClick = onNavigateToAddLost
                )
            }
        } else {
            item {
                SectionHeader(
                    title = "Recently Posted",
                    actionLabel = "See All",
                    onActionClick = onNavigateToSearch,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentItems, key = { "recent_${it.id}" }) { item ->
                        CompactItemCard(
                            item = item,
                            onClick = { onNavigateToItemDetails(item.id) },
                            onBookmarkClick = {
                                viewModel.toggleBookmark(item)
                                onShowMessage(
                                    if (item.isBookmarked) "Removed from Saved Items"
                                    else "Saved to your bookmarks"
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 5. Lost Items Section
            item {
                SectionHeader(
                    title = "Lost on Campus",
                    actionLabel = "See All",
                    onActionClick = { onNavigateToStatusFilter(ItemStatus.LOST.value) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (lostItems.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhiteSurface,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "No active lost items right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(lostItems, key = { "lost_${it.id}" }) { item ->
                    ItemListCard(
                        item = item,
                        onClick = { onNavigateToItemDetails(item.id) },
                        onBookmarkClick = {
                            viewModel.toggleBookmark(item)
                            onShowMessage(
                                if (item.isBookmarked) "Removed from Saved Items"
                                else "Saved to your bookmarks"
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(22.dp)) }

            // 6. Found Items Section
            item {
                SectionHeader(
                    title = "Found on Campus",
                    actionLabel = "See All",
                    onActionClick = { onNavigateToStatusFilter(ItemStatus.FOUND.value) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (foundItems.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhiteSurface,
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "No active found items right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(foundItems, key = { "found_${it.id}" }) { item ->
                    ItemListCard(
                        item = item,
                        onClick = { onNavigateToItemDetails(item.id) },
                        onBookmarkClick = {
                            viewModel.toggleBookmark(item)
                            onShowMessage(
                                if (item.isBookmarked) "Removed from Saved Items"
                                else "Saved to your bookmarks"
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    count: Int,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$count $label",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AddCircleOutline,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun CategoryChipCard(
    category: ItemCategory,
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, OutlineSubtle),
        shadowElevation = 1.dp,
        modifier = Modifier.width(104.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(category.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.label,
                    tint = category.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$count items",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
