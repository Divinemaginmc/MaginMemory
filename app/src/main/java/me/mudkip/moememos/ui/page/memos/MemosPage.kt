package me.mudkip.moememos.ui.page.memos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.window.core.layout.WindowSizeClass
import me.mudkip.moememos.R
import me.mudkip.moememos.ext.string
import me.mudkip.moememos.ui.page.common.LocalRootNavController
import me.mudkip.moememos.ui.page.common.RouteName

private enum class MainTab(val labelRes: Int) {
    TIMELINE(R.string.timeline),
    CALENDAR(R.string.calendar),
    LIBRARY(R.string.library)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemosPage() {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val expanded = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    val rootNavController = LocalRootNavController.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = MainTab.entries
    var showTimeDial by remember { mutableStateOf(false) }
    var jumpToDateMs by remember { mutableStateOf<Long?>(null) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val onSelectTab: (Int) -> Unit = { selectedTab = it }

    if (showTimeDial) {
        TimeDialSheet(
            onDismiss = { showTimeDial = false },
            onJump = { ms ->
                jumpToDateMs = ms
                selectedTab = 0
                showTimeDial = false
            }
        )
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (expanded) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationRailItem(
                        selected = selectedTab == index,
                        onClick = { onSelectTab(index) },
                        icon = { Icon(tabIcon(tab), contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f).nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when (tabs[selectedTab]) {
                                MainTab.TIMELINE -> R.string.app_name.string
                                MainTab.CALENDAR -> R.string.calendar.string
                                MainTab.LIBRARY -> R.string.library.string
                            },
                            style = if (tabs[selectedTab] == MainTab.TIMELINE) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        if (tabs[selectedTab] == MainTab.TIMELINE) {
                            androidx.compose.material3.IconButton(onClick = { showTimeDial = true }) {
                                Icon(Icons.Outlined.Schedule, contentDescription = stringResource(R.string.time_dial))
                            }
                        }
                        androidx.compose.material3.IconButton(onClick = { rootNavController.navigate(RouteName.SEARCH) }) {
                            Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.search))
                        }
                        androidx.compose.material3.IconButton(onClick = { rootNavController.navigate(RouteName.SETTINGS) }) {
                            Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings))
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { rootNavController.navigate(RouteName.INPUT) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.new_memo)) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            bottomBar = {
                if (!expanded) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        tabs.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { onSelectTab(index) },
                                icon = { Icon(tabIcon(tab), contentDescription = stringResource(tab.labelRes)) },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (tabs[selectedTab]) {
                    MainTab.TIMELINE -> TimelineHomeTab(
                        contentPadding = innerPadding,
                        jumpToDateMs = jumpToDateMs,
                        onJumpConsumed = { jumpToDateMs = null }
                    )
                    MainTab.CALENDAR -> CalendarTab(
                        contentPadding = innerPadding,
                        onOpenMemo = { id -> rootNavController.navigate("${RouteName.MEMO_DETAIL}?memoId=${android.net.Uri.encode(id)}") }
                    )
                    MainTab.LIBRARY -> LibraryTab(
                        contentPadding = innerPadding,
                        onOpenMemo = { id -> rootNavController.navigate("${RouteName.MEMO_DETAIL}?memoId=${android.net.Uri.encode(id)}") },
                        onOpenTag = { tag -> rootNavController.navigate("${RouteName.TAG}/${java.net.URLEncoder.encode(tag, "UTF-8")}") },
                        onOpenArchived = { rootNavController.navigate(RouteName.ARCHIVED) },
                        onOpenResources = { rootNavController.navigate(RouteName.RESOURCE) },
                        onOpenExplore = { rootNavController.navigate(RouteName.EXPLORE) }
                    )
                }
            }
        }
    }
}

@Composable
private fun tabIcon(tab: MainTab) = when (tab) {
    MainTab.TIMELINE -> Icons.Outlined.AutoStories
    MainTab.CALENDAR -> Icons.Outlined.CalendarMonth
    MainTab.LIBRARY -> Icons.Outlined.CollectionsBookmark
}
