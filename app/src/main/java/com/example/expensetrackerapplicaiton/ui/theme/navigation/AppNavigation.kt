package com.example.expensetrackerapplicaiton.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.expensetrackerapplicaiton.ui.screens.AddEditExpenseScreen
import com.example.expensetrackerapplicaiton.ui.screens.HomeScreen
import com.example.expensetrackerapplicaiton.ui.screens.StatisticsScreen
import com.example.expensetrackerapplicaiton.viewmodel.ExpenseViewModel

sealed class Screen(val route: String) {
    object Home        : Screen("home")
    object Statistics  : Screen("statistics")
    object AddExpense  : Screen("add_expense")
    object EditExpense : Screen("edit_expense/{expenseId}") {
        fun createRoute(id: Int) = "edit_expense/$id"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: ExpenseViewModel) {
    val navController    = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute     = currentBackStack?.destination?.route

    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.Statistics.route)
    val showFab       = currentRoute == Screen.Home.route

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = "Expense Tracker",
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Rounded.Notifications, "Alerts", tint = Color.White)
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Rounded.AccountCircle, "Profile", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter   = slideInVertically(initialOffsetY = { it }),
                exit    = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 12.dp
                ) {
                    listOf(
                        Triple(Screen.Home.route,       "Home",       Icons.Rounded.Home),
                        Triple(Screen.Statistics.route, "Statistics", Icons.Rounded.BarChart)
                    ).forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick  = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon   = { Icon(icon, label) },
                            label  = { Text(label, fontWeight = FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = MaterialTheme.colorScheme.primary,
                                selectedTextColor   = MaterialTheme.colorScheme.primary,
                                indicatorColor      = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter   = scaleIn() + fadeIn(),
                exit    = scaleOut() + fadeOut()
            ) {
                ExtendedFloatingActionButton(
                    onClick        = { navController.navigate(Screen.AddExpense.route) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = Color.White,
                    shape          = RoundedCornerShape(16.dp),
                    icon           = { Icon(Icons.Rounded.Add, null, modifier = Modifier.size(24.dp)) },
                    text           = { Text("Add", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Home.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(
                route           = Screen.Home.route,
                enterTransition = { fadeIn(tween(300)) },
                exitTransition  = { fadeOut(tween(300)) }
            ) {
                HomeScreen(
                    viewModel = viewModel,
                    onEdit    = { id -> navController.navigate(Screen.EditExpense.createRoute(id)) }
                )
            }

            composable(
                route           = Screen.Statistics.route,
                enterTransition = { fadeIn(tween(300)) },
                exitTransition  = { fadeOut(tween(300)) }
            ) {
                StatisticsScreen(viewModel = viewModel)
            }

            composable(
                route           = Screen.AddExpense.route,
                enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(380)) + fadeIn(tween(380)) },
                exitTransition  = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(380)) + fadeOut(tween(380)) }
            ) {
                AddEditExpenseScreen(
                    viewModel      = viewModel,
                    expense        = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route           = Screen.EditExpense.route,
                arguments       = listOf(navArgument("expenseId") { type = NavType.IntType }),
                enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(380)) + fadeIn(tween(380)) },
                exitTransition  = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(380)) + fadeOut(tween(380)) }
            ) { back ->
                val id       = back.arguments?.getInt("expenseId") ?: return@composable
                val expenses by viewModel.allExpenses.collectAsState()
                val expense  = expenses.find { it.id == id }
                AddEditExpenseScreen(
                    viewModel      = viewModel,
                    expense        = expense,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
