package me.mudkip.moememos.ui.component

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import me.mudkip.moememos.R
import me.mudkip.moememos.data.model.MemoRepresentable
import me.mudkip.moememos.ext.string
import me.mudkip.moememos.ui.media.MediaViewerActivity
import me.mudkip.moememos.ui.page.common.LocalRootNavController
import me.mudkip.moememos.ui.page.common.RouteName
import me.mudkip.moememos.util.extractPreviewContent
import me.mudkip.moememos.viewmodel.LocalUserState
import java.net.URLEncoder

@Composable
fun MemoContent(
    memo: MemoRepresentable,
    previewMode: Boolean = false,
    checkboxChange: (checked: Boolean, startOffset: Int, endOffset: Int) -> Unit = { _, _, _ -> },
    onViewMore: (() -> Unit)? = null,
    selectable: Boolean = false,
    onTagClick: ((String) -> Unit)? = null
) {
    val rootNavController = LocalRootNavController.current
    val (text, previewed) = remember(memo.content, previewMode) {
        if (previewMode) {
            extractPreviewContent(markdownText = memo.content)
        } else {
            Pair(memo.content, false)
        }
    }
    val handleTagClick = remember(rootNavController, onTagClick) {
        onTagClick ?: { tag ->
            rootNavController.navigate("${RouteName.TAG}/${URLEncoder.encode(tag, "UTF-8")}") {
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Column(
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 4.dp)
    ) {
        if (text.isNotBlank()) {
            Markdown(
                text,
                imageBaseUrl = LocalUserState.current.host,
                checkboxChange = checkboxChange,
                selectable = selectable,
                onTagClick = handleTagClick
            )
        }

        MemoResourceContent(memo)
        memo.location?.let { MemoLocationRow(it) }

        if (previewed && onViewMore != null) {
            Row {
                Text(
                    text = R.string.view_more.string,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge.copy(textDecoration = TextDecoration.Underline),
                    modifier = Modifier.padding(top = 8.dp).clickable(onClick = onViewMore)
                )
            }
        }
    }
}

@Composable
fun MemoResourceContent(memo: MemoRepresentable) {
    val context = LocalContext.current
    val imageList = memo.resources.filter { it.mimeType?.startsWith("image/") == true }
    val imageUrls = remember(imageList) {
        imageList.map { resource -> resource.localUri ?: resource.uri }
    }
    if (imageList.isNotEmpty()) {
        val localImages = imageList.mapNotNull { it as? me.mudkip.moememos.data.local.entity.ResourceEntity }
        if (localImages.size == imageList.size) {
            MemoPhotoGrid(
                images = localImages,
                memoContent = memo.content,
                modifier = Modifier.padding(top = 10.dp),
                onOpen = { index ->
                    context.startActivity(
                        Intent(context, MediaViewerActivity::class.java).apply {
                            putExtra(MediaViewerActivity.EXTRA_IMAGE_URLS, imageUrls.toTypedArray())
                            putExtra(MediaViewerActivity.EXTRA_INITIAL_INDEX, index)
                            putExtra(MediaViewerActivity.EXTRA_CAPTION, memo.content)
                        }
                    )
                }
            )
        } else {
            // fallback for non-entity resources
            MemoPhotoGridFallback(imageUrls = imageUrls, caption = memo.content)
        }
    }
    memo.resources.filterNot { it.mimeType?.startsWith("image/") == true }.forEach { resource ->
        Attachment(resource)
    }
}

@Composable
private fun MemoPhotoGridFallback(imageUrls: List<String>, caption: String) {
    // Simple fallback: show as single column images
    val context = LocalContext.current
    Column(modifier = Modifier.padding(top = 10.dp)) {
        imageUrls.forEachIndexed { index, url ->
            MemoImage(
                url = url,
                modifier = Modifier
                    .padding(vertical = 3.dp)
                    .fillMaxWidth(),
                onClick = {
                    context.startActivity(
                        Intent(context, MediaViewerActivity::class.java).apply {
                            putExtra(MediaViewerActivity.EXTRA_IMAGE_URLS, imageUrls.toTypedArray())
                            putExtra(MediaViewerActivity.EXTRA_INITIAL_INDEX, index)
                            putExtra(MediaViewerActivity.EXTRA_CAPTION, caption)
                        }
                    )
                }
            )
        }
    }
}