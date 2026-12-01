package com.campus.findit.repository

import com.campus.findit.model.Item
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract abstracting data persistence.
 * Currently backed by Room (offline-first); Firebase Firestore / Storage
 * synchronization can be wired into the implementation without changing UI/ViewModel layers.
 */
interface ItemRepository {
    fun getAllItems(): Flow<List<Item>>
    fun getItemsByStatus(status: String): Flow<List<Item>>
    fun getItemById(itemId: Int): Flow<Item?>
    suspend fun getItemByIdOnce(itemId: Int): Item?
    fun getMyPosts(): Flow<List<Item>>
    fun getSavedItems(): Flow<List<Item>>
    fun searchAndFilterItems(
        query: String,
        category: String?,
        status: String?,
        location: String?
    ): Flow<List<Item>>

    suspend fun insertItem(item: Item): Long
    suspend fun updateItem(item: Item)
    suspend fun deleteItem(item: Item)
    suspend fun deleteItemById(itemId: Int)
    suspend fun toggleBookmark(itemId: Int, isBookmarked: Boolean)
    suspend fun updateClaimedStatus(itemId: Int, isClaimed: Boolean)
    suspend fun updateItemStatus(itemId: Int, status: String)
    suspend fun clearAllBookmarks()
    suspend fun seedDemoDataIfNeeded(force: Boolean = false, userName: String, userContact: String)
}
