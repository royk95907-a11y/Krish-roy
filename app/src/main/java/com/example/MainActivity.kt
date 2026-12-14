package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CasinoDatabase
import com.example.data.CasinoRepository
import com.example.game.SlotThemeId
import com.example.ui.components.DailyBonusModal
import com.example.ui.components.WalletTopBar
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.PokerHubScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SlotMachineScreen
import com.example.ui.screens.SlotsHubScreen
import com.example.ui.screens.TexasHoldemScreen
import com.example.ui.screens.VideoPokerScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkGoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoyalAceTheme
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.VelvetSurface
import com.example.viewmodel.CasinoViewModel
import com.example.viewmodel.PokerViewModel
import com.example.viewmodel.SlotViewModel

private const val ROUTE_LOBBY = "lobby"
private const val ROUTE_SLOTS = "slots"
private const val ROUTE_POKER = "poker"
private const val ROUTE_REWARDS = "rewards"
private const val ROUTE_SLOT_MACHINE = "slot_machine/{machineKey}"
private const val ROUTE_TEXAS_HOLDEM = "texas_holdem"
private const val ROUTE_VIDEO_POKER = "video_poker"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val MAIN_TABS = listOf(
    NavTab(ROUTE_LOBBY, R.string.nav_lobby, Icons.Filled.Home, Icons.Outlined.Home, "tab_lobby"),
    NavTab(ROUTE_SLOTS, R.string.nav_slots, Icons.Filled.Casino, Icons.Outlined.Casino, "tab_slots"),
    NavTab(ROUTE_POKER, R.string.nav_poker, Icons.Filled.Style, Icons.Outlined.Style, "tab_poker"),
    NavTab(ROUTE_REWARDS, R.string.nav_rewards, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, "tab_rewards")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val db = CasinoDatabase.getInstance(applicationContext)
        val repository = CasinoRepository(db.casinoDao())

        setContent {
            RoyalAceTheme {
                RoyalAceApp(repository = repository)
            }
        }
    }
}

@Composable
fun RoyalAceApp(repository: CasinoRepository) {
    val casinoViewModel: CasinoViewModel = viewModel(factory = CasinoViewModel.Factory(repository))
    val uiState by casinoViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isMainTab = MAIN_TABS.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            casinoViewModel.clearBanner()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (isMainTab) {
                    WalletTopBar(
                        wallet = uiState.wallet,
                        isDailyBonusReady = uiState.isDailyBonusReady,
                        onDailyBonusClick = { casinoViewModel.openDailyBonusModal() },
                        onRefillClick = { casinoViewModel.refillCoins() }
                    )
                }
            },
            bottomBar = {
                if (isMainTab && !useNavigationRail) {
                    NavigationBar(
                        containerColor = VelvetSurface,
                        tonalElevation = 8.dp
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            val showRewardDot = tab.route == ROUTE_REWARDS && (uiState.isDailyBonusReady || uiState.isWheelReady)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (showRewardDot) {
                                                Badge(containerColor = RubyCrimson)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DarkGoldContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                if (isMainTab && useNavigationRail) {
                    NavigationRail(
                        containerColor = VelvetSurface
                    ) {
                        MAIN_TABS.forEach { tab ->
                            val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                            val showRewardDot = tab.route == ROUTE_REWARDS && (uiState.isDailyBonusReady || uiState.isWheelReady)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (showRewardDot) {
                                                Badge(containerColor = RubyCrimson)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = DarkGoldContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = IvoryText.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_LOBBY
                    ) {
                        composable(ROUTE_LOBBY) {
                            LobbyScreen(
                                uiState = uiState,
                                onOpenSlot = { themeId ->
                                    navController.navigate("slot_machine/${themeId.routeKey}")
                                },
                                onOpenHoldem = { navController.navigate(ROUTE_TEXAS_HOLDEM) },
                                onOpenVideoPoker = { navController.navigate(ROUTE_VIDEO_POKER) },
                                onOpenRewards = { navigateToTab(ROUTE_REWARDS) },
                                onOpenDailyModal = { casinoViewModel.openDailyBonusModal() }
                            )
                        }
                        composable(ROUTE_SLOTS) {
                            SlotsHubScreen(
                                uiState = uiState,
                                onSelectMachine = { themeId ->
                                    navController.navigate("slot_machine/${themeId.routeKey}")
                                }
                            )
                        }
                        composable(ROUTE_POKER) {
                            PokerHubScreen(
                                onOpenHoldem = { navController.navigate(ROUTE_TEXAS_HOLDEM) },
                                onOpenVideoPoker = { navController.navigate(ROUTE_VIDEO_POKER) }
                            )
                        }
                        composable(ROUTE_REWARDS) {
                            RewardsScreen(
                                uiState = uiState,
                                onClaimDailyBonus = { casinoViewModel.claimDailyBonus() },
                                onSpinWheel = { casinoViewModel.spinLuckyWheel() },
                                onClaimMission = { casinoViewModel.claimMission(it) },
                                onRefillCoins = { casinoViewModel.refillCoins() }
                            )
                        }
                        composable(
                            route = ROUTE_SLOT_MACHINE,
                            arguments = listOf(navArgument("machineKey") { type = NavType.StringType })
                        ) { entry ->
                            val machineKey = entry.arguments?.getString("machineKey")
                            val themeId = SlotThemeId.fromKey(machineKey)
                            val slotVm: SlotViewModel = viewModel(
                                key = "slot_${themeId.routeKey}",
                                factory = SlotViewModel.Factory(repository, themeId)
                            )
                            val slotState by slotVm.uiState.collectAsStateWithLifecycle()

                            SlotMachineScreen(
                                uiState = slotState,
                                hapticsEnabled = uiState.hapticsEnabled,
                                onSelectBet = { slotVm.selectBet(it) },
                                onSpin = { useBonus -> slotVm.spin(useBonus) },
                                onToggleAutoSpin = { slotVm.toggleAutoSpin() },
                                onDismissBigWin = { slotVm.dismissBigWin() },
                                onRefillCoins = { casinoViewModel.refillCoins() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_TEXAS_HOLDEM) {
                            val pokerVm: PokerViewModel = viewModel(factory = PokerViewModel.Factory(repository))
                            val pokerState by pokerVm.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(pokerState.errorBanner) {
                                val err = pokerState.errorBanner
                                if (err != null) {
                                    snackbarHostState.showSnackbar(err)
                                    pokerVm.clearError()
                                }
                            }

                            TexasHoldemScreen(
                                coins = pokerState.wallet.coins,
                                holdem = pokerState.holdem,
                                onSelectAnte = { pokerVm.selectHoldemAnte(it) },
                                onStartHand = { pokerVm.startHoldemHand() },
                                onCheckOrCall = { pokerVm.holdemCheckOrCall() },
                                onRaise = { pokerVm.holdemRaise() },
                                onFold = { pokerVm.holdemFold() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(ROUTE_VIDEO_POKER) {
                            val pokerVm: PokerViewModel = viewModel(factory = PokerViewModel.Factory(repository))
                            val pokerState by pokerVm.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(pokerState.errorBanner) {
                                val err = pokerState.errorBanner
                                if (err != null) {
                                    snackbarHostState.showSnackbar(err)
                                    pokerVm.clearError()
                                }
                            }

                            VideoPokerScreen(
                                coins = pokerState.wallet.coins,
                                vp = pokerState.videoPoker,
                                onSelectBet = { pokerVm.selectVideoPokerBet(it) },
                                onDeal = { pokerVm.dealVideoPoker() },
                                onToggleHold = { pokerVm.toggleHoldCard(it) },
                                onDraw = { pokerVm.drawVideoPoker() },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showDailyBonusModal) {
        DailyBonusModal(
            wallet = uiState.wallet,
            isDailyReady = uiState.isDailyBonusReady,
            upcomingDay = uiState.upcomingStreakDay,
            remainingMs = uiState.dailyBonusRemainingMs,
            lastClaim = uiState.lastDailyClaim,
            onClaim = { casinoViewModel.claimDailyBonus() },
            onDismiss = { casinoViewModel.dismissDailyBonusModal() }
        )
    }
}
