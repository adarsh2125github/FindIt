package com.campus.findit.data

import android.content.Context
import com.campus.findit.database.AppDatabase
import com.campus.findit.repository.ItemRepository
import com.campus.findit.repository.ItemRepositoryImpl

/**
 * Manual Dependency Injection container scoped to the Application lifecycle.
 */
interface AppContainer {
    val itemRepository: ItemRepository
    val userPreferences: UserPreferences
    val remoteSyncDataSource: RemoteSyncDataSource
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    override val remoteSyncDataSource: RemoteSyncDataSource by lazy {
        OfflineOnlySyncDataSource()
    }

    override val itemRepository: ItemRepository by lazy {
        ItemRepositoryImpl(
            itemDao = database.itemDao(),
            remoteSyncDataSource = remoteSyncDataSource
        )
    }

    override val userPreferences: UserPreferences by lazy {
        UserPreferences(context)
    }
}
