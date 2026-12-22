package com.example.features.productivity

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.HarmoniViewModel
import com.example.core.data.AgendaItem
import com.example.core.data.JournalEntry
import com.example.core.data.NoteItem
import com.example.core.data.TaskItem
import com.example.core.utils.Formatters
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.HarmoniTabTransition
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSegmentedTabs
import com.example.ui.theme.WarningAmber

@Composable
fun ProductivityScreen(
    viewModel: HarmoniViewModel,
    contentPadding: PaddingValues,
    isLandscape: Boolean = false
) {
    val subTab by viewModel.productivitySubTab.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var showAddDialog by remember { mutableStateOf(false) }
    val tabs = remember { listOf("Agenda", "Tugas", "Catatan", "Jurnal", "Aktivitas", "Kebiasaan", "Heatmap") }

    Box(modifier = Modifier.fillMaxSize()) {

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
                        text = "Produktivitas",
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                        maxLines = 1
                    )
                    LiquidGlassSegmentedTabs(
                        tabs = tabs,
                        selectedIndex = subTab,
                        onSelect = { viewModel.setProductivitySubTab(it) },
                        tagPrefix = "prod_tab",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    text = "Produktivitas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(10.dp))
                LiquidGlassSegmentedTabs(
                    tabs = tabs,
                    selectedIndex = subTab,
                    onSelect = { viewModel.setProductivitySubTab(it) },
                    tagPrefix = "prod_tab"
                )
                Spacer(Modifier.height(12.dp))
            }
            HarmoniTabTransition(
                targetIndex = subTab,
                label = "prod_content",
                modifier = Modifier.weight(1f)
            ) { index ->
                when (index) {
                    0 -> AgendaTab(viewModel, contentPadding.calculateBottomPadding())
                    1 -> TasksTab(viewModel, contentPadding.calculateBottomPadding())
                    2 -> NotesTab(viewModel, contentPadding.calculateBottomPadding())
                    3 -> JournalTab(viewModel, contentPadding.calculateBottomPadding())
                    4 -> ActivityTrackerTab(viewModel, contentPadding.calculateBottomPadding())
                    5 -> HabitStreakTab(
                        viewModel = viewModel,
                        bottomPadding = contentPadding.calculateBottomPadding(),
                        onOpenAddDialog = { showAddDialog = true }
                    )
                    else -> MonthlyHeatmapTab(
                        viewModel = viewModel,
                        bottomPadding = contentPadding.calculateBottomPadding(),
                        onOpenHabits = { viewModel.setProductivitySubTab(5) },
                        onOpenActivities = { viewModel.setProductivitySubTab(4) }
                    )
                }
            }
        }

        if (subTab != 4 && subTab != 6) {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = cs.primary,
                contentColor = cs.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = contentPadding.calculateBottomPadding() + 16.dp
                    )
                    .testTag("prod_fab_add")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah item baru")
            }
        }
    }

    if (showAddDialog) {
        when (subTab) {
            0 -> AddAgendaDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    viewModel.saveAgenda(it)
                    showAddDialog = false
                }
            )
            1 -> AddTaskDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    viewModel.saveTask(it)
                    showAddDialog = false
                }
            )
            2 -> AddNoteDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    viewModel.saveNote(it)
                    showAddDialog = false
                }
            )
            3 -> AddJournalDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    viewModel.saveJournal(it)
                    showAddDialog = false
                }
            )
            5 -> AddEditHabitDialog(
                onDismiss = { showAddDialog = false },
                onSave = {
                    viewModel.saveHabit(it)
                    showAddDialog = false
                }
            )
            else -> Unit
        }
    }
}

@Composable
private fun AgendaTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val context = LocalContext.current
    val items by viewModel.agenda.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var selectedCategory by remember { mutableStateOf("Semua") }
    val categories = remember { listOf("Semua", "WO", "Umum", "Kerja", "Ibadah", "Pribadi") }

    val filteredItems = remember(items, selectedCategory) {
        if (selectedCategory == "Semua") items
        else items.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1) },
                        modifier = Modifier.testTag("agenda_filter_${cat.lowercase()}")
                    )
                }
            }
        }

        if (selectedCategory == "Semua" || selectedCategory == "WO") {
            item {
                HomeWorkoutSection(
                    onScheduleToAgenda = { agendaItem ->
                        viewModel.saveAgenda(agendaItem)
                        Toast.makeText(
                            context,
                            "${agendaItem.title} ditambahkan ke Agenda (WO)",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    initiallyExpanded = selectedCategory == "WO"
                )
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.EventNote,
                    title = if (selectedCategory == "Semua") "Belum ada agenda harian" else "Belum ada agenda $selectedCategory",
                    subtitle = if (selectedCategory == "WO") {
                        "Pilih paket atau gerakan Workout Rumahan di atas, atau ketuk tombol +."
                    } else {
                        "Ketuk tombol + untuk menjadwalkan kegiatan lengkap dengan pengingat notifikasi offline."
                    }
                )
            }
        }
        items(filteredItems, key = { it.id }) { item ->
            val catColor = if (item.category.equals("WO", ignoreCase = true)) WarningAmber else cs.secondary
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = { viewModel.toggleAgendaDone(item) }) {
                        Icon(
                            if (item.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Tandai selesai",
                            tint = if (item.isDone) IncomeEmerald else cs.onSurfaceVariant
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = cs.onSurface
                        )
                        if (item.description.isNotBlank()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            LiquidGlassBadge(text = "${Formatters.compactDate(item.dateMillis)} • ${item.timeLabel}", color = cs.primary)
                            LiquidGlassBadge(text = item.category, color = catColor)
                            if (item.reminderEnabled) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = "Pengingat aktif", tint = WarningAmber, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    IconButton(onClick = { viewModel.deleteAgenda(item) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus agenda", tint = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun TasksTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var filter by remember { mutableIntStateOf(0) } // 0 Semua, 1 Aktif, 2 Selesai

    val completedCount = remember(tasks) { tasks.count { it.isCompleted } }
    val progress = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size.toFloat()

    val filtered = remember(tasks, filter) {
        when (filter) {
            1 -> tasks.filter { !it.isCompleted }
            2 -> tasks.filter { it.isCompleted }
            else -> tasks
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Progres Tugas Harian", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    Text("$completedCount/${tasks.size}", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    strokeCap = StrokeCap.Round,
                    color = IncomeEmerald,
                    trackColor = cs.primary.copy(alpha = 0.14f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                FilterChip(selected = filter == 0, onClick = { filter = 0 }, label = { Text("Semua") })
                FilterChip(selected = filter == 1, onClick = { filter = 1 }, label = { Text("Aktif") })
                FilterChip(selected = filter == 2, onClick = { filter = 2 }, label = { Text("Selesai") })
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Daftar tugas kosong",
                    subtitle = "Tambahkan prioritas harian Anda dengan tombol + di kanan bawah."
                )
            }
        }

        items(filtered, key = { it.id }) { task ->
            val pColor = when (task.priority) {
                "Tinggi" -> ExpenseRose
                "Rendah" -> IncomeEmerald
                else -> WarningAmber
            }
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Checkbox(checked = task.isCompleted, onCheckedChange = { viewModel.toggleTaskDone(task) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = cs.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            LiquidGlassBadge(text = task.priority, color = pColor)
                            Text(task.dueDateLabel, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { viewModel.deleteTask(task) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus tugas", tint = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    var search by remember { mutableStateOf("") }
    val tagColors = listOf(Color(0xFF0D9488), Color(0xFF0284C7), Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF6366F1))

    val filtered = remember(notes, search) {
        if (search.isBlank()) notes
        else notes.filter { it.title.contains(search, true) || it.content.contains(search, true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari catatan...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (filtered.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.EditNote,
                    title = "Belum ada catatan",
                    subtitle = "Simpan ide, daftar belanja, atau memo penting Anda secara offline."
                )
            }
        }
        items(filtered, key = { it.id }) { note ->
            val accent = tagColors[note.colorTag.coerceIn(0, tagColors.lastIndex)]
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), tintColor = accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = note.title.ifBlank { "Catatan" },
                        style = MaterialTheme.typography.titleMedium,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.togglePinNote(note) }) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "Sematkan",
                            tint = if (note.isPinned) accent else cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.deleteNote(note) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus catatan", tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                }
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurface.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${Formatters.compactDate(note.updatedAt)} • ${note.content.trim().split(Regex("\\s+")).count { it.isNotEmpty() }} kata",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun JournalTab(viewModel: HarmoniViewModel, bottomPadding: Dp) {
    val entries by viewModel.journals.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (entries.isEmpty()) {
            item {
                EmptyGlassState(
                    icon = Icons.Rounded.Book,
                    title = "Jurnal harian Anda masih kosong",
                    subtitle = "Catat perasaan, refleksi, dan hal yang Anda syukuri hari ini secara privat di perangkat Anda."
                )
            }
        }
        items(entries, key = { it.id }) { entry ->
            val moodColor = when (entry.mood) {
                "Senang" -> IncomeEmerald
                "Bersyukur" -> cs.primary
                "Lelah" -> WarningAmber
                "Sedih" -> ExpenseRose
                else -> cs.secondary
            }
            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                        Text(Formatters.compactDate(entry.dateMillis), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                    LiquidGlassBadge(text = entry.mood, color = moodColor)
                    IconButton(onClick = { viewModel.deleteJournal(entry) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus jurnal", tint = cs.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(entry.content, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface.copy(alpha = 0.9f))
                if (entry.gratitude.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(cs.primary.copy(alpha = 0.1f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Syukur hari ini: ${entry.gratitude}",
                            style = MaterialTheme.typography.labelMedium,
                            color = cs.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyGlassState(icon: ImageVector, title: String, subtitle: String) {
    val cs = MaterialTheme.colorScheme
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 28.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(28.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AddAgendaDialog(onDismiss: () -> Unit, onSave: (AgendaItem) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("09:00") }
    var category by remember { mutableStateOf("Umum") }
    var reminder by remember { mutableStateOf(true) }
    val cats = listOf("Umum", "WO", "Kerja", "Ibadah", "Pribadi")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agenda Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul agenda") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("agenda_title_input"))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Catatan (opsional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Jam (HH:mm)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c, maxLines = 1) },
                            modifier = Modifier.testTag("agenda_cat_${c.lowercase()}")
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Aktifkan Notifikasi", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(AgendaItem(title = title.trim(), description = desc.trim(), dateMillis = System.currentTimeMillis(), timeLabel = time.ifBlank { "09:00" }, category = category, reminderEnabled = reminder))
                    }
                },
                modifier = Modifier.testTag("agenda_save_btn")
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onSave: (TaskItem) -> Unit) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Sedang") }
    var due by remember { mutableStateOf("Hari ini") }
    var reminder by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tugas Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama tugas") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("task_title_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Tinggi", "Sedang", "Rendah").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Tenggat (cth: Hari ini, Besok)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Ingatkan 1 jam lagi", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) onSave(TaskItem(title = title.trim(), priority = priority, dueDateLabel = due.ifBlank { "Hari ini" }, reminderEnabled = reminder))
                },
                modifier = Modifier.testTag("task_save_btn")
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddNoteDialog(onDismiss: () -> Unit, onSave: (NoteItem) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var colorTag by remember { mutableIntStateOf(0) }
    val colors = listOf(Color(0xFF0D9488), Color(0xFF0284C7), Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF6366F1))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catatan Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Isi catatan") }, minLines = 3, maxLines = 6, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEachIndexed { idx, col ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(col.copy(alpha = if (colorTag == idx) 1f else 0.35f))
                                .clickable { colorTag = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() || content.isNotBlank()) {
                    onSave(NoteItem(title = title.trim(), content = content.trim(), colorTag = colorTag))
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddJournalDialog(onDismiss: () -> Unit, onSave: (JournalEntry) -> Unit) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var gratitude by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Tenang") }
    val moods = listOf("Senang", "Tenang", "Bersyukur", "Lelah", "Sedih")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tulis Jurnal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul refleksi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Ceritakan harimu...") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = gratitude, onValueChange = { gratitude = it }, label = { Text("Hal yang disyukuri (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    moods.take(3).forEach { m ->
                        FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    moods.drop(3).forEach { m ->
                        FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text(m) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() || content.isNotBlank()) {
                    onSave(JournalEntry(title = title.ifBlank { "Refleksi Harian" }, content = content.trim(), gratitude = gratitude.trim(), mood = mood))
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
