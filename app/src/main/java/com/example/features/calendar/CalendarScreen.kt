package com.example.features.calendar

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.HarmoniViewModel
import com.example.features.ibadah.TimeAndHijriCalendarSection

@Composable
fun CalendarScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues
) {
    val cs = MaterialTheme.colorScheme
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Kalender",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = "Hijriah • Masehi • Jawa",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(6.dp))
            } else {
                Text(
                    text = "Kalender",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface
                )
                Text(
                    text = "Hijriah, Masehi & Pasaran Jawa",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            }

            TimeAndHijriCalendarSection(
                viewModel = viewModel,
                bottomPadding = contentPadding.calculateBottomPadding()
            )
        }
    }
}
