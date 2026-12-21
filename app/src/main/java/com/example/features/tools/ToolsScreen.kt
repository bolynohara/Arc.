package com.example.features.tools

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.LocalLiquidGlassConfig

@Composable
fun ToolsScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues
) {
    val subTab by viewModel.toolsSubTab.collectAsStateWithLifecycle()
    val safeSubTab = subTab.coerceIn(0, 4)
    val cs = MaterialTheme.colorScheme
    val tabs = listOf("Kalkulator", "Konversi", "Alat Teks", "DNS", "Share")

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth >= 560.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = if (isLandscape) 12.dp else 16.dp,
                    end = if (isLandscape) 12.dp else 16.dp,
                    top = contentPadding.calculateTopPadding() + if (isLandscape) 4.dp else 10.dp
                )
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Alat",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    LiquidGlassSegmentedTabs(
                        tabs = tabs,
                        selectedIndex = safeSubTab,
                        onSelect = { viewModel.setToolsSubTab(it) },
                        tagPrefix = "tools_tab",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    text = "Alat Lengkap",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(10.dp))
                LiquidGlassSegmentedTabs(
                    tabs = tabs,
                    selectedIndex = safeSubTab,
                    onSelect = { viewModel.setToolsSubTab(it) },
                    tagPrefix = "tools_tab"
                )
                Spacer(Modifier.height(12.dp))
            }

            if (LocalLiquidGlassConfig.current.liteMode) {
                when (safeSubTab) {
                    0 -> CalculatorTab(viewModel, contentPadding.calculateBottomPadding())
                    1 -> UnitConverterTab(contentPadding.calculateBottomPadding())
                    2 -> TextToolsTab(contentPadding.calculateBottomPadding())
                    3 -> DnsDirectoryTab(contentPadding.calculateBottomPadding())
                    else -> LocalShareTab(contentPadding.calculateBottomPadding())
                }
            } else {
                AnimatedContent(targetState = safeSubTab, label = "tools_content") { index ->
                    when (index) {
                        0 -> CalculatorTab(viewModel, contentPadding.calculateBottomPadding())
                        1 -> UnitConverterTab(contentPadding.calculateBottomPadding())
                        2 -> TextToolsTab(contentPadding.calculateBottomPadding())
                        3 -> DnsDirectoryTab(contentPadding.calculateBottomPadding())
                        else -> LocalShareTab(contentPadding.calculateBottomPadding())
                    }
                }
            }
        }
    }
}
