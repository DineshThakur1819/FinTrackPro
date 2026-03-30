package com.dinesh.fintrackpro.navigation

import android.net.Uri
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fintrackpro.core.domain.model.Category
import com.fintrackpro.feature.analytics.ui.AnalyticsScreen
import com.fintrackpro.feature.auth.ui.LoginScreen
import com.fintrackpro.feature.auth.ui.RegisterScreen
import com.fintrackpro.feature.budget.ui.BudgetOverviewScreen
import com.fintrackpro.feature.budget.ui.SetLimitScreen
import com.fintrackpro.feature.dashboard.ui.DashboardScreen
import com.fintrackpro.feature.dsa.ui.DsaScreen
import com.fintrackpro.feature.openbanking.ui.LinkedAccountsScreen
import com.fintrackpro.feature.openbanking.ui.OAuthCallbackScreen
import com.fintrackpro.feature.openbanking.ui.OAuthConsentScreen
import com.fintrackpro.feature.openbanking.ui.ReconnectScreen
import com.fintrackpro.feature.security.ui.SecurityScreen
import com.fintrackpro.feature.settings.ui.SettingsScreen
import com.fintrackpro.feature.transactions.ui.AddTransactionScreen
import com.fintrackpro.feature.transactions.ui.TransactionListScreen

// ── Bottom nav items ──────────────────────────────────────────────────────────

data class BottomNavItem(
    val route: String,
    val icon:  ImageVector,
    val label: String,
)

val bottomNavItems = listOf(
    BottomNavItem(Route.Dashboard,         Icons.Default.Home,      "Dashboard"),
    BottomNavItem(Route.Transactions.List, Icons.Default.List,      "Transactions"),
    BottomNavItem(Route.Budget.Overview,   Icons.Default.PieChart,  "Budget"),
    BottomNavItem(Route.Analytics,         Icons.Default.Analytics, "Analytics"),
    BottomNavItem(Route.Settings,          Icons.Default.Settings,  "Settings"),
)

private val bottomNavRoutes = bottomNavItems.map { it.route }.toSet()

// ── Root nav graph ────────────────────────────────────────────────────────────

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                FinTrackBottomNavBar(
                    navController = navController,
                    currentRoute  = currentRoute,
                )
            }
        }
    ) { ->
        NavHost(
            navController    = navController,
            startDestination = Route.Auth.Login,
        ) {

            // ── Auth ──────────────────────────────────────────────────────
            composable(Route.Auth.Login) {
                LoginScreen(
                    onNavigateToDashboard = {
                        navController.navigate(Route.Dashboard) {
                            popUpTo(Route.Auth.Login) { inclusive = true }
                        }
                    },
                    onNavigateToRegister  = { navController.navigate(Route.Auth.Register) },
                )
            }
            composable(Route.Auth.Register) {
                RegisterScreen(
                    onRegistrationSuccess = {
                        navController.navigate(Route.Dashboard) {
                            popUpTo(Route.Auth.Register) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                )
            }

            // ── Dashboard ─────────────────────────────────────────────────
            composable(Route.Dashboard) {
                DashboardScreen(
                    onNavigateToTransactions = { navController.navigate(Route.Transactions.List) },
                    onNavigateToAddTx        = { navController.navigate(Route.Transactions.Add) },
                    onNavigateToOpenBanking  = { navController.navigate(Route.OpenBanking.List) },
                )
            }

            // ── Transactions ──────────────────────────────────────────────
            composable(Route.Transactions.List) {
                TransactionListScreen(
                    onNavigateToAdd    = { navController.navigate(Route.Transactions.Add) },
                    onNavigateToDetail = { id -> navController.navigate("${Route.Transactions.Detail}/$id") },
                    onNavigateBack     = { navController.popBackStack() },
                )
            }
            composable(Route.Transactions.Add) {
                AddTransactionScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(
                route     = "${Route.Transactions.Detail}/{txId}",
                arguments = listOf(navArgument("txId") { type = NavType.StringType }),
            ) {
                // Full detail screen — Phase 02
                AddTransactionScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Budget ────────────────────────────────────────────────────
            composable(Route.Budget.Overview) {
                BudgetOverviewScreen(
                    onNavigateToSetLimit = { category ->
                        navController.navigate("${Route.Budget.SetLimit}/${category.name}")
                    },
                )
            }
            composable(
                route     = "${Route.Budget.SetLimit}/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) { back ->
                val categoryName = back.arguments?.getString("category") ?: "OTHER"
                val category     = Category.entries.find { it.name == categoryName } ?: Category.OTHER
                SetLimitScreen(
                    category       = category,
                    onSuccess      = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            // ── Analytics ─────────────────────────────────────────────────
            composable(Route.Analytics) { AnalyticsScreen() }

            // ── Settings ──────────────────────────────────────────────────
            composable(Route.Settings) {
                SettingsScreen(
                    onNavigateToSecurity    = { navController.navigate(Route.Security) },
                    onNavigateToOpenBanking = { navController.navigate(Route.OpenBanking.List) },
                    onLogout                = {
                        navController.navigate(Route.Auth.Login) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }

            // ── Security ──────────────────────────────────────────────────
            composable(Route.Security) {
                SecurityScreen(onNavigateBack = { navController.popBackStack() })
            }

            // ── Open Banking — List ───────────────────────────────────────
            composable(Route.OpenBanking.List) {
                LinkedAccountsScreen(
                    onNavigateToConsent = { bankId ->
                        navController.navigate("${Route.OpenBanking.Consent}/$bankId")
                    },
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            // ── Open Banking — Consent ────────────────────────────────────
            composable(
                route     = "${Route.OpenBanking.Consent}/{bankId}",
                arguments = listOf(navArgument("bankId") { type = NavType.StringType }),
            ) {
                OAuthConsentScreen(
                    onConsentSuccess = { navController.popBackStack() },
                    onNavigateBack   = { navController.popBackStack() },
                )
            }

            // ── Open Banking — OAuth Callback (deep-link) ─────────────────
            composable(
                route     = "${Route.OpenBanking.Callback}?redirectUri={redirectUri}",
                arguments = listOf(navArgument("redirectUri") {
                    type         = NavType.StringType
                    defaultValue = ""
                }),
            ) { back ->
                val redirectUri = back.arguments?.getString("redirectUri") ?: ""
                OAuthCallbackScreen(
                    redirectUri      = Uri.decode(redirectUri),
                    onConsentSuccess = {
                        navController.navigate(Route.OpenBanking.List) {
                            popUpTo(Route.Dashboard) { inclusive = false }
                        }
                    },
                    onNavigateBack   = { navController.popBackStack() },
                )
            }

            // ── Open Banking — Reconnect ──────────────────────────────────
            composable(
                route     = "${Route.OpenBanking.Reconnect}/{bankId}/{bankName}",
                arguments = listOf(
                    navArgument("bankId")   { type = NavType.StringType },
                    navArgument("bankName") { type = NavType.StringType },
                ),
            ) { back ->
                val bankId   = back.arguments?.getString("bankId")   ?: ""
                val bankName = back.arguments?.getString("bankName") ?: bankId
                ReconnectScreen(
                    bankId           = bankId,
                    bankName         = Uri.decode(bankName),
                    onConsentSuccess = { navController.popBackStack() },
                    onNavigateBack   = { navController.popBackStack() },
                )
            }

            // ── DSA Playground ────────────────────────────────────────────
            composable(Route.Dsa) { DsaScreen() }
        }
    }
}

// ── Bottom nav bar ────────────────────────────────────────────────────────────

@Composable
private fun FinTrackBottomNavBar(
    navController: NavController,
    currentRoute:  String?,
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick  = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                icon  = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
            )
        }
    }
}