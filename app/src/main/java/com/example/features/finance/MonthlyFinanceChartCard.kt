package com.example.features.finance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.data.FinanceRecord
import com.example.core.utils.Formatters
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class MonthlyBucket(
    val year: Int,
    val month: Int,
    val shortLabel: String,
    val fullLabel: String,
    val income: Long,
    val expense: Long,
    val count: Int
) {
    val net: Long get() = income - expense
}

private fun formatCompactAxis(value: Long): String {
    val abs = kotlin.math.abs(value)
    val sign = if (value < 0) "-" else ""
    return when {
        abs >= 1_000_000_000L -> {
            val v = abs / 1_000_000_000.0
            "$sign${String.format(Locale.US, if (v >= 10) "%.0f" else "%.1f", v)}M"
        }
        abs >= 1_000_000L -> {
            val v = abs / 1_000_000.0
            "$sign${String.format(Locale.US, if (v >= 10) "%.0f" else "%.1f", v)}jt"
        }
        abs >= 1_000L -> "$sign${abs / 1_000L}rb"
        else -> "$sign$abs"
    }
}

@Composable
fun MonthlyFinanceChartCard(records: List<FinanceRecord>) {
    val cs = MaterialTheme.colorScheme
    var rangeMonths by remember { mutableIntStateOf(6) } // 6 or 12
    var chartMode by remember { mutableIntStateOf(0) } // 0 = Bulanan, 1 = Kategori

    val idLocale = remember { Locale.forLanguageTag("id-ID") }
    val shortFmt = remember { SimpleDateFormat("MMM", idLocale) }
    val fullFmt = remember { SimpleDateFormat("MMMM yyyy", idLocale) }

    val buckets = remember(records, rangeMonths) {
        val now = Calendar.getInstance()
        val start = (now.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MONTH, -(rangeMonths - 1))
        }
        val map = mutableMapOf<Pair<Int, Int>, MutableList<FinanceRecord>>()
        val cal = Calendar.getInstance()
        records.forEach { r ->
            cal.timeInMillis = r.dateMillis
            val key = cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
            map.getOrPut(key) { mutableListOf() }.add(r)
        }
        (0 until rangeMonths).map { offset ->
            val c = (start.clone() as Calendar).apply { add(Calendar.MONTH, offset) }
            val key = c.get(Calendar.YEAR) to c.get(Calendar.MONTH)
            val list = map[key].orEmpty()
            MonthlyBucket(
                year = key.first,
                month = key.second,
                shortLabel = shortFmt.format(c.time).replaceFirstChar { it.uppercase() },
                fullLabel = fullFmt.format(c.time).replaceFirstChar { it.uppercase() },
                income = list.filter { it.isIncome }.sumOf { it.amount },
                expense = list.filter { !it.isIncome }.sumOf { it.amount },
                count = list.size
            )
        }
    }

    var selectedIndex by remember(rangeMonths) { mutableIntStateOf(rangeMonths - 1) }
    val safeSelectedIdx = selectedIndex.coerceIn(0, buckets.lastIndex)
    val selectedBucket = buckets[safeSelectedIdx]

    val maxBarValue = remember(buckets) {
        buckets.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1L) ?: 1L
    }

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 480),
        label = "monthly_chart_anim"
    )

    val topExpenseCategories = remember(records) {
        records.filter { !it.isIncome }
            .groupBy { it.category.ifBlank { "Lainnya" } }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }
    val totalExpenseAll = remember(topExpenseCategories) {
        topExpenseCategories.sumOf { it.value }.coerceAtLeast(1L)
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("finance_monthly_chart_card"),
        padding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.BarChart, contentDescription = null, tint = cs.primary)
                Text(
                    text = "Grafik Keuangan Bulanan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = chartMode == 0,
                    onClick = { chartMode = 0 },
                    label = { Text("Arus Bulanan", maxLines = 1) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                FilterChip(
                    selected = chartMode == 1,
                    onClick = { chartMode = 1 },
                    label = { Text("Kategori", maxLines = 1) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
            if (chartMode == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(6 to "6 Bln", 12 to "12 Bln").forEach { (m, label) ->
                        FilterChip(
                            selected = rangeMonths == m,
                            onClick = { rangeMonths = m },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("finance_chart_range_$m")
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surface.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tambahkan transaksi untuk melihat\ngrafik pemasukan & pengeluaran bulanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            return@LiquidGlassCard
        }

        if (chartMode == 0) {
            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartLegendItem(color = IncomeEmerald, label = "Pemasukan")
                ChartLegendItem(color = ExpenseRose, label = "Pengeluaran")
                ChartLegendItem(color = cs.primary, label = "Saldo Bersih")
            }

            Spacer(Modifier.height(10.dp))

            val gridColor = cs.outlineVariant.copy(alpha = 0.42f)
            val selectHighlight = cs.primary.copy(alpha = 0.12f)
            val netLineColor = cs.primary

            // Interactive Grouped Bar + Net Balance Overlay
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Y-axis labels
                Column(
                    modifier = Modifier
                        .height(152.dp)
                        .padding(end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(formatCompactAxis(maxBarValue), fontFamily = InterFontFamily, fontSize = 9.sp, color = cs.onSurfaceVariant)
                    Text(formatCompactAxis(maxBarValue / 2L), fontFamily = InterFontFamily, fontSize = 9.sp, color = cs.onSurfaceVariant)
                    Text("0", fontFamily = InterFontFamily, fontSize = 9.sp, color = cs.onSurfaceVariant)
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .pointerInput(buckets) {
                            detectTapGestures { offset ->
                                val slotW = size.width.toFloat() / buckets.size.coerceAtLeast(1)
                                val idx = (offset.x / slotW).toInt().coerceIn(0, buckets.lastIndex)
                                selectedIndex = idx
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val topPad = 8.dp.toPx()
                    val bottomPad = 6.dp.toPx()
                    val chartH = (h - topPad - bottomPad).coerceAtLeast(1f)
                    val baseLineY = topPad + chartH
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                    // 3 horizontal dashed gridlines
                    for (i in 0..2) {
                        val y = topPad + chartH * (i / 2f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = if (i == 2) null else dashEffect
                        )
                    }

                    val slotW = w / buckets.size.coerceAtLeast(1)
                    val barW = (slotW * 0.28f).coerceIn(4.dp.toPx(), 16.dp.toPx())
                    val barGap = (slotW * 0.06f).coerceIn(1.5.dp.toPx(), 4.dp.toPx())
                    val netPath = Path()

                    buckets.forEachIndexed { idx, bucket ->
                        val cx = idx * slotW + slotW / 2f
                        if (idx == safeSelectedIdx) {
                            drawRoundRect(
                                color = selectHighlight,
                                topLeft = Offset(idx * slotW + 2.dp.toPx(), 0f),
                                size = Size((slotW - 4.dp.toPx()).coerceAtLeast(2f), h),
                                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                            )
                        }

                        val incH = ((bucket.income.toFloat() / maxBarValue.toFloat()) * chartH * animProgress).coerceAtLeast(
                            if (bucket.income > 0) 3.dp.toPx() else 0f
                        )
                        val expH = ((bucket.expense.toFloat() / maxBarValue.toFloat()) * chartH * animProgress).coerceAtLeast(
                            if (bucket.expense > 0) 3.dp.toPx() else 0f
                        )

                        if (incH > 0f) {
                            drawRoundRect(
                                color = IncomeEmerald,
                                topLeft = Offset(cx - barGap / 2f - barW, baseLineY - incH),
                                size = Size(barW, incH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                        if (expH > 0f) {
                            drawRoundRect(
                                color = ExpenseRose,
                                topLeft = Offset(cx + barGap / 2f, baseLineY - expH),
                                size = Size(barW, expH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }

                        val netRatio = ((bucket.net.coerceAtLeast(0L)).toFloat() / maxBarValue.toFloat()) * animProgress
                        val netY = baseLineY - (netRatio * chartH)
                        if (idx == 0) netPath.moveTo(cx, netY) else netPath.lineTo(cx, netY)
                    }

                    drawPath(
                        path = netPath,
                        color = netLineColor.copy(alpha = 0.78f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    buckets.forEachIndexed { idx, bucket ->
                        val cx = idx * slotW + slotW / 2f
                        val netRatio = ((bucket.net.coerceAtLeast(0L)).toFloat() / maxBarValue.toFloat()) * animProgress
                        val netY = baseLineY - (netRatio * chartH)
                        drawCircle(
                            color = netLineColor,
                            radius = if (idx == safeSelectedIdx) 4.dp.toPx() else 2.5.dp.toPx(),
                            center = Offset(cx, netY)
                        )
                    }
                }
            }

            // Month X-axis labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp, top = 4.dp)
            ) {
                buckets.forEachIndexed { idx, b ->
                    val showLabel = rangeMonths == 6 || idx % 2 == 0 || idx == safeSelectedIdx
                    Text(
                        text = if (showLabel) b.shortLabel else "",
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = if (idx == safeSelectedIdx) FontWeight.Bold else FontWeight.Normal,
                        color = if (idx == safeSelectedIdx) cs.primary else cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.30f))
            Spacer(Modifier.height(8.dp))

            // Selected Month Breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = selectedBucket.fullLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Text(
                        text = "${selectedBucket.count} transaksi • Ketuk batang bulan lain",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Text(
                    text = (if (selectedBucket.net >= 0) "+" else "") + Formatters.rupiah(selectedBucket.net),
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (selectedBucket.net >= 0) IncomeEmerald else ExpenseRose
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Masuk", style = MaterialTheme.typography.labelSmall, color = IncomeEmerald)
                    Text(
                        Formatters.rupiah(selectedBucket.income),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Keluar", style = MaterialTheme.typography.labelSmall, color = ExpenseRose)
                    Text(
                        Formatters.rupiah(selectedBucket.expense),
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            // Top Expense Categories Horizontal Bars
            if (topExpenseCategories.isEmpty()) {
                Text(
                    text = "Belum ada pengeluaran tercatat untuk grafik kategori.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topExpenseCategories.forEachIndexed { idx, (cat, amount) ->
                        val ratio = (amount.toFloat() / totalExpenseAll.toFloat()).coerceIn(0f, 1f)
                        val barColor = when (idx) {
                            0 -> ExpenseRose
                            1 -> Color(0xFFF59E0B)
                            2 -> Color(0xFF6366F1)
                            3 -> Color(0xFF0EA5E9)
                            else -> cs.primary
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$cat (${(ratio * 100).toInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface
                                )
                                Text(
                                    text = Formatters.rupiah(amount),
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio * animProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = barColor,
                                trackColor = barColor.copy(alpha = 0.14f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
