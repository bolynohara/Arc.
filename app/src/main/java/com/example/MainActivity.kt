package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import com.example.ui.theme.HarmoniSlideSpring
import com.example.ui.theme.HarmoniTheme
import com.example.ui.theme.LiquidAuroraBackground
import com.example.ui.theme.LocalLiquidGlassConfig
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HarmoniNavigationRail(
                            currentTab = currentTab,
                            showLabels = showRailLabels && settings.navShowLabels,
                            onSelect = { viewModel.navigateTo(it) }
                        )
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
                            HarmoniBottomBar(
                                currentTab = currentTab,
                                showLabels = settings.navShowLabels,
                                onSelect = { viewModel.navigateTo(it) }
                            )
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

/**
 * Floating bottom navigation bar that displays all 6 destinations on Home
 * and smoothly collapses into a compact centered "Beranda" pill button
 * whenever the user enters any category screen.
 */
@Composable
private fun HarmoniBottomBar(
    currentTab: MainTab,
    showLabels: Boolean,
    onSelect: (MainTab) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val isCollapsed = currentTab != MainTab.HOME
    val selectedIndex = navDestinations.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)

    val containerColor = when {
        config.liteMode -> cs.surfaceContainer
        config.isDark -> Color(0xFF0D1729).copy(alpha = 0.88f)
        else -> Color.White.copy(alpha = 0.88f)
    }
    val borderColor = when {
        config.liteMode -> cs.outlineVariant.copy(alpha = 0.55f)
        config.isDark -> Color.White.copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.94f)
    }
    val indicatorColor = if (config.isDark) {
        cs.primary.copy(alpha = 0.24f)
    } else {
        cs.primary.copy(alpha = 0.14f)
    }
    val indicatorBorder = cs.primary.copy(alpha = if (config.isDark) 0.45f else 0.26f)
    val barHeight = if (showLabels) 64.dp else 56.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isCollapsed,
            transitionSpec = {
                if (smooth) {
                    (fadeIn(tween(190)) + scaleIn(
                        initialScale = 0.84f,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 460f)
                    )).togetherWith(
                        fadeOut(tween(130)) + scaleOut(
                            targetScale = 0.84f,
                            animationSpec = tween(140)
                        )
                    ).using(
                        SizeTransform(clip = false) { _, _ ->
                            spring(dampingRatio = 0.82f, stiffness = 420f)
                        }
                    )
                } else {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                }
            },
            label = "bottom_nav_collapse"
        ) { collapsed ->
            if (collapsed) {
                Row(
                    modifier = Modifier
                        .height(50.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(containerColor)
                        .border(1.dp, borderColor, RoundedCornerShape(26.dp))
                        .clickable { onSelect(MainTab.HOME) }
                        .padding(horizontal = 20.dp)
                        .testTag("nav_home_collapsed"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(indicatorColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = "Kembali ke Beranda",
                            tint = cs.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = "Beranda",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = cs.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .clip(RoundedCornerShape(26.dp))
                        .background(containerColor)
                        .border(1.dp, borderColor, RoundedCornerShape(26.dp))
                        .padding(horizontal = 5.dp, vertical = 5.dp)
                ) {
                    val itemWidth = maxWidth / navDestinations.size
                    val indicatorOffsetX by animateDpAsState(
                        targetValue = itemWidth * selectedIndex,
                        animationSpec = if (smooth) HarmoniSlideSpring else tween(0),
                        label = "bottom_nav_indicator_x"
                    )

                    // Shared sliding capsule indicator
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(indicatorOffsetX.roundToPx(), 0) }
                            .width(itemWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(indicatorColor)
                            .border(0.8.dp, indicatorBorder, RoundedCornerShape(20.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        navDestinations.forEachIndexed { index, dest ->
                            val selected = index == selectedIndex
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.08f else 0.96f,
                                animationSpec = if (smooth) spring(dampingRatio = 0.72f, stiffness = 480f) else tween(0),
                                label = "nav_icon_scale"
                            )
                            val contentColor = if (selected) cs.primary else cs.onSurfaceVariant

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { if (!selected) onSelect(dest.tab) }
                                    )
                                    .testTag("nav_${dest.tab.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(if (showLabels) 21.dp else 23.dp)
                                        .graphicsLayer {
                                            if (smooth) {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                        }
                                )
                                if (showLabels) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            lineHeight = 11.sp
                                        ),
                                        color = contentColor,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Matching vertical NavigationRail with a smooth sliding capsule indicator for tablets/landscape.
 */
@Composable
private fun HarmoniNavigationRail(
    currentTab: MainTab,
    showLabels: Boolean,
    onSelect: (MainTab) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val selectedIndex = navDestinations.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)

    val containerColor = when {
        config.liteMode -> cs.surfaceContainer
        config.isDark -> Color(0xFF0D1729).copy(alpha = 0.86f)
        else -> Color.White.copy(alpha = 0.84f)
    }
    val borderColor = when {
        config.liteMode -> cs.outlineVariant.copy(alpha = 0.55f)
        config.isDark -> Color.White.copy(alpha = 0.14f)
        else -> Color.White.copy(alpha = 0.92f)
    }
    val indicatorColor = if (config.isDark) cs.primary.copy(alpha = 0.24f) else cs.primary.copy(alpha = 0.14f)
    val itemHeight = if (showLabels) 56.dp else 48.dp
    val railWidth = if (showLabels) 74.dp else 60.dp

    val indicatorOffsetY by animateDpAsState(
        targetValue = (itemHeight + 4.dp) * selectedIndex,
        animationSpec = if (smooth) HarmoniSlideSpring else tween(0),
        label = "rail_nav_indicator_y"
    )

    Box(
        modifier = Modifier
            .width(railWidth)
            .fillMaxHeight()
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(0, indicatorOffsetY.roundToPx()) }
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(indicatorColor)
                    .border(0.8.dp, cs.primary.copy(alpha = if (config.isDark) 0.45f else 0.26f), RoundedCornerShape(18.dp))
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                navDestinations.forEachIndexed { index, dest ->
                    val selected = index == selectedIndex
                    val contentColor = if (selected) cs.primary else cs.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { if (!selected) onSelect(dest.tab) }
                            )
                            .testTag("nav_${dest.tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        if (showLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dest.tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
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
            val forward = targetState.ordinal > initialState.ordinal
            val enter = slideInHorizontally(animationSpec = tween(190)) { w ->
                val dx = (w * 0.06f).roundToInt()
                if (forward) dx else -dx
            } + fadeIn(animationSpec = tween(170))
            val exit = slideOutHorizontally(animationSpec = tween(120)) { w ->
                val dx = (w * 0.04f).roundToInt()
                if (forward) -dx else dx
            } + fadeOut(animationSpec = tween(100))
            enter togetherWith exit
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
