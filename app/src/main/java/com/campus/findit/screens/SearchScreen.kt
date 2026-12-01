package com.campus.findit.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus
import com.campus.findit.ui.components.CampusLocationDropdown
import com.campus.findit.ui.components.EmptyStateView
import com.campus.findit.ui.components.ItemListCard
import com.campus.findit.ui.theme.FoundTeal
import com.campus.findit.ui.theme.LostRed
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.OutlineSubtle
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.ui.theme.TextPrimary
import com.campus.findit.viewmodel.FindItViewModel
import com.campus.findit.viewmodel.SortOrder

@Composable
fun SearchScreen(
    viewModel: FindItViewModel,
    onNavigateToItemDetails: (Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val filterState by viewModel.searchFilterState.collectAsStateWithLifecycle()
    val filteredItems by viewModel.filteredSearchItems.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
    ) {
        // Header + Search Input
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
                Text(
                    text = "Search & Filter",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (filterState.activeFilterCount > 0 || filterState.query.isNotBlank()) {
                    TextButton(onClick = { viewModel.clearAllFilters() }) {
                        Text("Reset (${filterState.activeFilterCount})")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = filterState.query,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search by item name, description, or zone...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = NavyPrimary
                    )
                },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = OffWhiteBackground,
                    unfocusedContainerColor = OffWhiteBackground,
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = OutlineSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Campus Location Tag Dropdown
            CampusLocationDropdown(
                selectedLocation = filterState.selectedLocation,
                onLocationSelected = { viewModel.updateLocationFilter(it) },
                includeAllOption = true,
                label = "Campus Location"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Status & Sort Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterState.selectedStatus == null,
                        onClick = { viewModel.updateStatusFilter(null) },
                        label = { Text("All Status") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = filterState.selectedStatus == ItemStatus.LOST.value,
                        onClick = {
                            viewModel.updateStatusFilter(
                                if (filterState.selectedStatus == ItemStatus.LOST.value) null
                                else ItemStatus.LOST.value
                            )
                        },
                        label = { Text("Lost") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LostRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = filterState.selectedStatus == ItemStatus.FOUND.value,
                        onClick = {
                            viewModel.updateStatusFilter(
                                if (filterState.selectedStatus == ItemStatus.FOUND.value) null
                                else ItemStatus.FOUND.value
                            )
                        },
                        label = { Text("Found") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FoundTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = !filterState.includeClaimed,
                        onClick = { viewModel.toggleIncludeClaimed(!filterState.includeClaimed) },
                        label = { Text("Active Only") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = true,
                        onClick = {
                            val next = if (filterState.sortOrder == SortOrder.NEWEST_FIRST) {
                                SortOrder.OLDEST_FIRST
                            } else {
                                SortOrder.NEWEST_FIRST
                            }
                            viewModel.updateSortOrder(next)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = "Sort",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(filterState.sortOrder.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterState.selectedCategory == null,
                        onClick = { viewModel.updateCategoryFilter(null) },
                        label = { Text("All Categories") }
                    )
                }
                items(ItemCategory.entries) { category ->
                    val isSelected = filterState.selectedCategory == category.label
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            viewModel.updateCategoryFilter(
                                if (isSelected) null else category.label
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else category.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(category.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = category.accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Result Count Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredItems.size} matching ${if (filteredItems.size == 1) "item" else "items"}",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
            Text(
                text = "Sorted: ${filterState.sortOrder.label}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }

        // Dynamic Results Feed
        if (filteredItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.SearchOff,
                title = "No matching items found",
                subtitle = "Try adjusting your search keywords, category, or campus location filter.",
                actionLabel = "Clear All Filters",
                onActionClick = { viewModel.clearAllFilters() }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    ItemListCard(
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
        }
    }
}
