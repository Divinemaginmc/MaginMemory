package me.mudkip.moememos.ui.page.memos

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.mudkip.moememos.R
import me.mudkip.moememos.data.local.entity.MemoEntity
import me.mudkip.moememos.data.model.Account
import me.mudkip.moememos.ui.component.MemoImage
import me.mudkip.moememos.ui.theme.TimelessGold
import me.mudkip.moememos.viewmodel.LocalMemos
import me.mudkip.moememos.viewmodel.LocalUserState
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TimelineHomeTab(
    contentPadding: PaddingValues,
    jumpToDateMs: Long? = null,
    onJumpConsumed: () -> Unit = {},
) {
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    TimelineList(
        contentPadding = contentPadding,
        lazyListState = listState,
        scrollToDateEpochMs = jumpToDateMs,
    )
    LaunchedEffect(jumpToDateMs) {
        if (jumpToDateMs != null) {
            kotlinx.coroutines.delay(400)
            onJumpConsumed()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeDialSheet(
    onDismiss: () -> Unit,
    onJump: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val datePickerState = rememberDatePickerState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                text = stringResource(R.string.time_dial),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.jump_to_date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            DatePicker(
                state = datePickerState,
                showModeToggle = true,
                title = null,
                headline = null
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) onJump(selected)
                    else onDismiss()
                }) { Text(stringResource(R.string.apply)) }
            }
        }
    }
}

@Composable
fun CalendarTab(
    contentPadding: PaddingValues,
    onOpenMemo: (String) -> Unit,
) {
    val memosViewModel = LocalMemos.current
    val zone = remember { ZoneId.systemDefault() }
    var month by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    val currentMonth = remember(month) { YearMonth.parse(month) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val selected = remember(selectedDate) { LocalDate.parse(selectedDate) }

    val memosByDate = remember(memosViewModel.memos.toList()) {
        memosViewModel.memos.groupBy { it.date.atZone(zone).toLocalDate() }
    }
    val daysWithMemos = remember(memosByDate, currentMonth) {
        memosByDate.keys.filter { YearMonth.from(it) == currentMonth }.toSet()
    }
    val selectedMemos = memosByDate[selected].orEmpty().sortedByDescending { it.date }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 120.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    val count = daysWithMemos.size
                    Text(
                        text = "${memosByDate.keys.count { YearMonth.from(it) == currentMonth }.let { d -> memosByDate.filterKeys { YearMonth.from(it) == currentMonth }.values.sumOf { it.size } }} memories",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { month = currentMonth.minusMonths(1).toString() }) { Text("‹") }
                TextButton(onClick = {
                    month = YearMonth.now().toString()
                    selectedDate = LocalDate.now().toString()
                }) { Text(stringResource(R.string.today)) }
                TextButton(onClick = { month = currentMonth.plusMonths(1).toString() }) { Text("›") }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    val daysOfWeek = listOf(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
                    )
                    Row(modifier = Modifier.fillMaxWidth()) {
                        daysOfWeek.forEach { dow ->
                            Text(
                                text = dow.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val first = currentMonth.atDay(1)
                    val offset = (first.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
                    val totalDays = currentMonth.lengthOfMonth()
                    val cells = (0 until offset).map { null } + (1..totalDays).map { it } + List((7 - ((offset + totalDays) % 7)) % 7) { null }
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                val date = day?.let { currentMonth.atDay(it) }
                                val isSelected = date == selected
                                val hasMemos = date != null && date in daysWithMemos
                                val isToday = date == LocalDate.now()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(3.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                else -> androidx.compose.ui.graphics.Color.Transparent
                                            }
                                        )
                                        .clickable(enabled = date != null) {
                                            if (date != null) selectedDate = date.toString()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (date != null) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    isToday -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (hasMemos) TimelessGold else androidx.compose.ui.graphics.Color.Transparent)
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

        item {
            Text(
                text = selected.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (selectedMemos.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.no_memories_for_day),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 20.dp)
                )
            }
        } else {
            items(selectedMemos, key = { it.identifier }) { memo ->
                CalendarMemoRow(memo = memo, zone = zone, onClick = { onOpenMemo(memo.identifier) })
            }
        }
    }
}

@Composable
private fun CalendarMemoRow(memo: MemoEntity, zone: ZoneId, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            val time = memo.date.atZone(zone).toLocalTime()
            Text(
                text = time.format(DateTimeFormatter.ofPattern("HH:mm")),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(52.dp).padding(top = 2.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = memo.content.lineSequence().firstOrNull { it.isNotBlank() }?.take(120) ?: stringResource(R.string.untitled_memory),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                val imageCount = memo.resources.count { it.mimeType?.startsWith("image/") == true }
                if (imageCount > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$imageCount photograph${if (imageCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun LibraryTab(
    contentPadding: PaddingValues,
    onOpenMemo: (String) -> Unit,
    onOpenTag: (String) -> Unit,
    onOpenArchived: () -> Unit,
    onOpenResources: () -> Unit,
    onOpenExplore: () -> Unit,
) {
    val memosViewModel = LocalMemos.current
    val userStateViewModel = LocalUserState.current
    val currentAccount by userStateViewModel.currentAccount.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        memosViewModel.loadTags()
    }
    val photos = remember(memosViewModel.memos.toList()) {
        memosViewModel.memos.flatMap { memo ->
            memo.resources.filter { it.mimeType?.startsWith("image/") == true }.map { memo to it }
        }.take(12)
    }
    val bookmarked = remember(memosViewModel.memos.toList()) { memosViewModel.memos.filter { it.pinned }.take(5) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 120.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Your keepsakes",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LibraryStatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.total_memories),
                    value = memosViewModel.memos.size.toString(),
                    icon = Icons.Outlined.AutoStories
                )
                LibraryStatCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.favorites),
                    value = memosViewModel.memos.count { it.pinned }.toString(),
                    icon = Icons.Outlined.BookmarkBorder
                )
            }
        }

        item {
            LibrarySectionHeader(title = stringResource(R.string.photographs), action = stringResource(R.string.open), onAction = onOpenResources)
        }
        if (photos.isEmpty()) {
            item { LibraryEmptyLine(stringResource(R.string.empty_photos_message)) }
        } else {
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    userScrollEnabled = false
                ) {
                    items(photos.take(8)) { (memo, resource) ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenMemo(memo.identifier) }
                        ) {
                            MemoImage(
                                url = resource.localUri ?: resource.uri,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        item {
            LibrarySectionHeader(title = stringResource(R.string.pinned_memories), action = null, onAction = null)
        }
        if (bookmarked.isEmpty()) {
            item { LibraryEmptyLine(stringResource(R.string.empty_favorites_message)) }
        } else {
            items(bookmarked, key = { "bm_${it.identifier}" }) { memo ->
                LibraryMemoRow(memo = memo, onClick = { onOpenMemo(memo.identifier) })
            }
        }

        item {
            LibrarySectionHeader(title = stringResource(R.string.tags), action = null, onAction = null)
        }
        if (memosViewModel.tags.isEmpty()) {
            item { LibraryEmptyLine("Tags you add to memories will appear here.") }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    memosViewModel.tags.toList().take(20).forEach { tag ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenTag(tag) }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Tag, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(tag, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item {
            LibrarySectionHeader(title = stringResource(R.string.archived), action = stringResource(R.string.open), onAction = onOpenArchived)
        }
        item {
            LibraryActionRow(
                title = stringResource(R.string.archived),
                subtitle = stringResource(R.string.empty_archive_message),
                icon = Icons.Outlined.Archive,
                onClick = onOpenArchived
            )
        }

        if (currentAccount !is Account.Local) {
            item {
                LibraryActionRow(
                    title = stringResource(R.string.explore),
                    subtitle = "Discover public memories from your server.",
                    icon = Icons.Outlined.Explore,
                    onClick = onOpenExplore
                )
            }
        }

        item {
            LibraryActionRow(
                title = stringResource(R.string.resources),
                subtitle = "Browse all attachments and photographs.",
                icon = Icons.Outlined.Photo,
                onClick = onOpenResources
            )
        }
    }
}

@Composable
private fun LibrarySectionHeader(title: String, action: String?, onAction: (() -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
private fun LibraryStatCard(modifier: Modifier = Modifier, label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LibraryMemoRow(memo: MemoEntity, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = memo.content.lineSequence().firstOrNull { it.isNotBlank() }?.take(80) ?: stringResource(R.string.untitled_memory),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = memo.date.atZone(ZoneId.systemDefault()).toLocalDate().format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun LibraryActionRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun LibraryEmptyLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    )
}
