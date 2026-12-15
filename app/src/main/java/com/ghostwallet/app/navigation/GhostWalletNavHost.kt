package com.ghostwallet.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ghostwallet.app.feature.activity.ActivityScreen
import com.ghostwallet.app.feature.cards.CardsScreen
import com.ghostwallet.app.feature.home.HomeScreen
import com.ghostwallet.app.feature.profile.ProfileScreen
import com.ghostwallet.app.feature.wallet.WalletScreen
import com.ghostwallet.app.ui.theme.GhostBackground
import com.ghostwallet.app.ui.theme.GhostCardBackground
import com.ghostwallet.app.ui.theme.GhostPrimaryPurple
import com.ghostwallet.app.ui.theme.GhostPrimaryText
import com.ghostwallet.app.ui.theme.GhostSecondaryText

data class BottomNavItem(
    val destination: NavDestination,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(NavDestination.HOME, Icons.Outlined.Home),
    BottomNavItem(NavDestination.WALLET, Icons.Outlined.AccountBalanceWallet),
    BottomNavItem(NavDestination.ACTIVITY, Icons.Outlined.History),
    BottomNavItem(NavDestination.CARDS, Icons.Outlined.CreditCard),
    BottomNavItem(NavDestination.PROFILE, Icons.Outlined.Person)
)

@Composable
fun GhostWalletNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = GhostBackground,
        bottomBar = {
            NavigationBar(
                containerColor = GhostCardBackground,
                tonalElevation = 0.dp,
                contentColor = GhostPrimaryText
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == item.destination.route
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.destination.label
                            )
                        },
                        label = {
                            Text(text = item.destination.label)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GhostPrimaryPurple,
                            selectedTextColor = GhostPrimaryPurple,
                            unselectedIconColor = GhostSecondaryText,
                            unselectedTextColor = GhostSecondaryText,
                            indicatorColor = GhostPrimaryPurple.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavDestination.HOME.route) { HomeScreen() }
            composable(NavDestination.WALLET.route) { WalletScreen() }
            composable(NavDestination.ACTIVITY.route) { ActivityScreen() }
            composable(NavDestination.CARDS.route) { CardsScreen() }
            composable(NavDestination.PROFILE.route) { ProfileScreen() }
        }
    }
}
