package com.campus.findit.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val category: String,
    val imageUri: String? = null,
    val status: String, // "LOST" or "FOUND"
    val campusLocation: String,
    val datePosted: Long = System.currentTimeMillis(),
    val dateLostOrFound: Long? = null,
    val posterName: String,
    val posterContact: String,
    val isClaimed: Boolean = false,
    // Extended fields for additional details, Saved Items, My Posts, and future Maps/Firebase sync
    val additionalDetails: String = "",
    val isBookmarked: Boolean = false,
    val isOwnedByCurrentUser: Boolean = false,
    val locationLat: Double? = null,
    val locationLng: Double? = null,
    val remoteId: String? = null
)
