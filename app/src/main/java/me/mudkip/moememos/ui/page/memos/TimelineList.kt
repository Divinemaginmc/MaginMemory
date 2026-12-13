package me.mudkip.moememos.ui.page.memos

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import me.mudkip.moememos.R
import me.mudkip.moememos.data.local.entity.MemoEntity
import me.mudkip.moememos.data.model.Account
import me.mudkip.moememos.data.model.MemoEditGesture
import me.mudkip.moememos.ext.settingsDataStore
import me.mudkip.moememos.ext.string
import me.mudkip.moememos.ui.component.MemosCard
import me.mudkip.moememos.ui.page.common.LocalRootNavController
import me.mudkip.moememos.ui.page.common.RouteName
import me.mudkip.moememos.ui.theme.TimelessGold
import me.mudkip.moememos.ui.theme.TimelessThread
import me.mudkip.moememos.ui.util.edgeToEdgeContentPadding
import me.mudkip.moememos.viewmodel.LocalMemos
import me.mudkip.moememos.viewmodel.LocalUserState
import me.mudkip.moememos.viewmodel.ManualSyncResult
import timber.log.Timber
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class TimelineEntry(
    val key: String,
    val type: Type,
    val memo: MemoEntity? = null,
    val monthLabel: String? = null,
    val isFirstInMonth: Boolean = false,
    val isLastInMonth: Boolean = false,
) {
    enum class Type { HEADER, MEMO }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineList(
    contentPadding: PaddingValues,
    lazyListState: LazyListState = rememberLazyListState(),
    additionalBottomPadding: Dp = 96.dp,
    onRefresh: (suspend () -> Unit)? = null,
    onTagClick: ((String) -> Unit)? = null,
    onMemoClick: ((String) -> Unit)? = null,
    scrollToDateEpochMs: Long? = null,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = LocalRootNavController.current
    val viewModel = LocalMemos.current
    val userStateViewModel = LocalUserState.current
    val currentAccount by userStateViewModel.currentAccount.collectAsStateWithLifecycle()
    val settings by context.settingsDataStore.data.collectAsStateWithLifecycle(initialValue = me.mudkip.moememos.data.model.Settings())
    val editGesture = settings.usersList
        .firstOrNull { it.accountKey == settings.currentUser }
        ?.settings
        ?.editGesture
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    var syncAlert by remember { mutableStateOf<TimelineSyncAlert?>(null) }
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }

    val onThisDayMemos = remember(viewModel.memos.toList(), today) {
        viewModel.memos.filter { memo ->
            val local = memo.date.atZone(zone).toLocalDate()
            local.month == today.month && local.dayOfMonth == today.dayOfMonth && local.year < today.year
        }.sortedByDescending { it.date }.take(3)
    }

    val timelineEntries = remember(viewModel.memos.toList()) {
        buildTimelineEntries(viewModel.memos.toList(), zone)
    }

    val listContentPadding = edgeToEdgeContentPadding(contentPadding, additionalBottomPadding)
    var listTopId: String? by rememberSaveable { mutableStateOf(null) }

    LaunchedEffect(scrollToDateEpochMs, timelineEntries) {
        if (scrollToDateEpochMs == null) return@LaunchedEffect
        val targetDate = java.time.Instant.ofEpochMilli(scrollToDateEpochMs).atZone(zone).toLocalDate()
        val index = timelineEntries.indexOfFirst { entry ->
            val memo = entry.memo ?: return@indexOfFirst false
            val d = memo.date.atZone(zone).toLocalDate()
            !d.isAfter(targetDate)
        }
        if (index >= 0) {
            lazyListState.animateScrollToItem((index + if (onThisDayMemos.isNotEmpty()) 1 else 0).coerceAtLeast(0))
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            scope.launch {
                if (onRefresh != null) {
                    onRefresh()
                } else {
                    when (val result = viewModel.refreshMemos()) {
                        ManualSyncResult.Completed -> Unit
                        is ManualSyncResult.Blocked -> syncAlert = TimelineSyncAlert.Blocked(result.message)
                        is ManualSyncResult.RequiresConfirmation -> syncAlert = TimelineSyncAlert.RequiresConfirmation(result.version, result.message)
                        is ManualSyncResult.Failed -> syncAlert = TimelineSyncAlert.Failed(result.message)
                    }
                }
                isRefreshing = false
            }
        },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = lazyListState,
            contentPadding = listContentPadding
        ) {
            if (onThisDayMemos.isNotEmpty()) {
                item(key = "on_this_day") {
                    OnThisDayCard(
                        memos = onThisDayMemos,
                        zone = zone,
                        onMemoClick = { id ->
                            if (onMemoClick != null) onMemoClick(id)
                            else navController.navigate("${RouteName.MEMO_DETAIL}?memoId=${Uri.encode(id)}")
                        }
                    )
                }
            }

            if (timelineEntries.isEmpty()) {
                item(key = "empty") {
                    TimelineEmptyState(onWrite = { navController.navigate(RouteName.INPUT) })
                }
            }

            itemsIndexed(timelineEntries, key = { _, e -> e.key }) { _, entry ->
                when (entry.type) {
                    TimelineEntry.Type.HEADER -> {
                        MonthHeader(label = entry.monthLabel.orEmpty())
                    }
                    TimelineEntry.Type.MEMO -> {
                        val memo = entry.memo ?: return@itemsIndexed
                        TimelineMemoryRow(
                            memo = memo,
                            isFirst = entry.isFirstInMonth,
                            isLast = entry.isLastInMonth,
                            showSyncStatus = currentAccount !is Account.Local,
                            editGesture = editGesture ?: MemoEditGesture.NONE,
                            onClick = { selected ->
                                if (onMemoClick != null) onMemoClick(selected.identifier)
                                else navController.navigate("${RouteName.MEMO_DETAIL}?memoId=${Uri.encode(selected.identifier)}")
                            },
                            onTagClick = onTagClick
                        )
                    }
                }
            }

            item(key = "bottom_space") { Spacer(Modifier.height(24.dp)) }
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { Timber.d(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadMemos()
    }

    LaunchedEffect(timelineEntries.firstOrNull { it.memo != null }?.memo?.identifier) {
        val top = timelineEntries.firstOrNull { it.memo != null }?.memo?.identifier
        if (listTopId != null && top != null && listTopId != top) {
            lazyListState.scrollToItem(0)
        }
        listTopId = top
    }

    when (val alert = syncAlert) {
        null -> Unit
        is TimelineSyncAlert.Blocked -> {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { syncAlert = null },
                title = { Text(R.string.unsupported_memos_version_title.string) },
                text = { Text(alert.message) },
                confirmButton = { TextButton(onClick = { syncAlert = null }) { Text(R.string.close.string) } }
            )
        }
        is TimelineSyncAlert.RequiresConfirmation -> {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { syncAlert = null },
                title = { Text(R.string.unsupported_memos_version_title.string) },
                text = { Text(alert.message) },
                confirmButton = {
                    TextButton(onClick = {
                        syncAlert = null
                        scope.launch {
                            when (val result = viewModel.refreshMemos(alert.version)) {
                                ManualSyncResult.Completed -> Unit
                                is ManualSyncResult.Blocked -> syncAlert = TimelineSyncAlert.Blocked(result.message)
                                is ManualSyncResult.RequiresConfirmation -> syncAlert = TimelineSyncAlert.RequiresConfirmation(result.version, result.message)
                                is ManualSyncResult.Failed -> syncAlert = TimelineSyncAlert.Failed(result.message)
                            }
                        }
                    }) { Text(R.string.still_sync.string) }
                },
                dismissButton = { TextButton(onClick = { syncAlert = null }) { Text(R.string.cancel.string) } }
            )
        }
        is TimelineSyncAlert.Failed -> {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { syncAlert = null },
                title = { Text(R.string.sync_failed.string) },
                text = { Text(alert.message) },
                confirmButton = { TextButton(onClick = { syncAlert = null }) { Text(R.string.close.string) } }
            )
        }
    }
}

private fun buildTimelineEntries(memos: List<MemoEntity>, zone: ZoneId): List<TimelineEntry> {
    val pinned = memos.filter { it.pinned }
    val rest = memos.filter { !it.pinned }
    val ordered = pinned + rest
    val entries = mutableListOf<TimelineEntry>()
    val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())

    // Pinned section
    if (pinned.isNotEmpty()) {
        entries += TimelineEntry(key = "header_pinned", type = TimelineEntry.Type.HEADER, monthLabel = "★ Bookmarked")
        pinned.forEachIndexed { index, memo ->
            entries += TimelineEntry(
                key = "pinned_${memo.identifier}",
                type = TimelineEntry.Type.MEMO,
                memo = memo,
                isFirstInMonth = index == 0,
                isLastInMonth = index == pinned.lastIndex
            )
        }
    }

    var currentMonth: java.time.YearMonth? = null
    val monthGroups = rest.groupBy { java.time.YearMonth.from(it.date.atZone(zone).toLocalDate()) }
    monthGroups.forEach { (month, monthMemos) ->
        currentMonth = month
        val label = month.format(monthFormatter)
        entries += TimelineEntry(key = "header_${month}", type = TimelineEntry.Type.HEADER, monthLabel = label)
        monthMemos.forEachIndexed { index, memo ->
            entries += TimelineEntry(
                key = "memo_${memo.identifier}",
                type = TimelineEntry.Type.MEMO,
                memo = memo,
                isFirstInMonth = index == 0,
                isLastInMonth = index == monthMemos.lastIndex
            )
        }
    }
    return entries
}

@Composable
private fun MonthHeader(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(TimelessThread)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun TimelineMemoryRow(
    memo: MemoEntity,
    isFirst: Boolean,
    isLast: Boolean,
    showSyncStatus: Boolean,
    editGesture: MemoEditGesture,
    onClick: (MemoEntity) -> Unit,
    onTagClick: ((String) -> Unit)?,
) {
    val lineColor = TimelessThread.copy(alpha = 0.45f)
    val nodeColor = if (memo.pinned) TimelessGold else TimelessThread.copy(alpha = 0.75f)
    Row(
        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(IntrinsicSize.Min)
                .padding(top = 0.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // vertical line
            Canvas(modifier = Modifier.width(2.dp).fillMaxHeight()) {
                val top = if (isFirst) 28.dp.toPx() else 0f
                val bottom = if (isLast) 28.dp.toPx() else size.height
                drawLine(
                    color = lineColor,
                    start = Offset(size.width / 2f, top),
                    end = Offset(size.width / 2f, bottom),
                    strokeWidth = 2.dp.toPx()
                )
            }
            // node
            Box(
                modifier = Modifier
                    .padding(top = 22.dp)
                    .size(if (memo.pinned) 12.dp else 10.dp)
                    .clip(CircleShape)
                    .background(nodeColor)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            MemosCard(
                memo = memo,
                onClick = onClick,
                editGesture = editGesture,
                previewMode = true,
                showSyncStatus = showSyncStatus,
                onTagClick = onTagClick
            )
        }
    }
}

@Composable
private fun OnThisDayCard(
    memos: List<MemoEntity>,
    zone: ZoneId,
    onMemoClick: (String) -> Unit,
) {
    val today = remember { LocalDate.now() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.on_this_day),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "A memory from this day is waiting for you.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            memos.forEach { memo ->
                val memoDate = memo.date.atZone(zone).toLocalDate()
                val yearsAgo = (today.year - memoDate.year).coerceAtLeast(1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onMemoClick(memo.identifier) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = if (yearsAgo == 1) stringResource(R.string.years_ago_one) else stringResource(R.string.years_ago, yearsAgo),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(84.dp)
                    )
                    Text(
                        text = memo.content.lineSequence().firstOrNull { it.isNotBlank() }?.take(100) ?: stringResource(R.string.untitled_memory),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineEmptyState(onWrite: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.empty_timeline_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.empty_timeline_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        TextButton(onClick = onWrite) {
            Text(stringResource(R.string.write_first_memory))
        }
    }
}

private sealed class TimelineSyncAlert {
    data class Blocked(val message: String) : TimelineSyncAlert()
    data class RequiresConfirmation(val version: String, val message: String) : TimelineSyncAlert()
    data class Failed(val message: String) : TimelineSyncAlert()
}
