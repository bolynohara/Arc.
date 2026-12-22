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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.notifications.NotificationHelper
import com.example.core.utils.DisplayRefreshRateHelper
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
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private var latestRefreshEnabled: Boolean = true
    private var latestRefreshHz: Int = 120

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
            LaunchedEffect(settings.refreshRateEnabled, settings.targetRefreshRateHz) {
                latestRefreshEnabled = settings.refreshRateEnabled
                latestRefreshHz = settings.targetRefreshRateHz
                DisplayRefreshRateHelper.applyRefreshRate(
                    activity = this@MainActivity,
                    enabled = settings.refreshRateEnabled,
                    targetHz = settings.targetRefreshRateHz
                )
            }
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

    override fun onResume() {
        super.onResume()
        DisplayRefreshRateHelper.applyRefreshRate(
            activity = this,
            enabled = latestRefreshEnabled,
            targetHz = latestRefreshHz
        )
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
    val navRequestId by viewModel.navRequestId.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val isInReaderView by viewModel.isInReaderView.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val config = LocalLiquidGlassConfig.current

    val tabs = remember { MainTab.entries }
    val pagerState = rememberPagerState(
        initialPage = currentTab.ordinal.coerceIn(0, tabs.lastIndex),
        pageCount = { tabs.size }
    )
    val latestTab by rememberUpdatedState(currentTab)
    val latestSmooth by rememberUpdatedState(config.smoothAnimations)
    val pagePositionProvider = remember(pagerState, tabs.size) {
        {
            (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .coerceIn(0f, (tabs.size - 1).toFloat())
        }
    }
    // Tracks the visual midpoint tab matching the sliding capsule position
    val activeIndexProvider = remember(pagerState, tabs.size) {
        {
            (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .roundToInt()
                .coerceIn(0, tabs.lastIndex)
        }
    }
    val isUserDragging by pagerState.interactionSource.collectIsDraggedAsState()

    // Sync ONLY explicit programmatic navigation (bottom bar, rail, quick cards, BackHandler) -> pager.
    // Never fights user horizontal flings or rubber-bands during rapid multi-tab swiping.
    LaunchedEffect(navRequestId) {
        if (navRequestId == 0) return@LaunchedEffect
        val target = latestTab.ordinal.coerceIn(0, tabs.lastIndex)
        if (pagerState.currentPage != target || pagerState.targetPage != target) {
            if (latestSmooth) {
                pagerState.animateScrollToPage(
                    page = target,
                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 620f)
                )
            } else {
                pagerState.scrollToPage(target)
            }
        }
    }

    // Sync user horizontal swipe -> viewModel (never increments navRequestId)
    LaunchedEffect(pagerState) {
        var prevSettled = pagerState.settledPage
        snapshotFlow { pagerState.settledPage }.collect { page ->
            if (page != prevSettled) {
                prevSettled = page
                val swipedTab = tabs.getOrNull(page) ?: return@collect
                viewModel.syncTabFromPager(swipedTab)
            }
        }
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var keepAlivePages by remember { mutableIntStateOf(1) }
    var isNavCollapsedByScroll by remember { mutableStateOf(false) }

    // Quietly pre-warm remaining tabs one at a time after splash so swiping across all 6 tabs
    // runs purely on GPU translation with zero mid-drag composition or disposal stalls.
    LaunchedEffect(showSplash, tabs.size) {
        if (!showSplash) {
            delay(400L)
            while (keepAlivePages < tabs.lastIndex) {
                while (pagerState.isScrollInProgress) {
                    delay(180L)
                }
                keepAlivePages++
                delay(240L)
            }
        }
    }

    LaunchedEffect(currentTab) {
        isNavCollapsedByScroll = false
    }

    val latestNavCollapsed by rememberUpdatedState(isNavCollapsedByScroll)
    val navNestedScroll = remember(pagerState) {
        object : NestedScrollConnection {
            // Plain Float field (not Compose snapshot State) -> zero snapshot overhead per drag pixel
            private var scrollAccumPx = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // Ignore horizontal swipe noise so the nav bar never flickers during tab swipes
                if (pagerState.isScrollInProgress) {
                    scrollAccumPx = 0f
                    return Offset.Zero
                }
                if (abs(available.x) >= abs(available.y)) return Offset.Zero
                val dy = available.y
                if (dy == 0f) return Offset.Zero
                // Reset accumulator on direction reversal so reaction feels snappy
                if ((dy < 0f && scrollAccumPx > 0f) || (dy > 0f && scrollAccumPx < 0f)) {
                    scrollAccumPx = 0f
                }
                scrollAccumPx += dy
                val collapsed = latestNavCollapsed
                if (scrollAccumPx < -36f && !collapsed) {
                    isNavCollapsedByScroll = true
                    scrollAccumPx = 0f
                } else if (scrollAccumPx > 36f && collapsed) {
                    isNavCollapsedByScroll = false
                    scrollAccumPx = 0f
                }
                return Offset.Zero
            }
        }
    }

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
                val isLandscape = maxWidth >= 560.dp
                val moduleColumns = when {
                    maxWidth >= 860.dp -> 4
                    maxWidth >= 560.dp -> 3
                    else -> 2
                }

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
                            activeIndexProvider = activeIndexProvider,
                            pagePositionProvider = pagePositionProvider,
                            isUserDragging = isUserDragging,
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
                                    pagerState = pagerState,
                                    tabs = tabs,
                                    viewModel = viewModel,
                                    keepAlivePages = keepAlivePages,
                                    isLandscape = isLandscape,
                                    moduleColumns = moduleColumns,
                                    swipeEnabled = !isInReaderView,
                                    contentPadding = PaddingValues(top = 0.dp, bottom = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    // Overlay the floating nav bar over Scaffold so shrinking/expanding on scroll
                    // never alters innerPadding or triggers scroll layout jitter.
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(navNestedScroll)
                    ) {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing
                        ) { innerPadding ->
                            MainScreenContent(
                                pagerState = pagerState,
                                tabs = tabs,
                                viewModel = viewModel,
                                keepAlivePages = keepAlivePages,
                                isLandscape = isLandscape,
                                moduleColumns = moduleColumns,
                                swipeEnabled = !isInReaderView,
                                contentPadding = PaddingValues(
                                    top = innerPadding.calculateTopPadding(),
                                    bottom = innerPadding.calculateBottomPadding() + 76.dp
                                )
                            )
                        }

                        HarmoniBottomBar(
                            currentTab = currentTab,
                            activeIndexProvider = activeIndexProvider,
                            pagePositionProvider = pagePositionProvider,
                            isUserDragging = isUserDragging,
                            showLabels = settings.navShowLabels,
                            isScrolledDown = isNavCollapsedByScroll,
                            isInReaderView = isInReaderView,
                            onSelect = { tab ->
                                isNavCollapsedByScroll = false
                                viewModel.navigateTo(tab)
                            },
                            onExpandFromScroll = {
                                isNavCollapsedByScroll = false
                            },
                            modifier = Modifier.align(Alignment.BottomStart)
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

private enum class BottomBarMode {
    FULL_BAR,
    HOME_WITH_LABEL,
    HOME_ICON_ONLY
}

/**
 * Adaptive floating bottom navigation bar with unified height across all states:
 * - Always remains visible as the full 6-tab bar when switching or swiping between
 *   Beranda, Ibadah, Kalender, Agenda, Keuangan, and Alat.
 * - Smoothly collapses into the bottom-left Home button when scrolling down OR
 *   when inside a focused reader view (e.g., reading a Surah, Doa/Wirid, or Maulid).
 *   Shows icon + "Beranda" label when [showLabels] is true, or icon only when false.
 */
@Composable
private fun HarmoniBottomBar(
    currentTab: MainTab,
    activeIndexProvider: () -> Int,
    pagePositionProvider: () -> Float,
    isUserDragging: Boolean,
    showLabels: Boolean,
    isScrolledDown: Boolean,
    isInReaderView: Boolean,
    onSelect: (MainTab) -> Unit,
    onExpandFromScroll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val settledIndex = navDestinations.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)
    val activeIndex by remember(activeIndexProvider) { derivedStateOf(activeIndexProvider) }
    val selectedIndex = if (smooth) activeIndex else settledIndex

    val isCollapsed = isInReaderView || isScrolledDown
    val mode = when {
        !isCollapsed -> BottomBarMode.FULL_BAR
        showLabels -> BottomBarMode.HOME_WITH_LABEL
        else -> BottomBarMode.HOME_ICON_ONLY
    }

    val containerColor = when {
        config.liteMode -> cs.surfaceContainer
        config.isDark -> Color(0xFF0D1729).copy(alpha = 0.90f)
        else -> Color.White.copy(alpha = 0.90f)
    }
    val borderColor = when {
        config.liteMode -> cs.outlineVariant.copy(alpha = 0.55f)
        config.isDark -> Color.White.copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.95f)
    }
    val indicatorColor = if (config.isDark) {
        cs.primary.copy(alpha = 0.24f)
    } else {
        cs.primary.copy(alpha = 0.14f)
    }
    val indicatorBorder = cs.primary.copy(alpha = if (config.isDark) 0.45f else 0.26f)
    val barHeight = if (showLabels) 64.dp else 56.dp
    val cornerRadius = barHeight / 2
    val barShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val innerPillShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius - 4.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = 10.dp
            ),
        contentAlignment = Alignment.BottomStart
    ) {
        AnimatedContent(
            targetState = mode,
            transitionSpec = {
                if (smooth) {
                    val collapsing = targetState != BottomBarMode.FULL_BAR && initialState == BottomBarMode.FULL_BAR
                    val enter = fadeIn(tween(220)) +
                        scaleIn(
                            initialScale = if (collapsing) 0.94f else 0.90f,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 360f)
                        ) +
                        slideInHorizontally(tween(240)) { w ->
                            if (collapsing) -w / 8 else 0
                        }
                    val exit = fadeOut(tween(150)) +
                        scaleOut(
                            targetScale = 0.92f,
                            animationSpec = tween(160)
                        )
                    (enter togetherWith exit).using(
                        SizeTransform(clip = true) { _, _ ->
                            spring(dampingRatio = 0.82f, stiffness = 360f)
                        }
                    )
                } else {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                }
            },
            label = "bottom_nav_scroll_mode"
        ) { targetMode ->
            when (targetMode) {
                BottomBarMode.HOME_ICON_ONLY -> {
                    Box(
                        modifier = Modifier
                            .height(barHeight)
                            .width(barHeight + 8.dp)
                            .minimumInteractiveComponentSize()
                            .clip(barShape)
                            .background(containerColor)
                            .border(1.dp, borderColor, barShape)
                            .clickable {
                                if (currentTab != MainTab.HOME) onSelect(MainTab.HOME)
                                else onExpandFromScroll()
                            }
                            .padding(5.dp)
                            .testTag("nav_home_icon_only"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(innerPillShape)
                                .background(indicatorColor)
                                .border(0.8.dp, indicatorBorder, innerPillShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = if (currentTab != MainTab.HOME) "Kembali ke Beranda" else "Tampilkan menu navigasi",
                                tint = cs.primary,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }

                BottomBarMode.HOME_WITH_LABEL -> {
                    Box(
                        modifier = Modifier
                            .height(barHeight)
                            .widthIn(min = barHeight + 18.dp)
                            .minimumInteractiveComponentSize()
                            .clip(barShape)
                            .background(containerColor)
                            .border(1.dp, borderColor, barShape)
                            .clickable {
                                if (currentTab != MainTab.HOME) onSelect(MainTab.HOME)
                                else onExpandFromScroll()
                            }
                            .padding(5.dp)
                            .testTag("nav_home_collapsed"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .clip(innerPillShape)
                                .background(indicatorColor)
                                .border(0.8.dp, indicatorBorder, innerPillShape)
                                .padding(horizontal = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = if (currentTab != MainTab.HOME) "Kembali ke Beranda" else "Tampilkan menu navigasi",
                                tint = cs.primary,
                                modifier = Modifier.size(23.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Beranda",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 11.sp
                                ),
                                color = cs.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                BottomBarMode.FULL_BAR -> {
                    val density = LocalDensity.current
                    var barInnerWidthPx by remember { mutableIntStateOf(0) }
                    var tapPulse by remember { mutableIntStateOf(0) }
                    var tapTargetIndex by remember { mutableIntStateOf(settledIndex) }
                    val itemWidthPx = barInnerWidthPx.toFloat() / navDestinations.size
                    val horizontalInsetPx = with(density) { 2.dp.toPx() }

                    LaunchedEffect(settledIndex) {
                        tapTargetIndex = settledIndex
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .clip(barShape)
                            .background(containerColor)
                            .border(1.dp, borderColor, barShape)
                            .padding(horizontal = 5.dp, vertical = 5.dp)
                            .onSizeChanged { size ->
                                if (size.width > 0 && size.width != barInnerWidthPx) {
                                    barInnerWidthPx = size.width
                                }
                            }
                    ) {
                        // Fluid water-like liquid glass sliding droplet indicator (100% GPU Canvas)
                        if (barInnerWidthPx > 0) {
                            if (config.liteMode) {
                                val itemWidth = with(density) { itemWidthPx.toDp() }
                                Box(
                                    modifier = Modifier
                                        .graphicsLayer { translationX = selectedIndex * itemWidthPx }
                                        .width(itemWidth)
                                        .fillMaxHeight()
                                        .padding(horizontal = 2.dp)
                                        .background(indicatorColor, innerPillShape)
                                        .border(0.8.dp, indicatorBorder, innerPillShape)
                                )
                            } else {
                                com.example.ui.theme.LiquidWaterGlassHorizontalPill(
                                    pagePositionProvider = pagePositionProvider,
                                    itemWidthPx = itemWidthPx,
                                    targetIndex = tapTargetIndex,
                                    tapPulse = tapPulse,
                                    isDark = config.isDark,
                                    primaryColor = cs.primary,
                                    secondaryColor = cs.secondary,
                                    smooth = smooth,
                                    horizontalInsetPx = horizontalInsetPx,
                                    isUserDragging = isUserDragging,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            navDestinations.forEachIndexed { index, dest ->
                                val selected = index == selectedIndex
                                val contentColor = if (selected) cs.primary else cs.onSurfaceVariant

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(innerPillShape)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                if (index != settledIndex || !selected) {
                                                    tapTargetIndex = index
                                                    tapPulse++
                                                    onSelect(dest.tab)
                                                }
                                            }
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
                                                    val dist = abs(pagePositionProvider() - index).coerceIn(0f, 1f)
                                                    val s = 0.96f + (1f - dist) * 0.12f
                                                    scaleX = s
                                                    scaleY = s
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
}

/**
 * Matching vertical NavigationRail with a smooth sliding capsule indicator for tablets/landscape.
 */
@Composable
private fun HarmoniNavigationRail(
    currentTab: MainTab,
    activeIndexProvider: () -> Int,
    pagePositionProvider: () -> Float,
    isUserDragging: Boolean,
    showLabels: Boolean,
    onSelect: (MainTab) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val config = LocalLiquidGlassConfig.current
    val smooth = !config.liteMode && config.smoothAnimations
    val settledIndex = navDestinations.indexOfFirst { it.tab == currentTab }.coerceAtLeast(0)
    val activeIndex by remember(activeIndexProvider) { derivedStateOf(activeIndexProvider) }
    val selectedIndex = if (smooth) activeIndex else settledIndex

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
    val density = LocalDensity.current
    val itemHeightPx = with(density) { itemHeight.toPx() }
    val stepHeightPx = with(density) { (itemHeight + 4.dp).toPx() }
    val totalRailHeight = itemHeight * navDestinations.size + 4.dp * (navDestinations.size - 1)
    var railTapPulse by remember { mutableIntStateOf(0) }
    var railTapTarget by remember { mutableIntStateOf(settledIndex) }

    LaunchedEffect(settledIndex) {
        railTapTarget = settledIndex
    }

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
            if (config.liteMode) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = selectedIndex * stepHeightPx
                        }
                        .fillMaxWidth()
                        .height(itemHeight)
                        .background(indicatorColor, RoundedCornerShape(18.dp))
                        .border(0.8.dp, cs.primary.copy(alpha = if (config.isDark) 0.45f else 0.26f), RoundedCornerShape(18.dp))
                )
            } else {
                com.example.ui.theme.LiquidWaterGlassVerticalPill(
                    pagePositionProvider = pagePositionProvider,
                    stepHeightPx = stepHeightPx,
                    itemHeightPx = itemHeightPx,
                    targetIndex = railTapTarget,
                    tapPulse = railTapPulse,
                    isDark = config.isDark,
                    primaryColor = cs.primary,
                    secondaryColor = cs.secondary,
                    smooth = smooth,
                    isUserDragging = isUserDragging,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(totalRailHeight)
                )
            }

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
                                onClick = {
                                    if (index != settledIndex || !selected) {
                                        railTapTarget = index
                                        railTapPulse++
                                        onSelect(dest.tab)
                                    }
                                }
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
    pagerState: PagerState,
    tabs: List<MainTab>,
    viewModel: HarmoniViewModel,
    keepAlivePages: Int,
    isLandscape: Boolean,
    moduleColumns: Int,
    swipeEnabled: Boolean,
    contentPadding: PaddingValues
) {
    // Low snap threshold (22%), crisp spring, and multi-page flick distance so rapid swipes feel instantaneous
    val snapAnimationSpec = remember { spring<Float>(dampingRatio = 0.92f, stiffness = 680f) }
    val flingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(2),
        snapPositionalThreshold = 0.22f,
        snapAnimationSpec = snapAnimationSpec
    )

    // Bounded HorizontalPager with progressively warmed tabs and hardware RenderNode page isolation
    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = keepAlivePages,
        flingBehavior = flingBehavior,
        userScrollEnabled = swipeEnabled,
        key = { page -> tabs[page].name },
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_horizontal_pager")
    ) { page ->
        val tab = tabs[page]
        val isTabVisibleProvider = remember(pagerState, page) {
            {
                !pagerState.isScrollInProgress && pagerState.settledPage == page
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { }
        ) {
            when (tab) {
                MainTab.HOME -> HomeScreen(
                    viewModel = viewModel,
                    contentPadding = contentPadding,
                    isLandscape = isLandscape,
                    moduleColumns = moduleColumns,
                    isTabVisibleProvider = isTabVisibleProvider
                )
                MainTab.IBADAH -> IbadahScreen(viewModel, contentPadding, isLandscape)
                MainTab.CALENDAR -> CalendarScreen(
                    viewModel = viewModel,
                    contentPadding = contentPadding,
                    isLandscape = isLandscape,
                    isTabVisibleProvider = isTabVisibleProvider
                )
                MainTab.PRODUCTIVITY -> ProductivityScreen(viewModel, contentPadding, isLandscape)
                MainTab.FINANCE -> FinanceScreen(viewModel, contentPadding, isLandscape)
                MainTab.TOOLS -> ToolsScreen(viewModel, contentPadding, isLandscape)
            }
        }
    }
}
