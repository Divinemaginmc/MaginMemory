package me.mudkip.moememos.ui.component

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skydoves.sandwich.suspendOnSuccess
import kotlinx.coroutines.launch
import me.mudkip.moememos.R
import me.mudkip.moememos.data.local.entity.MemoEntity
import me.mudkip.moememos.data.local.entity.ResourceEntity
import me.mudkip.moememos.data.model.Account
import me.mudkip.moememos.data.model.MemoEditGesture
import me.mudkip.moememos.ext.icon
import me.mudkip.moememos.ext.navigateToMemoEditor
import me.mudkip.moememos.ext.string
import me.mudkip.moememos.ext.titleResource
import me.mudkip.moememos.ui.page.common.LocalRootNavController
import me.mudkip.moememos.ui.theme.TimelessGold
import me.mudkip.moememos.viewmodel.LocalMemos
import me.mudkip.moememos.viewmodel.LocalUserState
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MemosCard(
    memo: MemoEntity,
    onClick: (MemoEntity) -> Unit,
    editGesture: MemoEditGesture = MemoEditGesture.NONE,
    previewMode: Boolean = false,
    showSyncStatus: Boolean = false,
    onTagClick: ((String) -> Unit)? = null
) {
    val memosViewModel = LocalMemos.current
    val rootNavController = LocalRootNavController.current
    val scope = rememberCoroutineScope()

    val cardModifier = Modifier
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .fillMaxWidth()
        .combinedClickable(
            onClick = {
                if (editGesture == MemoEditGesture.SINGLE) {
                    rootNavController.navigateToMemoEditor(memo.identifier)
                } else {
                    onClick(memo)
                }
            },
            onLongClick = if (editGesture == MemoEditGesture.LONG) {
                { rootNavController.navigateToMemoEditor(memo.identifier) }
            } else null,
            onDoubleClick = if (editGesture == MemoEditGesture.DOUBLE) {
                { rootNavController.navigateToMemoEditor(memo.identifier) }
            } else null
        )

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (memo.pinned) TimelessGold.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(bottom = 14.dp)) {
            Row(
                modifier = Modifier
                    .padding(start = 18.dp, end = 6.dp, top = 10.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dateText = remember(memo.date) {
                    val local = memo.date.atZone(ZoneId.systemDefault())
                    local.format(DateTimeFormatter.ofPattern("MMM d, yyyy · HH:mm", Locale.getDefault()))
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (showSyncStatus && memo.needsSync) {
                    Icon(
                        imageVector = Icons.Outlined.CloudOff,
                        contentDescription = R.string.memo_sync_pending.string,
                        modifier = Modifier.padding(start = 8.dp).size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                if (memo.pinned) {
                    Icon(
                        imageVector = Icons.Outlined.Bookmark,
                        contentDescription = R.string.pin.string,
                        modifier = Modifier.padding(start = 8.dp).size(16.dp),
                        tint = TimelessGold
                    )
                }
                if (LocalUserState.current.currentUser?.defaultVisibility != memo.visibility) {
                    Icon(
                        memo.visibility.icon,
                        contentDescription = stringResource(memo.visibility.titleResource),
                        modifier = Modifier.padding(start = 8.dp).size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                MemosCardActionButton(memo)
            }

            MemoContent(
                memo = memo,
                previewMode = previewMode,
                checkboxChange = { checked, startOffset, endOffset ->
                    scope.launch {
                        var text = memo.content.substring(startOffset, endOffset)
                        text = if (checked) {
                            text.replace("[ ]", "[x]")
                        } else {
                            text.replace("[x]", "[ ]")
                        }
                        memosViewModel.editMemo(
                            memo.identifier,
                            memo.content.replaceRange(startOffset, endOffset, text),
                            memo.resources,
                            memo.visibility
                        )
                    }
                },
                onViewMore = { onClick(memo) },
                onTagClick = onTagClick
            )
        }
    }
}

@Composable
fun MemoPhotoGrid(
    images: List<ResourceEntity>,
    memoContent: String,
    modifier: Modifier = Modifier,
    onOpen: (Int) -> Unit,
) {
    if (images.isEmpty()) return
    val shape = RoundedCornerShape(16.dp)
    when (images.size) {
        1 -> {
            Box(modifier = modifier.padding(vertical = 6.dp).clip(shape)) {
                MemoImage(
                    url = images[0].localUri ?: images[0].uri,
                    modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                    resourceIdentifier = images[0].identifier,
                    onClick = { onOpen(0) }
                )
            }
        }
        2 -> {
            Row(
                modifier = modifier.padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                images.take(2).forEachIndexed { index, res ->
                    MemoImage(
                        url = res.localUri ?: res.uri,
                        modifier = Modifier.weight(1f).aspectRatio(4f / 5f).clip(shape),
                        resourceIdentifier = res.identifier,
                        onClick = { onOpen(index) }
                    )
                }
            }
        }
        3 -> {
            Row(
                modifier = modifier.padding(vertical = 6.dp).height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MemoImage(
                    url = images[0].localUri ?: images[0].uri,
                    modifier = Modifier.weight(1.3f).fillMaxSize().clip(shape),
                    resourceIdentifier = images[0].identifier,
                    onClick = { onOpen(0) }
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MemoImage(
                        url = images[1].localUri ?: images[1].uri,
                        modifier = Modifier.weight(1f).fillMaxWidth().clip(shape),
                        resourceIdentifier = images[1].identifier,
                        onClick = { onOpen(1) }
                    )
                    MemoImage(
                        url = images[2].localUri ?: images[2].uri,
                        modifier = Modifier.weight(1f).fillMaxWidth().clip(shape),
                        resourceIdentifier = images[2].identifier,
                        onClick = { onOpen(2) }
                    )
                }
            }
        }
        else -> {
            Column(
                modifier = modifier.padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    images.take(2).forEachIndexed { index, res ->
                        MemoImage(
                            url = res.localUri ?: res.uri,
                            modifier = Modifier.weight(1f).aspectRatio(1f).clip(shape),
                            resourceIdentifier = res.identifier,
                            onClick = { onOpen(index) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MemoImage(
                        url = images[2].localUri ?: images[2].uri,
                        modifier = Modifier.weight(1f).aspectRatio(1f).clip(shape),
                        resourceIdentifier = images[2].identifier,
                        onClick = { onOpen(2) }
                    )
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(shape)) {
                        if (images.size > 3) {
                            MemoImage(
                                url = images[3].localUri ?: images[3].uri,
                                modifier = Modifier.fillMaxSize(),
                                resourceIdentifier = images[3].identifier,
                                onClick = { onOpen(3) }
                            )
                            if (images.size > 4) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.42f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${images.size - 4}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.surface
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

@Composable
fun MemosCardActionButton(
    memo: MemoEntity,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(ClipboardManager::class.java)
    val memosViewModel = LocalMemos.current
    val userStateViewModel = LocalUserState.current
    val currentAccount by userStateViewModel.currentAccount.collectAsStateWithLifecycle()
    val rootNavController = LocalRootNavController.current
    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val memoLabel = stringResource(R.string.memo)

    Box {
        ActionIconButton(label = stringResource(R.string.more_options), onClick = { menuExpanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            if (memo.pinned) {
                DropdownMenuItem(
                    text = { Text(R.string.unpin.string) },
                    onClick = {
                        scope.launch {
                            memosViewModel.updateMemoPinned(memo.identifier, false).suspendOnSuccess {
                                menuExpanded = false
                            }
                        }
                    },
                    leadingIcon = { Icon(Icons.Outlined.Bookmark, contentDescription = null) })
            } else {
                DropdownMenuItem(
                    text = { Text(R.string.pin.string) },
                    onClick = {
                        scope.launch {
                            memosViewModel.updateMemoPinned(memo.identifier, true).suspendOnSuccess {
                                menuExpanded = false
                            }
                        }
                    },
                    leadingIcon = { Icon(Icons.Outlined.PushPin, contentDescription = null) })
            }
            DropdownMenuItem(
                text = { Text(R.string.edit.string) },
                onClick = { rootNavController.navigateToMemoEditor(memo.identifier) },
                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) })
            DropdownMenuItem(
                text = { Text(R.string.share.string) },
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, memo.content)
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, null)
                    context.startActivity(shareIntent)
                },
                leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) })
            DropdownMenuItem(
                text = { Text(R.string.copy.string) },
                onClick = {
                    clipboardManager?.setPrimaryClip(ClipData.newPlainText(memoLabel, memo.content))
                    menuExpanded = false
                },
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) })
            if (currentAccount !is Account.Local) {
                DropdownMenuItem(
                    text = { Text(R.string.copy_link.string) },
                    onClick = {
                        memosViewModel.host.value?.let { host ->
                            val memoUrl = "$host/${memo.remoteId ?: memo.identifier}"
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, memoUrl)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                        }
                    },
                    leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) })
            }
            DropdownMenuItem(
                text = { Text(R.string.archive.string) },
                onClick = {
                    scope.launch {
                        memosViewModel.archiveMemo(memo.identifier).suspendOnSuccess {
                            menuExpanded = false
                        }
                    }
                },
                colors = MenuDefaults.itemColors(
                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                leadingIcon = { Icon(Icons.Outlined.Archive, contentDescription = null) })
            DropdownMenuItem(
                text = { Text(R.string.delete.string) },
                onClick = {
                    showDeleteDialog = true
                    menuExpanded = false
                },
                colors = MenuDefaults.itemColors(
                    textColor = MaterialTheme.colorScheme.error,
                    leadingIconColor = MaterialTheme.colorScheme.error,
                ),
                leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) })
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(R.string.delete_this_memo.string) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            memosViewModel.deleteMemo(memo.identifier).suspendOnSuccess {
                                showDeleteDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) { Text(R.string.confirm.string) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(R.string.cancel.string) }
            }
        )
    }
}
