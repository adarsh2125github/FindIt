package com.campus.findit.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.campus.findit.model.ItemStatus
import com.campus.findit.screens.AddFoundItemScreen
import com.campus.findit.screens.AddLostItemScreen
import com.campus.findit.screens.HomeScreen
import com.campus.findit.screens.ItemDetailsScreen
import com.campus.findit.screens.ItemFormScreen
import com.campus.findit.screens.MyPostsScreen
import com.campus.findit.screens.ProfileScreen
import com.campus.findit.screens.SavedItemsScreen
import com.campus.findit.screens.SearchScreen
import com.campus.findit.screens.SplashScreen
import com.campus.findit.ui.theme.NavyContainer
import com.campus.findit.ui.theme.NavyPrimary
import com.campus.findit.ui.theme.OffWhiteBackground
import com.campus.findit.ui.theme.PureWhiteSurface
import com.campus.findit.ui.theme.TextMuted
import com.campus.findit.viewmodel.FindItViewModel
import kotlinx.coroutines.launch

@Composable
fun FindItRootApp(
    viewModel: FindItViewModel,
    navController: NavHostController = rememberNavController()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = remember { findItBottomNavItems.map { it.screen.route }.toSet() }
    val showBottomBar = currentRoute in bottomBarRoutes

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun showUndoDeleteMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastDelete()
            }
        }
    }

    fun navigateToBottomTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = OffWhiteBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = PureWhiteSurface,
                    tonalElevation = 4.dp
                ) {
                    findItBottomNavItems.forEach { item ->
                        val selected = currentRoute == item.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToBottomTab(item.screen.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NavyPrimary,
                                selectedTextColor = NavyPrimary,
                                indicatorColor = NavyContainer,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            // 1. Splash Screen
            composable(Screen.Splash.route) {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            // 2. Home Screen
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToSearch = {
                        viewModel.clearAllFilters()
                        navigateToBottomTab(Screen.Search.route)
                    },
                    onNavigateToCategory = { category ->
                        viewModel.applyQuickFilter(category = category)
                        navigateToBottomTab(Screen.Search.route)
                    },
                    onNavigateToStatusFilter = { status ->
                        viewModel.applyQuickFilter(status = status)
                        navigateToBottomTab(Screen.Search.route)
                    },
                    onNavigateToLocationFilter = { location ->
                        viewModel.applyQuickFilter(location = location)
                        navigateToBottomTab(Screen.Search.route)
                    },
                    onNavigateToAddLost = {
                        navController.navigate(Screen.AddLostItem.route)
                    },
                    onNavigateToAddFound = {
                        navController.navigate(Screen.AddFoundItem.route)
                    },
                    onNavigateToItemDetails = { itemId ->
                        navController.navigate(Screen.ItemDetails.createRoute(itemId))
                    },
                    onShowMessage = ::showMessage
                )
            }

            // 3. Search Screen
            composable(Screen.Search.route) {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateToItemDetails = { itemId ->
                        navController.navigate(Screen.ItemDetails.createRoute(itemId))
                    },
                    onShowMessage = ::showMessage
                )
            }

            // 4. Add Lost Item Screen
            composable(
                route = Screen.AddLostItem.route,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(280)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(240)
                    )
                }
            ) {
                AddLostItemScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onSavedSuccess = { message ->
                        showMessage(message)
                        navController.popBackStack()
                    }
                )
            }

            // 5. Add Found Item Screen
            composable(
                route = Screen.AddFoundItem.route,
                enterTransition = {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(280)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(240)
                    )
                }
            ) {
                AddFoundItemScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onSavedSuccess = { message ->
                        showMessage(message)
                        navController.popBackStack()
                    }
                )
            }

            // Edit Existing Item Route
            composable(
                route = Screen.EditItem.route,
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
                ItemFormScreen(
                    viewModel = viewModel,
                    initialStatus = ItemStatus.LOST,
                    editItemId = itemId,
                    onNavigateBack = { navController.popBackStack() },
                    onSavedSuccess = { message ->
                        showMessage(message)
                        navController.popBackStack()
                    }
                )
            }

            // 6. Item Details Screen
            composable(
                route = Screen.ItemDetails.route,
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
                ItemDetailsScreen(
                    itemId = itemId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { id ->
                        navController.navigate(Screen.EditItem.createRoute(id))
                    },
                    onShowMessage = ::showMessage
                )
            }

            // 7. My Posts Screen
            composable(Screen.MyPosts.route) {
                MyPostsScreen(
                    viewModel = viewModel,
                    onNavigateToItemDetails = { itemId ->
                        navController.navigate(Screen.ItemDetails.createRoute(itemId))
                    },
                    onNavigateToEdit = { itemId ->
                        navController.navigate(Screen.EditItem.createRoute(itemId))
                    },
                    onNavigateToAddLost = {
                        navController.navigate(Screen.AddLostItem.route)
                    },
                    onNavigateToAddFound = {
                        navController.navigate(Screen.AddFoundItem.route)
                    },
                    onShowMessage = ::showMessage,
                    onShowUndoDeleteMessage = ::showUndoDeleteMessage
                )
            }

            // 8. Saved Items Screen
            composable(Screen.Saved.route) {
                SavedItemsScreen(
                    viewModel = viewModel,
                    onNavigateToItemDetails = { itemId ->
                        navController.navigate(Screen.ItemDetails.createRoute(itemId))
                    },
                    onNavigateToSearch = {
                        viewModel.clearAllFilters()
                        navigateToBottomTab(Screen.Search.route)
                    },
                    onShowMessage = ::showMessage
                )
            }

            // 9. Profile Screen
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onNavigateToMyPosts = { navigateToBottomTab(Screen.MyPosts.route) },
                    onNavigateToSaved = { navigateToBottomTab(Screen.Saved.route) },
                    onShowMessage = ::showMessage
                )
            }
        }
    }
}
