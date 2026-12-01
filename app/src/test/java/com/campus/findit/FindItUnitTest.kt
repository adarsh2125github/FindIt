package com.campus.findit

import com.campus.findit.database.SampleDataSeeder
import com.campus.findit.model.CampusLocation
import com.campus.findit.model.ItemCategory
import com.campus.findit.model.ItemStatus
import com.campus.findit.model.UserProfile
import com.campus.findit.viewmodel.SearchFilterState
import com.campus.findit.viewmodel.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FindItUnitTest {

    @Test
    fun sampleDataSeeder_providesBothLostAndFoundItems() {
        val items = SampleDataSeeder.getInitialDemoItems("Alex Rivera", "alex@campus.edu")
        assertTrue(items.size >= 8)
        assertTrue(items.any { it.status == ItemStatus.LOST.value })
        assertTrue(items.any { it.status == ItemStatus.FOUND.value })
        assertTrue(items.any { it.isClaimed })
        assertTrue(items.any { it.isOwnedByCurrentUser })
        assertTrue(items.any { it.isBookmarked })
    }

    @Test
    fun itemCategory_containsAllRequiredCategories() {
        val labels = ItemCategory.entries.map { it.label }
        val expected = listOf(
            "Electronics", "Books", "Wallets", "ID Cards",
            "Keys", "Clothing", "Accessories", "Others"
        )
        assertEquals(expected, labels)
    }

    @Test
    fun campusLocation_containsAllRequiredZones() {
        val zones = CampusLocation.entries.map { it.displayName }
        val expected = listOf(
            "Library", "Academic Block", "Hostel", "Cafeteria",
            "Sports Complex", "Parking Area", "Student Activity Center",
            "Labs", "Other"
        )
        assertEquals(expected, zones)
    }

    @Test
    fun searchFilterState_countsActiveFiltersCorrectly() {
        val defaultState = SearchFilterState()
        assertEquals(0, defaultState.activeFilterCount)

        val filtered = SearchFilterState(
            selectedCategory = ItemCategory.ELECTRONICS.label,
            selectedStatus = ItemStatus.LOST.value,
            selectedLocation = CampusLocation.LIBRARY.displayName,
            includeClaimed = false,
            sortOrder = SortOrder.OLDEST_FIRST
        )
        assertEquals(5, filtered.activeFilterCount)
    }

    @Test
    fun userProfile_computesInitialsCorrectly() {
        assertEquals("AR", UserProfile(name = "Alex Rivera").initials)
        assertEquals("S", UserProfile(name = "Sam").initials)
        assertEquals("ST", UserProfile(name = "   ").initials)
    }
}
