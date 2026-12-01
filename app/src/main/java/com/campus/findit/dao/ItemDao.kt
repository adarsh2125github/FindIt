package com.campus.findit.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.campus.findit.model.Item
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items ORDER BY datePosted DESC")
    fun getAllItems(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE status = :status ORDER BY datePosted DESC")
    fun getItemsByStatus(status: String): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE id = :itemId LIMIT 1")
    fun getItemById(itemId: Int): Flow<Item?>

    @Query("SELECT * FROM items WHERE id = :itemId LIMIT 1")
    suspend fun getItemByIdOnce(itemId: Int): Item?

    @Query("SELECT * FROM items WHERE isOwnedByCurrentUser = 1 ORDER BY datePosted DESC")
    fun getMyPosts(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE isBookmarked = 1 ORDER BY datePosted DESC")
    fun getSavedItems(): Flow<List<Item>>

    @Query(
        """
        SELECT * FROM items
        WHERE (:query = '' OR name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR campusLocation LIKE '%' || :query || '%' OR additionalDetails LIKE '%' || :query || '%')
          AND (:category IS NULL OR category = :category)
          AND (:status IS NULL OR status = :status)
          AND (:location IS NULL OR campusLocation = :location)
        ORDER BY datePosted DESC
        """
    )
    fun searchAndFilterItems(
        query: String,
        category: String?,
        status: String?,
        location: String?
    ): Flow<List<Item>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: Item): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<Item>)

    @Update
    suspend fun updateItem(item: Item)

    @Delete
    suspend fun deleteItem(item: Item)

    @Query("DELETE FROM items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Int)

    @Query("UPDATE items SET isBookmarked = :isBookmarked WHERE id = :itemId")
    suspend fun updateBookmarkStatus(itemId: Int, isBookmarked: Boolean)

    @Query("UPDATE items SET isClaimed = :isClaimed WHERE id = :itemId")
    suspend fun updateClaimedStatus(itemId: Int, isClaimed: Boolean)

    @Query("UPDATE items SET status = :status WHERE id = :itemId")
    suspend fun updateItemStatus(itemId: Int, status: String)

    @Query("UPDATE items SET isBookmarked = 0 WHERE isBookmarked = 1")
    suspend fun clearAllBookmarks()

    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int
}
