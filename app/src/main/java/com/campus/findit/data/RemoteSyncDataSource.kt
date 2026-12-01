package com.campus.findit.data

import com.campus.findit.model.Item

/**
 * Extension point for future Firebase Firestore & Cloud Storage synchronization.
 * Swap [OfflineOnlySyncDataSource] with a Firebase implementation inside [AppContainer]
 * without modifying any UI screens or ViewModels.
 */
interface RemoteSyncDataSource {
    val isCloudSyncEnabled: Boolean
    suspend fun pushItem(item: Item)
    suspend fun deleteRemoteItem(remoteId: String?)
    suspend fun syncLatestFromCloud(): List<Item>
}

class OfflineOnlySyncDataSource : RemoteSyncDataSource {
    override val isCloudSyncEnabled: Boolean = false
    override suspend fun pushItem(item: Item) {
        // Offline-first Room mode: no-op until Firebase Firestore is attached.
    }

    override suspend fun deleteRemoteItem(remoteId: String?) {
        // Offline-first Room mode: no-op until Firebase Firestore is attached.
    }

    override suspend fun syncLatestFromCloud(): List<Item> = emptyList()
}
