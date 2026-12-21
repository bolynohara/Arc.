package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.notifications.NotificationHelper
import com.example.features.calendar.CalendarScreen
import com.example.features.finance.FinanceScreen
import com.example.features.home.HomeScreen
import com.example.features.ibadah.IbadahScreen
import com.example.features.productivity.ProductivityScreen
import com.example.features.settings.SettingsSheet
import com.example.features.tools.ToolsScreen
import com.example.ui.components.MinimalSplashScreen
import com.example.ui.theme.HarmoniTheme
import com.example.ui.theme.LiquidAuroraBackground
import com.example.ui.theme.LocalLiquidGlassConfig

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannels(this)
        setContent {
            val viewModel: HarmoniViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            HarmoniTheme(
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
                useCustomThemeColor = settings.useCustomThemeColor,
                customThemeColor = settings.customThemeColor,
                glassIntensity = settings.glassIntensity,
                smoothAnimations = settings.smoothAnimations,
                liteMode = settings.liteMode
            ) {
                HarmoniApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(MainTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MainTab.IBADAH, Icons.Rounded.Mosque, Icons.Outlined.Mosque),
    NavDestination(MainTab.CALENDAR, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestination(MainTab.PRODUCTIVITY, Icons.Rounded.EventNote, Icons.Outlined.EventNote),
    NavDestination(MainTab.FINANCE, Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NavDestination(MainTab.TOOLS, Icons.Rounded.Construction, Icons.Outlined.Construction)
)

@Composable
private fun HarmoniApp(viewModel: HarmoniViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current

    var showSplash by rememberSaveable { mutableStateOf(true) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.scheduleTodayPrayerAlarms()
    }

    LaunchedEffect(showSplash) {
        if (!showSplash) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                settings.notifGlobalEnabled &&
                !NotificationHelper.hasNotificationPermission(context)
            ) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else if (settings.notifGlobalEnabled) {
                viewModel.scheduleTodayPrayerAlarms()
            }
        }
    }

    BackHandler(enabled = !showSplash && currentTab != MainTab.HOME && !showSettings) {
        viewModel.navigateTo(MainTab.HOME)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidAuroraBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val showRailLabels = maxHeight >= 460.dp

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavigationRail(
                        containerColor = when {
                            config.liteMode -> cs.surfaceContainer
                            config.isDark -> Color(0xFF0D1729).copy(alpha = 0.78f)
                            else -> Color.White.copy(alpha = 0.74f)
                        },
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(24.dp))
                            .border(
                                width = 1.dp,
                                color = when {
                                    config.liteMode -> cs.outlineVariant.copy(alpha = 0.55f)
                                    config.isDark -> Color.White.copy(alpha = 0.14f)
                                    else -> Color.White.copy(alpha = 0.90f)
                                },
                                shape = RoundedCornerShape(24.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(dest.tab) },
                                    icon = {
                                        Icon(
                                            if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.tab.label
                                        )
                                    },
                                    label = if (showRailLabels && settings.navShowLabels) {
                                        { Text(dest.tab.label, maxLines = 1) }
                                    } else null,
                                    alwaysShowLabel = showRailLabels && settings.navShowLabels,
                                    modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 980.dp)
                        ) {
                            MainScreenContent(
                                currentTab = currentTab,
                                viewModel = viewModel,
                                smooth = config.smoothAnimations,
                                contentPadding = PaddingValues(top = 0.dp, bottom = 10.dp)
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            NavigationBar(
                                containerColor = when {
                                    config.liteMode -> cs.surfaceContainer
                                    config.isDark -> Color(0xFF0D1729).copy(alpha = 0.78f)
                                    else -> Color.White.copy(alpha = 0.76f)
                                },
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .border(
                                        width = 1.dp,
                                        color = when {
                                            config.liteMode -> cs.outlineVariant.copy(alpha = 0.55f)
                                            config.isDark -> Color.White.copy(alpha = 0.14f)
                                            else -> Color.White.copy(alpha = 0.90f)
                                        },
                                        shape = RoundedCornerShape(26.dp)
                                    )
                            ) {
                                navDestinations.forEach { dest ->
                                    val selected = currentTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(dest.tab) },
                                        icon = {
                                            Icon(
                                                if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.tab.label
                                            )
                                        },
                                        label = if (settings.navShowLabels) {
                                            {
                                                Text(
                                                    dest.tab.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else null,
                                        alwaysShowLabel = settings.navShowLabels,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = cs.primary,
                                            selectedTextColor = cs.primary,
                                            indicatorColor = cs.primary.copy(alpha = 0.16f),
                                            unselectedIconColor = cs.onSurfaceVariant,
                                            unselectedTextColor = cs.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    MainScreenContent(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        smooth = config.smoothAnimations,
                        contentPadding = innerPadding
                    )
                }
            }
        }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(animationSpec = tween(0)),
            exit = if (config.smoothAnimations) {
                fadeOut(animationSpec = tween(360)) + scaleOut(
                    targetScale = 1.04f,
                    animationSpec = tween(360)
                )
            } else {
                fadeOut(animationSpec = tween(180))
            }
        ) {
            MinimalSplashScreen(
                smoothAnimations = config.smoothAnimations,
                onFinished = { showSplash = false }
            )
        }
    }

    if (showSettings) {
        SettingsSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.setShowSettings(false) }
        )
    }
}

@Composable
private fun MainScreenContent(
    currentTab: MainTab,
    viewModel: HarmoniViewModel,
    smooth: Boolean,
    contentPadding: PaddingValues
) {
    if (!smooth) {
        when (currentTab) {
            MainTab.HOME -> HomeScreen(viewModel, contentPadding)
            MainTab.IBADAH -> IbadahScreen(viewModel, contentPadding)
            MainTab.CALENDAR -> CalendarScreen(viewModel, contentPadding)
            MainTab.PRODUCTIVITY -> ProductivityScreen(viewModel, contentPadding)
            MainTab.FINANCE -> FinanceScreen(viewModel, contentPadding)
            MainTab.TOOLS -> ToolsScreen(viewModel, contentPadding)
        }
        return
    }

    AnimatedContent(
        targetState = currentTab,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "main_tab_transition"
    ) { tab ->
        when (tab) {
            MainTab.HOME -> HomeScreen(viewModel, contentPadding)
            MainTab.IBADAH -> IbadahScreen(viewModel, contentPadding)
            MainTab.CALENDAR -> CalendarScreen(viewModel, contentPadding)
            MainTab.PRODUCTIVITY -> ProductivityScreen(viewModel, contentPadding)
            MainTab.FINANCE -> FinanceScreen(viewModel, contentPadding)
            MainTab.TOOLS -> ToolsScreen(viewModel, contentPadding)
        }
    }
}
