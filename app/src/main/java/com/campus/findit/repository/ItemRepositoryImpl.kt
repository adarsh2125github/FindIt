package com.campus.findit.repository

import com.campus.findit.dao.ItemDao
import com.campus.findit.data.RemoteSyncDataSource
import com.campus.findit.database.SampleDataSeeder
import com.campus.findit.model.Item
import kotlinx.coroutines.flow.Flow

class ItemRepositoryImpl(
    private val itemDao: ItemDao,
    private val remoteSyncDataSource: RemoteSyncDataSource
) : ItemRepository {

    override fun getAllItems(): Flow<List<Item>> = itemDao.getAllItems()

    override fun getItemsByStatus(status: String): Flow<List<Item>> = itemDao.getItemsByStatus(status)

    override fun getItemById(itemId: Int): Flow<Item?> = itemDao.getItemById(itemId)

    override suspend fun getItemByIdOnce(itemId: Int): Item? = itemDao.getItemByIdOnce(itemId)

    override fun getMyPosts(): Flow<List<Item>> = itemDao.getMyPosts()

    override fun getSavedItems(): Flow<List<Item>> = itemDao.getSavedItems()

    override fun searchAndFilterItems(
        query: String,
        category: String?,
        status: String?,
        location: String?
    ): Flow<List<Item>> = itemDao.searchAndFilterItems(
        query = query.trim(),
        category = category,
        status = status,
        location = location
    )

    override suspend fun insertItem(item: Item): Long {
        val id = itemDao.insertItem(item)
        remoteSyncDataSource.pushItem(item.copy(id = id.toInt()))
        return id
    }

    override suspend fun updateItem(item: Item) {
        itemDao.updateItem(item)
        remoteSyncDataSource.pushItem(item)
    }

    override suspend fun deleteItem(item: Item) {
        itemDao.deleteItem(item)
        remoteSyncDataSource.deleteRemoteItem(item.remoteId)
    }

    override suspend fun deleteItemById(itemId: Int) {
        val existing = itemDao.getItemByIdOnce(itemId)
        itemDao.deleteItemById(itemId)
        remoteSyncDataSource.deleteRemoteItem(existing?.remoteId)
    }

    override suspend fun toggleBookmark(itemId: Int, isBookmarked: Boolean) {
        itemDao.updateBookmarkStatus(itemId, isBookmarked)
    }

    override suspend fun updateClaimedStatus(itemId: Int, isClaimed: Boolean) {
        itemDao.updateClaimedStatus(itemId, isClaimed)
    }

    override suspend fun updateItemStatus(itemId: Int, status: String) {
        itemDao.updateItemStatus(itemId, status)
    }

    override suspend fun clearAllBookmarks() {
        itemDao.clearAllBookmarks()
    }

    override suspend fun seedDemoDataIfNeeded(force: Boolean, userName: String, userContact: String) {
        if (force || itemDao.getItemCount() == 0) {
            val demoItems = SampleDataSeeder.getInitialDemoItems(userName, userContact)
            itemDao.insertItems(demoItems)
        }
    }
}
