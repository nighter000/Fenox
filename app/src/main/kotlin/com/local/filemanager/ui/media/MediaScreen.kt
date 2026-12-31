package com.local.filemanager.ui.media

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.AnalysisCategory
import com.local.filemanager.data.MediaBucket
import com.local.filemanager.data.MediaItem
import com.local.filemanager.data.MediaKind
import com.local.filemanager.data.MediaViewMode
import com.local.filemanager.data.SettingsStore
import com.local.filemanager.data.ThumbnailLoader
import com.local.filemanager.data.formatDate
import com.local.filemanager.data.formatDuration
import com.local.filemanager.data.formatSize
import com.local.filemanager.playback.AudioTrack
import com.local.filemanager.playback.toAudioTrack
import com.local.filemanager.ui.browser.SortOption
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.CategoryGlyph
import com.local.filemanager.ui.icons.CheckGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.HomeBreadcrumbIcon
import com.local.filemanager.ui.icons.MediaBadge
import com.local.filemanager.ui.icons.MediaBadgeGlyph
import com.local.filemanager.ui.icons.MediaKindGlyph
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.SearchGlyph
import com.local.filemanager.ui.icons.SortGlyph
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmMediaBg
import com.local.filemanager.ui.theme.FmMediaBar
import com.local.filemanager.ui.theme.FmMediaCrumb
import com.local.filemanager.ui.theme.FmMediaCrumbText
import com.local.filemanager.ui.theme.FmMediaDivider
import com.local.filemanager.ui.theme.FmMediaLabel
import com.local.filemanager.ui.theme.FmMediaSubLabel
import com.local.filemanager.ui.theme.FmSearchHint
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextSecondary
import java.util.Locale

@Composable
fun MediaScreen(
  viewModel: MediaViewModel,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  onPlayVideo: (uri: String, title: String) -> Unit,
  onPlayAudio: (tracks: List<AudioTrack>, startIndex: Int) -> Unit,
  gridColumns: Int,
  onGridColumnsChange: (Int) -> Unit,
  viewMode: MediaViewMode,
  onViewModeChange: (MediaViewMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }

  BackHandler(enabled = state.selectedBucket != null) { viewModel.closeBucket() }

  MediaContent(
    state = state,
    snackbarHostState = snackbarHostState,
    onBack = {
      if (state.selectedBucket != null) viewModel.closeBucket() else onBack()
    },
    onNavigateHome = onNavigateHome,
    onOpenBucket = { viewModel.openBucket(it) },
    onCloseBucket = { viewModel.closeBucket() },
    onRefresh = { viewModel.refresh() },
    onQueryChange = { viewModel.setQuery(it) },
    onSortChange = { viewModel.setSort(it) },
    gridColumns = gridColumns,
    onGridColumnsChange = onGridColumnsChange,
    viewMode = viewMode,
    onViewModeChange = onViewModeChange,
    onOpenItem = { item ->
      when (state.kind) {
        MediaKind.Image -> openMedia(context, item, state.kind, snackbarHostState)
        MediaKind.Video -> onPlayVideo(item.uri, item.name)
        MediaKind.Audio -> {
          // Queue = the items as currently displayed (sorted / filtered).
          val index = state.items.indexOf(item)
          if (index >= 0) onPlayAudio(state.items.map { it.toAudioTrack() }, index)
        }
      }
    },
    modifier = modifier,
  )
}

private fun openMedia(
  context: Context,
  item: MediaItem,
  kind: MediaKind,
  snackbarHostState: SnackbarHostState,
) {
  val mime = item.mimeType ?: when (kind) {
    MediaKind.Image -> "image/*"
    MediaKind.Audio -> "audio/*"
    MediaKind.Video -> "video/*"
  }
  val intent = Intent(Intent.ACTION_VIEW).apply {
    setDataAndType(Uri.parse(item.uri), mime)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(context, R.string.media_open_failed, Toast.LENGTH_SHORT).show()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MediaContent(
  state: MediaUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onNavigateHome: () -> Unit,
  onOpenBucket: (String) -> Unit,
  onCloseBucket: () -> Unit,
  onRefresh: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
  onOpenItem: (MediaItem) -> Unit,
  gridColumns: Int = SettingsStore.DEFAULT_GRID_COLUMNS,
  onGridColumnsChange: (Int) -> Unit = {},
  viewMode: MediaViewMode = if (state.kind == MediaKind.Audio) MediaViewMode.List else MediaViewMode.Grid,
  onViewModeChange: (MediaViewMode) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Gallery(state, snackbarHostState, onBack, onNavigateHome,
      onOpenBucket, onCloseBucket, onRefresh, onQueryChange, onSortChange, onOpenItem,
      gridColumns, onGridColumnsChange, viewMode, onViewModeChange)
    return
  }
  var searchActive by rememberSaveable { mutableStateOf(false) }
  var sortExpanded by remember { mutableStateOf(false) }
  var moreExpanded by remember { mutableStateOf(false) }

  val inBucket = state.selectedBucket != null
  // The grid column setting is offered on the Videos and Audio categories only.
  val supportsGridSetting = state.kind == MediaKind.Video || state.kind == MediaKind.Audio
  val columns = if (supportsGridSetting) {
    gridColumns.coerceIn(SettingsStore.MIN_GRID_COLUMNS, SettingsStore.MAX_GRID_COLUMNS)
  } else {
    SettingsStore.DEFAULT_GRID_COLUMNS
  }
  val thumbnailSizePx = when (columns) {
    2 -> 480
    3 -> 320
    else -> 240
  }
  val sortOptions = if (inBucket) {
    SortOption.entries.filter { it != SortOption.CountMost && it != SortOption.CountLeast }
  } else {
    SortOption.entries
  }

  Scaffold(
    modifier = modifier,
    containerColor = FmMediaBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      Column {
        TopAppBar(
          title = {
            if (searchActive) {
              BasicTextField(
                value = state.query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = FmAppBarContent, fontSize = 17.sp),
                cursorBrush = SolidColor(FmAppBarContent),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { innerTextField ->
                  Box {
                    if (state.query.isEmpty()) {
                      Text(
                        text = stringResource(R.string.media_search_hint),
                        color = FmSearchHint,
                        fontSize = 16.sp,
                      )
                    }
                    innerTextField()
                  }
                },
              )
            } else {
              Text(
                text = stringResource(mediaTitleRes(state.kind)),
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          },
          navigationIcon = {
            IconButton(onClick = onBack) { BackArrowGlyph() }
          },
          actions = {
            if (searchActive) {
              IconButton(
                onClick = {
                  onQueryChange("")
                  searchActive = false
                },
              ) {
                CloseGlyph(tint = FmAppBarContent)
              }
            } else {
              IconButton(onClick = { searchActive = true }) { SearchGlyph() }
              Box {
                IconButton(onClick = { sortExpanded = true }) { SortGlyph() }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                  sortOptions.forEach { option ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = stringResource(sortLabelRes(option)),
                          fontWeight = if (option == state.sort) FontWeight.SemiBold else FontWeight.Normal,
                        )
                      },
                      onClick = {
                        sortExpanded = false
                        onSortChange(option)
                      },
                    )
                  }
                }
              }
              Box {
                IconButton(onClick = { moreExpanded = true }) { MoreGlyph() }
                DropdownMenu(expanded = moreExpanded, onDismissRequest = { moreExpanded = false }) {
                  Text(
                    text = stringResource(R.string.media_view_section),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = FmTextSecondary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                  listOf(
                    MediaViewMode.Grid to R.string.media_view_grid,
                    MediaViewMode.List to R.string.media_view_list,
                  ).forEach { (mode, labelRes) ->
                    val selected = mode == viewMode
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = stringResource(labelRes),
                          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                          color = if (selected) FmTeal else Color.Unspecified,
                        )
                      },
                      trailingIcon = {
                        if (selected) {
                          CheckGlyph(modifier = Modifier.size(18.dp), tint = FmTeal)
                        }
                      },
                      onClick = {
                        onViewModeChange(mode)
                        moreExpanded = false
                      },
                    )
                  }
                  HorizontalDivider(
                    color = FmMediaDivider,
                    modifier = Modifier.padding(vertical = 4.dp),
                  )
                  if (supportsGridSetting && viewMode == MediaViewMode.Grid) {
                    Text(
                      text = stringResource(R.string.media_grid_section),
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      letterSpacing = 0.8.sp,
                      color = FmTextSecondary,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    for (option in SettingsStore.MIN_GRID_COLUMNS..SettingsStore.MAX_GRID_COLUMNS) {
                      val selected = option == columns
                      DropdownMenuItem(
                        text = {
                          Text(
                            text = stringResource(R.string.media_grid_columns, option),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) FmTeal else Color.Unspecified,
                          )
                        },
                        trailingIcon = {
                          if (selected) {
                            CheckGlyph(modifier = Modifier.size(18.dp), tint = FmTeal)
                          }
                        },
                        onClick = {
                          onGridColumnsChange(option)
                          moreExpanded = false
                        },
                      )
                    }
                    HorizontalDivider(
                      color = FmMediaDivider,
                      modifier = Modifier.padding(vertical = 4.dp),
                    )
                  }
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.refresh)) },
                    onClick = {
                      moreExpanded = false
                      onRefresh()
                    },
                  )
                }
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = FmMediaBar,
            titleContentColor = FmAppBarContent,
            navigationIconContentColor = FmAppBarContent,
            actionIconContentColor = FmAppBarContent,
          ),
        )
        MediaBreadcrumbBar(
          kind = state.kind,
          bucketName = state.selectedBucket?.name,
          onNavigateHome = onNavigateHome,
          onCloseBucket = onCloseBucket,
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(FmMediaBg),
    ) {
      when {
        !state.hasAccess -> CenteredMessage(stringResource(R.string.permission_denied))
        state.loading && state.buckets.isEmpty() && state.selectedBucket == null -> Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = FmTeal, strokeWidth = 3.dp)
        }
        !inBucket -> {
          if (state.buckets.isEmpty()) {
            CenteredMessage(
              if (state.query.isNotBlank()) {
                stringResource(R.string.no_search_results, state.query)
              } else {
                stringResource(emptyRes(state.kind))
              }
            )
          } else if (viewMode == MediaViewMode.List) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
              listItems(state.buckets, key = { it.id }) { bucket ->
                BucketListRow(
                  bucket = bucket,
                  kind = state.kind,
                  onClick = { onOpenBucket(bucket.id) },
                )
                HorizontalDivider(color = FmMediaDivider)
              }
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(columns),
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              items(state.buckets, key = { it.id }) { bucket ->
                BucketCell(
                  bucket = bucket,
                  kind = state.kind,
                  sizePx = thumbnailSizePx,
                  onClick = { onOpenBucket(bucket.id) },
                )
              }
            }
          }
        }
        else -> {
          if (state.items.isEmpty()) {
            CenteredMessage(
              if (state.query.isNotBlank()) {
                stringResource(R.string.no_search_results, state.query)
              } else {
                stringResource(R.string.media_empty_bucket)
              }
            )
          } else if (viewMode == MediaViewMode.List) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
              listItems(state.items, key = { it.id }) { item ->
                MediaItemListRow(
                  item = item,
                  kind = state.kind,
                  onClick = { onOpenItem(item) },
                )
                HorizontalDivider(color = FmMediaDivider)
              }
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(columns),
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              items(state.items, key = { it.id }) { item ->
                MediaItemCell(
                  item = item,
                  kind = state.kind,
                  sizePx = thumbnailSizePx,
                  onClick = { onOpenItem(item) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MediaBreadcrumbBar(
  kind: MediaKind,
  bucketName: String?,
  onNavigateHome: () -> Unit,
  onCloseBucket: () -> Unit,
) {
  Surface(color = FmMediaCrumb) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onNavigateHome, modifier = Modifier.size(38.dp)) {
        HomeBreadcrumbIcon(modifier = Modifier.size(28.dp))
      }
      ChevronRightGlyph(modifier = Modifier.size(14.dp), tint = FmMediaSubLabel)
      Spacer(Modifier.width(6.dp))
      if (bucketName == null) {
        Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
          MediaKindGlyph(kind = kind, modifier = Modifier.size(23.dp))
        }
      } else {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onCloseBucket),
          contentAlignment = Alignment.Center,
        ) {
          MediaKindGlyph(kind = kind, modifier = Modifier.size(22.dp))
        }
        ChevronRightGlyph(modifier = Modifier.size(14.dp), tint = FmMediaSubLabel)
        Spacer(Modifier.width(2.dp))
        Text(
          text = bucketName,
          color = FmMediaCrumbText,
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp),
        )
      }
    }
  }
  HorizontalDivider(color = FmMediaDivider, thickness = 1.dp)
}

@Composable
private fun BucketListRow(bucket: MediaBucket, kind: MediaKind, onClick: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(64.dp)
      .clickable(onClick = onClick),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.size(64.dp)) {
      MediaThumbnail(
        item = bucket.cover,
        kind = kind,
        seed = bucket.id,
        sizePx = 192,
        modifier = Modifier.fillMaxSize(),
      )
      MediaBadgeGlyph(
        badge = badgeFor(kind, bucket.name),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(4.dp)
          .size(20.dp),
      )
    }
    Spacer(Modifier.width(14.dp))
    Text(
      text = bucket.name,
      color = FmMediaLabel,
      fontSize = 16.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = "(${bucket.count})",
      color = FmMediaSubLabel,
      fontSize = 15.sp,
      maxLines = 1,
      modifier = Modifier.padding(end = 14.dp),
    )
  }
}

@Composable
private fun MediaItemListRow(item: MediaItem, kind: MediaKind, onClick: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(56.dp)
        .clip(RoundedCornerShape(2.dp)),
    ) {
      MediaThumbnail(
        item = item,
        kind = kind,
        seed = item.bucketId,
        sizePx = 168,
        modifier = Modifier.fillMaxSize(),
      )
      if ((kind == MediaKind.Video || kind == MediaKind.Audio) && item.durationMs > 0L) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0xB3000000))
            .padding(horizontal = 3.dp, vertical = 1.dp),
        ) {
          Text(
            text = formatDuration(item.durationMs),
            color = Color.White,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
          )
        }
      }
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = item.name,
        color = FmMediaLabel,
        fontSize = 15.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(3.dp))
      val cleanArtist = item.artist?.takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (kind == MediaKind.Audio && cleanArtist != null) {
            "$cleanArtist · ${formatSize(item.sizeBytes)}"
          } else {
            formatSize(item.sizeBytes)
          },
          color = FmMediaSubLabel,
          fontSize = 12.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (item.dateModified > 0L) formatDate(item.dateModified) else "",
          color = FmMediaSubLabel,
          fontSize = 12.5.sp,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun BucketCell(bucket: MediaBucket, kind: MediaKind, sizePx: Int, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(bottom = 8.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(2.dp)),
    ) {
      MediaThumbnail(
        item = bucket.cover,
        kind = kind,
        seed = bucket.id,
        sizePx = sizePx,
        modifier = Modifier.fillMaxSize(),
      )
      MediaBadgeGlyph(
        badge = badgeFor(kind, bucket.name),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(5.dp)
          .size(23.dp),
      )
    }
    Spacer(Modifier.height(4.dp))
    Text(
      text = stringResource(R.string.media_bucket_title, bucket.name, bucket.count),
      color = FmMediaLabel,
      fontSize = 13.5.sp,
      lineHeight = 17.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
  }
}

@Composable
private fun MediaItemCell(item: MediaItem, kind: MediaKind, sizePx: Int, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(bottom = 8.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(2.dp)),
    ) {
      MediaThumbnail(
        item = item,
        kind = kind,
        seed = item.bucketId,
        sizePx = sizePx,
        modifier = Modifier.fillMaxSize(),
      )
      if ((kind == MediaKind.Video || kind == MediaKind.Audio) && item.durationMs > 0L) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Color(0xB3000000))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        ) {
          Text(
            text = formatDuration(item.durationMs),
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
          )
        }
      }
    }
    Spacer(Modifier.height(4.dp))
    Text(
      text = item.name,
      color = FmMediaLabel,
      fontSize = 13.5.sp,
      lineHeight = 17.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
  }
}

@Composable
internal fun MediaThumbnail(
  item: MediaItem,
  kind: MediaKind,
  seed: String,
  sizePx: Int,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val inspection = LocalInspectionMode.current
  val uri = item.thumbnailUri
  val key = uri?.let { ThumbnailLoader.cacheKey(it, sizePx) }
  var bitmap by remember(key) {
    mutableStateOf(if (key != null) ThumbnailLoader.cached(key) else null)
  }
  LaunchedEffect(key, inspection) {
    // Previews (layoutlib) have no media decoders, so keep the placeholder there.
    if (!inspection && bitmap == null && uri != null) {
      bitmap = ThumbnailLoader.load(context, uri, sizePx)
    }
  }

  Box(
    modifier = modifier.background(placeholderBrush(kind, seed)),
    contentAlignment = Alignment.Center,
  ) {
    val bmp: ImageBitmap? = bitmap
    if (bmp != null) {
      Image(
        bitmap = bmp,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(modifier = Modifier.size(44.dp)) {
        CategoryGlyph(
          category = when (kind) {
            MediaKind.Image -> AnalysisCategory.Images
            MediaKind.Audio -> AnalysisCategory.Audio
            MediaKind.Video -> AnalysisCategory.Videos
          },
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@Composable
private fun CenteredMessage(text: String) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = text, fontSize = 15.sp, color = FmMediaSubLabel)
  }
}

private fun placeholderBrush(kind: MediaKind, seed: String): Brush {
  val palettes = when (kind) {
    MediaKind.Audio -> listOf(
      listOf(Color(0xFF2F6F7E), Color(0xFF17363F)),
      listOf(Color(0xFF5B4B8A), Color(0xFF2B2347)),
      listOf(Color(0xFF7A5A34), Color(0xFF3B2A17)),
      listOf(Color(0xFF3E7A55), Color(0xFF1C3A29)),
      listOf(Color(0xFF7A3E5E), Color(0xFF3B1C2D)),
    )
    else -> listOf(
      listOf(Color(0xFF3C4A63), Color(0xFF1D2533)),
      listOf(Color(0xFF3A5550), Color(0xFF1A2A27)),
      listOf(Color(0xFF5A4733), Color(0xFF2C2218)),
      listOf(Color(0xFF4A3A60), Color(0xFF221A2E)),
      listOf(Color(0xFF2F4B5F), Color(0xFF152430)),
    )
  }
  val index = (seed.hashCode() and 0x7FFFFFFF) % palettes.size
  return Brush.linearGradient(palettes[index])
}

private fun badgeFor(kind: MediaKind, bucketName: String): MediaBadge {
  val n = bucketName.lowercase(Locale.ROOT)
  return when {
    n.contains("whatsapp") || n.contains("telegram") || n.contains("messenger") || n.contains("chat") -> MediaBadge.Chat
    n.contains("snaptube") || n.contains("snap") -> MediaBadge.Play
    n.contains("camera") || n.contains("dcim") || n.contains("screen") || n.contains("recorder") || n.contains("screenshot") -> MediaBadge.Camera
    else -> MediaBadge.Folder
  }
}

@StringRes
private fun mediaTitleRes(kind: MediaKind): Int = when (kind) {
  MediaKind.Image -> R.string.media_title_images
  MediaKind.Audio -> R.string.media_title_audio
  MediaKind.Video -> R.string.media_title_videos
}

@StringRes
private fun emptyRes(kind: MediaKind): Int = when (kind) {
  MediaKind.Image -> R.string.media_no_images
  MediaKind.Audio -> R.string.media_no_audio
  MediaKind.Video -> R.string.media_no_videos
}

private fun sortLabelRes(option: SortOption): Int = when (option) {
  SortOption.NameAsc -> R.string.sort_name_asc
  SortOption.NameDesc -> R.string.sort_name_desc
  SortOption.DateNewest -> R.string.sort_date_newest
  SortOption.DateOldest -> R.string.sort_date_oldest
  SortOption.SizeLargest -> R.string.sort_size_largest
  SortOption.SizeSmallest -> R.string.sort_size_smallest
  SortOption.CountMost -> R.string.sort_count_most
  SortOption.CountLeast -> R.string.sort_count_least
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

private fun fakeBucket(id: String, name: String, count: Int, kind: MediaKind, baseTime: Long): MediaBucket {
  val mime = when (kind) {
    MediaKind.Image -> "image/jpeg"
    MediaKind.Audio -> "audio/mpeg"
    MediaKind.Video -> "video/mp4"
  }
  val items = List(count) { i ->
    MediaItem(
      id = (id.hashCode().toLong() and 0xFFFFFF) * 100 + i,
      uri = "content://preview/$id/$i",
      name = "$name ${i + 1}.${when (kind) {
        MediaKind.Image -> "jpg"
        MediaKind.Audio -> "mp3"
        MediaKind.Video -> "mp4"
      }}",
      path = null,
      bucketId = id,
      bucketName = name,
      sizeBytes = 1_500_000L + i * 230_000L,
      dateModified = baseTime - i * 86_400_000L,
      durationMs = if (kind == MediaKind.Image) 0L else (45_000L + i * 37_000L),
      mimeType = mime,
      albumArtUri = null,
    )
  }
  return MediaBucket(id = id, name = name, items = items)
}

private val previewVideoBuckets = listOf(
  fakeBucket("camera", "Camera", 35, MediaKind.Video, 1_722_528_000_000L),
  fakeBucket("whatsapp", "WhatsApp Video", 12, MediaKind.Video, 1_722_400_000_000L),
  fakeBucket("screen", "ScreenRecorder", 8, MediaKind.Video, 1_722_300_000_000L),
  fakeBucket("snaptube", "SnapTube Video", 6, MediaKind.Video, 1_722_200_000_000L),
  fakeBucket("doidegaba", "Doi Degeaba", 14, MediaKind.Video, 1_722_100_000_000L),
  fakeBucket("video", "Video", 1, MediaKind.Video, 1_722_000_000_000L),
  fakeBucket("downloads", "Downloads", 4, MediaKind.Video, 1_721_900_000_000L),
  fakeBucket("movies", "Movies", 3, MediaKind.Video, 1_721_800_000_000L),
  fakeBucket("instagram", "Instagram", 5, MediaKind.Video, 1_721_700_000_000L),
)

private val previewVideoItems = previewVideoBuckets.first().items

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaVideosPreview() {
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Video,
        loading = false,
        buckets = previewVideoBuckets,
        sort = SortOption.CountMost,
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
    )
  }
}

/** Same Videos bucket page with the grid setting set to 2 columns. */
@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaVideosTwoColumnPreview() {
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Video,
        loading = false,
        buckets = previewVideoBuckets,
        sort = SortOption.CountMost,
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
      gridColumns = 2,
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaVideoItemsPreview() {
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Video,
        loading = false,
        buckets = previewVideoBuckets,
        selectedBucket = previewVideoBuckets.first(),
        items = previewVideoItems,
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaImagesPreview() {
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Image,
        loading = false,
        buckets = listOf(
          fakeBucket("camera", "Camera", 412, MediaKind.Image, 1_722_528_000_000L),
          fakeBucket("screenshots", "Screenshots", 96, MediaKind.Image, 1_722_400_000_000L),
          fakeBucket("whatsapp", "WhatsApp Images", 57, MediaKind.Image, 1_722_300_000_000L),
          fakeBucket("telegram", "Telegram", 31, MediaKind.Image, 1_722_200_000_000L),
          fakeBucket("pictures", "Pictures", 18, MediaKind.Image, 1_722_100_000_000L),
          fakeBucket("downloads", "Downloads", 9, MediaKind.Image, 1_722_000_000_000L),
        ),
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
    )
  }
}

private val previewAudioBuckets = listOf(
  fakeBucket("music", "Music", 12, MediaKind.Audio, 1_722_528_000_000L),
  fakeBucket("whatsapp", "WhatsApp Audio", 9, MediaKind.Audio, 1_722_400_000_000L),
  fakeBucket("recordings", "Recordings", 7, MediaKind.Audio, 1_722_300_000_000L),
  fakeBucket("ringtones", "Ringtones", 6, MediaKind.Audio, 1_722_200_000_000L),
  fakeBucket("notifications", "Notifications", 5, MediaKind.Audio, 1_722_100_000_000L),
  fakeBucket("alarms", "Alarms", 4, MediaKind.Audio, 1_722_000_000_000L),
)

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaAudioPreview() {
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Audio,
        loading = false,
        buckets = previewAudioBuckets,
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
    )
  }
}

/** Audio bucket contents are shown in the same 3-column grid as the other media categories. */
@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun MediaAudioItemsPreview() {
  val bucket = previewAudioBuckets.first()
  FileManagerTheme {
    MediaContent(
      state = MediaUiState(
        kind = MediaKind.Audio,
        loading = false,
        buckets = previewAudioBuckets,
        selectedBucket = bucket,
        items = bucket.items,
      ),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onNavigateHome = {},
      onOpenBucket = {},
      onCloseBucket = {},
      onRefresh = {},
      onQueryChange = {},
      onSortChange = {},
      onOpenItem = {},
    )
  }
}
