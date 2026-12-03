package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.NamaaDatabase
import com.example.data.local.entity.MarketAssetEntity
import com.example.data.repository.SimulationRepository
import com.example.domain.model.AppLanguage
import com.example.ui.components.MarketTopHeader
import com.example.ui.components.SavingsActionBottomSheet
import com.example.ui.components.SavingsActionType
import com.example.ui.components.TradeAction
import com.example.ui.components.TradeBottomSheet
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.InsightsLogScreen
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.PortfolioSavingsScreen
import com.example.ui.theme.NamaaTheme
import com.example.ui.viewmodel.SimulationUiState
import com.example.ui.viewmodel.SimulationViewModel

const val ROUTE_MARKET = "market"
const val ROUTE_PORTFOLIO = "portfolio"
const val ROUTE_INSIGHTS = "insights"

class MainActivity : ComponentActivity() {

    private val viewModel: SimulationViewModel by viewModels {
        val db = NamaaDatabase.getInstance(applicationContext)
        SimulationViewModel.Factory(SimulationRepository(db.namaaDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            NamaaAppRoot(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.persistTimerSnapshot()
    }
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun NamaaAppRoot(
    uiState: SimulationUiState,
    viewModel: SimulationViewModel
) {
    val activeLanguage = (uiState as? SimulationUiState.Ready)?.language ?: AppLanguage.AR
    val layoutDirection = if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = stringsFor(activeLanguage)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings
    ) {
        NamaaTheme(language = activeLanguage) {
            when (uiState) {
                is SimulationUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                is SimulationUiState.Ready -> {
                    NamaaMainScaffold(
                        state = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun NamaaMainScaffold(
    state: SimulationUiState.Ready,
    viewModel: SimulationViewModel
) {
    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_MARKET
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingTrade by remember { mutableStateOf<Pair<MarketAssetEntity, TradeAction>?>(null) }
    var pendingSavingsAction by remember { mutableStateOf<SavingsActionType?>(null) }

    LaunchedEffect(state.language) {
        viewModel.feedback.collect { banner ->
            val msg = if (state.language == AppLanguage.AR) banner.messageAr else banner.messageEn
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navItems = listOf(
        NavDestinationItem(
            route = ROUTE_MARKET,
            label = strings.navMarket,
            selectedIcon = Icons.Rounded.Storefront,
            unselectedIcon = Icons.Outlined.Storefront,
            testTag = "nav_market"
        ),
        NavDestinationItem(
            route = ROUTE_PORTFOLIO,
            label = strings.navPortfolio,
            selectedIcon = Icons.Rounded.AccountBalanceWallet,
            unselectedIcon = Icons.Outlined.AccountBalanceWallet,
            testTag = "nav_portfolio"
        ),
        NavDestinationItem(
            route = ROUTE_INSIGHTS,
            label = strings.navInsights,
            selectedIcon = Icons.Rounded.Insights,
            unselectedIcon = Icons.Outlined.Insights,
            testTag = "nav_insights"
        )
    )

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    MarketTopHeader(
                        roundNumber = state.player.roundNumber,
                        remainingSeconds = state.remainingSeconds,
                        netWorth = state.netWorth,
                        cashBalance = state.player.cashBalance,
                        savingsBalance = state.player.savingsBalance,
                        onToggleLanguage = { viewModel.toggleLanguage() }
                    )

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_MARKET,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        composable(ROUTE_MARKET) {
                            MarketScreen(
                                player = state.player,
                                assets = state.assets,
                                language = state.language,
                                isWideScreen = isWideScreen,
                                onTradeClick = { asset, action ->
                                    pendingTrade = asset to action
                                }
                            )
                        }
                        composable(ROUTE_PORTFOLIO) {
                            PortfolioSavingsScreen(
                                player = state.player,
                                assets = state.assets,
                                netWorth = state.netWorth,
                                portfolioMarketValue = state.portfolioMarketValue,
                                unrealizedProfit = state.unrealizedProfit,
                                language = state.language,
                                onSavingsAction = { actionType ->
                                    pendingSavingsAction = actionType
                                },
                                onTradeClick = { asset, action ->
                                    pendingTrade = asset to action
                                }
                            )
                        }
                        composable(ROUTE_INSIGHTS) {
                            InsightsLogScreen(
                                smartTip = state.smartTip,
                                achievements = state.achievements,
                                transactions = state.transactions,
                                language = state.language,
                                onResetSimulation = { viewModel.resetSimulation() }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingTrade?.let { (selectedAsset, action) ->
        val freshAsset = state.assets.firstOrNull { it.id == selectedAsset.id } ?: selectedAsset
        TradeBottomSheet(
            asset = freshAsset,
            action = action,
            cashBalance = state.player.cashBalance,
            language = state.language,
            onDismiss = { pendingTrade = null },
            onConfirm = { qty ->
                if (action == TradeAction.BUY) {
                    viewModel.buyAsset(freshAsset.id, qty)
                } else {
                    viewModel.sellAsset(freshAsset.id, qty)
                }
            }
        )
    }

    pendingSavingsAction?.let { actionType ->
        SavingsActionBottomSheet(
            actionType = actionType,
            cashBalance = state.player.cashBalance,
            savingsBalance = state.player.savingsBalance,
            onDismiss = { pendingSavingsAction = null },
            onConfirm = { amount ->
                if (actionType == SavingsActionType.DEPOSIT) {
                    viewModel.depositToSavings(amount)
                } else {
                    viewModel.withdrawFromSavings(amount)
                }
            }
        )
    }
}
