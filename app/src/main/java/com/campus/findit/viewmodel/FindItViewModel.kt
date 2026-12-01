package com.campus.findit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campus.findit.data.UserPreferences
import com.campus.findit.model.CampusLocation
import com.campus.findit.model.Item
import com.campus.findit.model.ItemStatus
import com.campus.findit.model.UserProfile
import com.campus.findit.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOrder(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First")
}

data class SearchFilterState(
    val query: String = "",
    val selectedCategory: String? = null,
    val selectedStatus: String? = null, // null = All, "LOST", "FOUND"
    val selectedLocation: String? = null,
    val includeClaimed: Boolean = true,
    val sortOrder: SortOrder = SortOrder.NEWEST_FIRST
) {
    val activeFilterCount: Int
        get() = listOfNotNull(selectedCategory, selectedStatus, selectedLocation).size +
            (if (!includeClaimed) 1 else 0) +
            (if (sortOrder != SortOrder.NEWEST_FIRST) 1 else 0)
}

class FindItViewModel(
    private val repository: ItemRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val userProfile: StateFlow<UserProfile> = userPreferences.profile

    val allItems: StateFlow<List<Item>> = repository.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val myPosts: StateFlow<List<Item>> = repository.getMyPosts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val savedItems: StateFlow<List<Item>> = repository.getSavedItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _searchFilterState = MutableStateFlow(SearchFilterState())
    val searchFilterState: StateFlow<SearchFilterState> = _searchFilterState.asStateFlow()

    val filteredSearchItems: StateFlow<List<Item>> = combine(
        allItems,
        _searchFilterState
    ) { items, filter ->
        val query = filter.query.trim()
        val matching = items.filter { item ->
            val matchesQuery = query.isBlank() ||
                item.name.contains(query, ignoreCase = true) ||
                item.description.contains(query, ignoreCase = true) ||
                item.campusLocation.contains(query, ignoreCase = true) ||
                item.category.contains(query, ignoreCase = true) ||
                item.additionalDetails.contains(query, ignoreCase = true)

            val matchesCategory = filter.selectedCategory == null ||
                item.category.equals(filter.selectedCategory, ignoreCase = true)

            val matchesStatus = filter.selectedStatus == null ||
                item.status.equals(filter.selectedStatus, ignoreCase = true)

            val matchesLocation = filter.selectedLocation == null ||
                item.campusLocation.equals(filter.selectedLocation, ignoreCase = true)

            val matchesClaimed = filter.includeClaimed || !item.isClaimed

            matchesQuery && matchesCategory && matchesStatus && matchesLocation && matchesClaimed
        }

        when (filter.sortOrder) {
            SortOrder.NEWEST_FIRST -> matching.sortedByDescending { it.datePosted }
            SortOrder.OLDEST_FIRST -> matching.sortedBy { it.datePosted }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // Store last deleted item to support Snackbar Undo
    private var lastDeletedItem: Item? = null

    init {
        viewModelScope.launch {
            if (!userPreferences.hasSeededInitialData()) {
                val profile = userPreferences.profile.value
                repository.seedDemoDataIfNeeded(
                    force = false,
                    userName = profile.name,
                    userContact = profile.contact
                )
                userPreferences.markInitialDataSeeded()
            }
            _isLoading.value = false
        }
    }

    fun observeItemById(itemId: Int): Flow<Item?> = repository.getItemById(itemId)

    suspend fun getItemByIdOnce(itemId: Int): Item? = repository.getItemByIdOnce(itemId)

    // --- Search & Filter Updates ---

    fun updateSearchQuery(query: String) {
        _searchFilterState.update { it.copy(query = query) }
    }

    fun updateCategoryFilter(category: String?) {
        _searchFilterState.update { it.copy(selectedCategory = category) }
    }

    fun updateStatusFilter(status: String?) {
        _searchFilterState.update { it.copy(selectedStatus = status) }
    }

    fun updateLocationFilter(location: String?) {
        _searchFilterState.update { it.copy(selectedLocation = location) }
    }

    fun toggleIncludeClaimed(include: Boolean) {
        _searchFilterState.update { it.copy(includeClaimed = include) }
    }

    fun updateSortOrder(sortOrder: SortOrder) {
        _searchFilterState.update { it.copy(sortOrder = sortOrder) }
    }

    fun clearAllFilters() {
        _searchFilterState.value = SearchFilterState()
    }

    fun applyQuickFilter(category: String? = null, status: String? = null, location: String? = null) {
        _searchFilterState.value = SearchFilterState(
            selectedCategory = category,
            selectedStatus = status,
            selectedLocation = location
        )
    }

    // --- CRUD Operations ---

    fun createItem(
        name: String,
        description: String,
        category: String,
        imageUri: String?,
        status: String,
        campusLocation: String,
        dateLostOrFound: Long?,
        additionalDetails: String,
        posterName: String,
        posterContact: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val locationEnum = CampusLocation.fromName(campusLocation)
            val newItem = Item(
                name = name.trim(),
                description = description.trim(),
                category = category,
                imageUri = imageUri,
                status = status,
                campusLocation = campusLocation,
                datePosted = System.currentTimeMillis(),
                dateLostOrFound = dateLostOrFound,
                posterName = posterName.trim(),
                posterContact = posterContact.trim(),
                isClaimed = false,
                additionalDetails = additionalDetails.trim(),
                isBookmarked = false,
                isOwnedByCurrentUser = true,
                locationLat = locationEnum.latitude,
                locationLng = locationEnum.longitude
            )
            repository.insertItem(newItem)
            onSaved()
        }
    }

    fun updateExistingItem(
        existingItem: Item,
        name: String,
        description: String,
        category: String,
        imageUri: String?,
        status: String,
        campusLocation: String,
        dateLostOrFound: Long?,
        additionalDetails: String,
        posterName: String,
        posterContact: String,
        onUpdated: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val locationEnum = CampusLocation.fromName(campusLocation)
            val updated = existingItem.copy(
                name = name.trim(),
                description = description.trim(),
                category = category,
                imageUri = imageUri,
                status = status,
                campusLocation = campusLocation,
                dateLostOrFound = dateLostOrFound,
                additionalDetails = additionalDetails.trim(),
                posterName = posterName.trim(),
                posterContact = posterContact.trim(),
                locationLat = locationEnum.latitude,
                locationLng = locationEnum.longitude
            )
            repository.updateItem(updated)
            onUpdated()
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            lastDeletedItem = item
            repository.deleteItem(item)
        }
    }

    fun undoLastDelete() {
        val itemToRestore = lastDeletedItem ?: return
        viewModelScope.launch {
            repository.insertItem(itemToRestore)
            lastDeletedItem = null
        }
    }

    fun toggleBookmark(item: Item) {
        viewModelScope.launch {
            repository.toggleBookmark(item.id, !item.isBookmarked)
        }
    }

    fun toggleClaimedStatus(item: Item) {
        viewModelScope.launch {
            repository.updateClaimedStatus(item.id, !item.isClaimed)
        }
    }

    fun toggleLostFoundStatus(item: Item) {
        val nextStatus = if (item.status == ItemStatus.LOST.value) {
            ItemStatus.FOUND.value
        } else {
            ItemStatus.LOST.value
        }
        viewModelScope.launch {
            repository.updateItemStatus(item.id, nextStatus)
        }
    }

    fun clearAllSavedItems() {
        viewModelScope.launch {
            repository.clearAllBookmarks()
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        userPreferences.updateProfile(profile)
    }

    fun reloadDemoData() {
        viewModelScope.launch {
            val profile = userPreferences.profile.value
            repository.seedDemoDataIfNeeded(
                force = true,
                userName = profile.name,
                userContact = profile.contact
            )
        }
    }
}
