package com.campus.findit.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object MyPosts : Screen("my_posts")
    data object Saved : Screen("saved")
    data object Profile : Screen("profile")
    data object AddLostItem : Screen("add_lost_item")
    data object AddFoundItem : Screen("add_found_item")

    data object EditItem : Screen("edit_item/{itemId}") {
        fun createRoute(itemId: Int) = "edit_item/$itemId"
    }

    data object ItemDetails : Screen("item_details/{itemId}") {
        fun createRoute(itemId: Int) = "item_details/$itemId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val findItBottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Rounded.Home),
    BottomNavItem(Screen.Search, "Search", Icons.Rounded.Search),
    BottomNavItem(Screen.MyPosts, "My Posts", Icons.Rounded.Inventory2),
    BottomNavItem(Screen.Saved, "Saved", Icons.Rounded.Bookmark),
    BottomNavItem(Screen.Profile, "Profile", Icons.Rounded.Person)
)
