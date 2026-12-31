package com.local.filemanager.ui.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.CategoryStats
import com.local.filemanager.data.HomeStats
import com.local.filemanager.data.IconStyle
import com.local.filemanager.data.MediaKind
import com.local.filemanager.data.StorageInfo
import com.local.filemanager.data.formatSize
import com.local.filemanager.ui.icons.AppsIcon
import com.local.filemanager.ui.icons.AudioIcon
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.CloudIcon
import com.local.filemanager.ui.icons.DocumentsIcon
import com.local.filemanager.ui.icons.DownloadIcon
import com.local.filemanager.ui.icons.FolderRowIcon
import com.local.filemanager.ui.icons.ImagesIcon
import com.local.filemanager.ui.icons.MenuGlyph
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.NetworkAccessIcon
import com.local.filemanager.ui.icons.NewFilesIcon
import com.local.filemanager.ui.icons.RecycleBinIcon
import com.local.filemanager.ui.icons.RemoteStorageIcon
import com.local.filemanager.ui.icons.StorageAnalysisIcon
import com.local.filemanager.ui.icons.StorageIcon
import com.local.filemanager.ui.icons.VideoIcon
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder
import com.local.filemanager.ui.theme.LocalFmPalette
import com.local.filemanager.ui.theme.LocalFolderColor
import com.local.filemanager.ui.theme.LocalIconStyle
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmWarnBody
import com.local.filemanager.ui.theme.FmWarnCardBg
import com.local.filemanager.ui.theme.FmWarnCardBorder
import com.local.filemanager.ui.theme.FmWarnTitle
import kotlinx.coroutines.launch
import java.io.File

enum class HomeCategory {
  InternalStorage,
  Downloads,
  StorageAnalysis,
  Images,
  Audio,
  Video,
  Documents,
  Apps,
  NewFiles,
  RecycleBin,
  Cloud,
  RemoteStorage,
  Network,
}

@StringRes
internal fun labelRes(category: HomeCategory): Int = when (category) {
  HomeCategory.InternalStorage -> R.string.cat_internal_storage
  HomeCategory.Downloads -> R.string.cat_downloads
  HomeCategory.StorageAnalysis -> R.string.cat_storage_analysis
  HomeCategory.Images -> R.string.cat_images
  HomeCategory.Audio -> R.string.cat_audio
  HomeCategory.Video -> R.string.cat_video
  HomeCategory.Documents -> R.string.cat_documents
  HomeCategory.Apps -> R.string.cat_apps
  HomeCategory.NewFiles -> R.string.cat_new_files
  HomeCategory.RecycleBin -> R.string.cat_recycle_bin
  HomeCategory.Cloud -> R.string.cat_cloud
  HomeCategory.RemoteStorage -> R.string.cat_remote_storage
  HomeCategory.Network -> R.string.cat_network
}

@Composable
fun HomeScreen(
  onOpenFolder: (String?) -> Unit,
  onOpenAnalysis: () -> Unit,
  onOpenMedia: (MediaKind) -> Unit,
  onOpenNewFiles: () -> Unit = {},
  onOpenRecycleBin: () -> Unit = {},
  onOpenCloud: () -> Unit = {},
  onOpenSettings: () -> Unit,
  viewModel: HomeViewModel,
  bookmarks: List<String> = emptyList(),
  onOpenBookmark: (String) -> Unit = {},
  onRemoveBookmark: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val stats by viewModel.stats.collectAsStateWithLifecycle()
  val hasAccess by viewModel.hasAccess.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

  val legacyPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { viewModel.refresh() }

  fun requestAccess() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      try {
        context.startActivity(
          Intent(
            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
            Uri.parse("package:${context.packageName}"),
          )
        )
      } catch (_: Exception) {
        context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
      }
    } else {
      legacyPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }

  HomeContent(
    stats = stats,
    hasAccess = hasAccess,
    snackbarHostState = snackbarHostState,
    bookmarks = bookmarks,
    onOpenBookmark = onOpenBookmark,
    onRemoveBookmark = onRemoveBookmark,
    modifier = modifier,
    onRefresh = { viewModel.refresh() },
    onOpenSettings = onOpenSettings,
    onGrantAccess = { requestAccess() },
    onTileClick = { category ->
      when (category) {
        HomeCategory.InternalStorage -> if (hasAccess) onOpenFolder(null) else requestAccess()
        HomeCategory.Downloads ->
          if (hasAccess) {
            onOpenFolder(Environment.getExternalStorageDirectory().resolve(Environment.DIRECTORY_DOWNLOADS).absolutePath)
          } else {
            requestAccess()
          }
        HomeCategory.Documents ->
          if (hasAccess) {
            onOpenFolder(Environment.getExternalStorageDirectory().resolve(Environment.DIRECTORY_DOCUMENTS).absolutePath)
          } else {
            requestAccess()
          }
        HomeCategory.StorageAnalysis -> if (hasAccess) onOpenAnalysis() else requestAccess()
        HomeCategory.Images -> if (hasAccess) onOpenMedia(MediaKind.Image) else requestAccess()
        HomeCategory.Audio -> if (hasAccess) onOpenMedia(MediaKind.Audio) else requestAccess()
        HomeCategory.Video -> if (hasAccess) onOpenMedia(MediaKind.Video) else requestAccess()
        HomeCategory.NewFiles -> if (hasAccess) onOpenNewFiles() else requestAccess()
        HomeCategory.RecycleBin -> if (hasAccess) onOpenRecycleBin() else requestAccess()
        HomeCategory.Cloud -> onOpenCloud()
        else -> scope.launch {
          val label = context.getString(labelRes(category))
          snackbarHostState.showSnackbar(context.getString(R.string.coming_soon, label))
        }
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeContent(
  stats: HomeStats,
  hasAccess: Boolean,
  snackbarHostState: SnackbarHostState,
  onTileClick: (HomeCategory) -> Unit,
  onGrantAccess: () -> Unit,
  onRefresh: () -> Unit,
  onOpenSettings: () -> Unit,
  bookmarks: List<String> = emptyList(),
  onOpenBookmark: (String) -> Unit = {},
  onRemoveBookmark: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Desktop(stats, hasAccess, snackbarHostState, onTileClick, onGrantAccess,
      onRefresh, onOpenSettings, bookmarks, onOpenBookmark, onRemoveBookmark)
    return
  }
  var menuExpanded by remember { mutableStateOf(false) }

  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.app_name),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          )
        },
        navigationIcon = {
          IconButton(onClick = onOpenSettings) {
            MenuGlyph()
          }
        },
        actions = {
          IconButton(onClick = { menuExpanded = true }) {
            MoreGlyph()
          }
          DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.settings)) },
              onClick = {
                menuExpanded = false
                onOpenSettings()
              },
            )
            DropdownMenuItem(
              text = { Text(stringResource(R.string.refresh)) },
              onClick = {
                menuExpanded = false
                onRefresh()
              },
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = FmAppBar,
          titleContentColor = FmAppBarContent,
          navigationIconContentColor = FmAppBarContent,
          actionIconContentColor = FmAppBarContent,
        ),
      )
    },
  ) { innerPadding ->
    LazyVerticalGrid(
      columns = GridCells.Fixed(3),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (!hasAccess) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          PermissionCard(onGrantAccess = onGrantAccess)
        }
      }
      if (bookmarks.isNotEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "bookmarks") {
          BookmarksRow(
            bookmarks = bookmarks,
            onOpenBookmark = onOpenBookmark,
            onRemoveBookmark = onRemoveBookmark,
          )
        }
      }
      items(HomeCategory.entries.toList(), key = { it.name }) { category ->
        CategoryTile(
          label = stringResource(labelRes(category)),
          stat = statTextFor(category, stats),
          icon = { CategoryIcon(category, recycleBinHasItems = stats.recycleBin.count > 0) },
          onClick = { onTileClick(category) },
        )
      }
    }
  }
}

@Composable
private fun BookmarksRow(
  bookmarks: List<String>,
  onOpenBookmark: (String) -> Unit,
  onRemoveBookmark: (String) -> Unit,
) {
  Column {
    Text(
      text = stringResource(R.string.bookmarks).uppercase(),
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.8.sp,
      color = FmTextSecondary,
      modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      lazyRowItems(bookmarks, key = { it }) { path ->
        BookmarkCard(
          path = path,
          onClick = { onOpenBookmark(path) },
          onRemove = { onRemoveBookmark(path) },
        )
      }
    }
  }
}

@Composable
private fun BookmarkCard(
  path: String,
  onClick: () -> Unit,
  onRemove: () -> Unit,
) {
  val rootPath = remember { Environment.getExternalStorageDirectory().absolutePath }
  val displayName = File(path).name.ifEmpty { stringResource(R.string.internal_storage) }
  val relativePath = path.removePrefix(rootPath).ifEmpty { "/" }
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(3.dp),
    color = FmCardBg,
    border = BorderStroke(1.dp, FmTileBorder),
  ) {
    Row(
      modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 5.dp, bottom = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (LocalIconStyle.current == IconStyle.MaterialYou) {
        val customFolder = LocalFolderColor.current
        val colors = if (customFolder != null) {
          customFolder.copy(alpha = 0.22f) to customFolder
        } else {
          materialYouTileColors()
        }
        Box(
          modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.first),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_my_folder),
            contentDescription = null,
            tint = colors.second,
            modifier = Modifier.size(16.dp),
          )
        }
      } else {
        FolderRowIcon(modifier = Modifier.size(26.dp))
      }
      Spacer(Modifier.width(6.dp))
      Column(modifier = Modifier.widthIn(max = 190.dp)) {
        Text(
          text = displayName,
          fontSize = 13.5.sp,
          color = FmTextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = relativePath,
          fontSize = 11.sp,
          color = FmTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onRemove, modifier = Modifier.size(30.dp)) {
        CloseGlyph(modifier = Modifier.size(15.dp), tint = FmTextSecondary)
      }
    }
  }
}

@Composable
private fun statTextFor(category: HomeCategory, stats: HomeStats): String? = when (category) {
  HomeCategory.InternalStorage ->
    stringResource(R.string.storage_usage, formatSize(stats.storage.usedBytes), formatSize(stats.storage.totalBytes))
  HomeCategory.Downloads -> formatSize(stats.downloads.sizeBytes)
  HomeCategory.StorageAnalysis -> stringResource(R.string.storage_used_percent, stats.storage.usedPercent)
  HomeCategory.Images -> sizeWithCount(stats.images)
  HomeCategory.Audio -> sizeWithCount(stats.audio)
  HomeCategory.Video -> sizeWithCount(stats.video)
  HomeCategory.Documents -> sizeWithCount(stats.documents)
  HomeCategory.Apps -> sizeWithCount(stats.apps)
  HomeCategory.NewFiles -> sizeWithCount(stats.newFiles)
  HomeCategory.RecycleBin -> formatSize(stats.recycleBin.sizeBytes)
  HomeCategory.Cloud, HomeCategory.RemoteStorage, HomeCategory.Network -> null
}

@Composable
private fun sizeWithCount(stats: CategoryStats): String =
  stringResource(R.string.size_with_count, formatSize(stats.sizeBytes), stats.count)

@Composable
private fun materialYouTileColors(): Pair<Color, Color> {
  val context = LocalContext.current
  val isDark = LocalFmPalette.current.isDark
  return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val scheme = if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    scheme.secondaryContainer to scheme.onSecondaryContainer
  } else {
    FmTeal.copy(alpha = if (isDark) 0.24f else 0.16f) to FmTeal
  }
}

@Composable
private fun CategoryIcon(category: HomeCategory, recycleBinHasItems: Boolean = false) {
  if (LocalIconStyle.current == IconStyle.MaterialYou) {
    val iconRes = when (category) {
      HomeCategory.InternalStorage -> R.drawable.ic_my_storage
      HomeCategory.Downloads -> R.drawable.ic_my_downloads
      HomeCategory.StorageAnalysis -> R.drawable.ic_my_analysis
      HomeCategory.Images -> R.drawable.ic_my_images
      HomeCategory.Audio -> R.drawable.ic_my_audio
      HomeCategory.Video -> R.drawable.ic_my_video
      HomeCategory.Documents -> R.drawable.ic_my_documents
      HomeCategory.Apps -> R.drawable.ic_my_apps
      HomeCategory.NewFiles -> R.drawable.ic_my_new_files
      HomeCategory.RecycleBin -> R.drawable.ic_my_recycle_bin
      HomeCategory.Cloud -> R.drawable.ic_my_cloud
      HomeCategory.RemoteStorage -> R.drawable.ic_my_remote
      HomeCategory.Network -> R.drawable.ic_my_network
    }
    val (containerColor, iconTint) = materialYouTileColors()
    Box(
      modifier = Modifier
        .size(64.dp)
        .padding(4.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(containerColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(30.dp),
      )
    }
    return
  }
  when (category) {
    HomeCategory.InternalStorage -> StorageIcon()
    HomeCategory.Downloads -> DownloadIcon()
    HomeCategory.StorageAnalysis -> StorageAnalysisIcon()
    HomeCategory.Images -> ImagesIcon()
    HomeCategory.Audio -> AudioIcon()
    HomeCategory.Video -> VideoIcon()
    HomeCategory.Documents -> DocumentsIcon()
    HomeCategory.Apps -> AppsIcon()
    HomeCategory.NewFiles -> NewFilesIcon()
    HomeCategory.RecycleBin -> RecycleBinIcon(hasItems = recycleBinHasItems)
    HomeCategory.Cloud -> CloudIcon()
    HomeCategory.RemoteStorage -> RemoteStorageIcon()
    HomeCategory.Network -> NetworkAccessIcon()
  }
}

@Composable
private fun CategoryTile(
  label: String,
  stat: String?,
  icon: @Composable () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .height(148.dp),
    shape = RoundedCornerShape(3.dp),
    color = FmCardBg,
    border = BorderStroke(1.dp, FmTileBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      icon()
      Spacer(Modifier.height(4.dp))
      Text(
        text = label,
        fontSize = if (label.length > 12) 11.5.sp else 14.sp,
        color = FmTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (stat != null) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = stat,
          fontSize = 11.sp,
          lineHeight = 13.sp,
          color = FmTextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun PermissionCard(onGrantAccess: () -> Unit, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = FmWarnCardBg,
    shape = RoundedCornerShape(4.dp),
    border = BorderStroke(1.dp, FmWarnCardBorder),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.permission_title),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = FmWarnTitle,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.permission_body),
          fontSize = 12.sp,
          lineHeight = 16.sp,
          color = FmWarnBody,
        )
      }
      Spacer(Modifier.width(4.dp))
      TextButton(onClick = onGrantAccess) {
        Text(stringResource(R.string.permission_grant), fontSize = 13.sp)
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun HomeScreenPreview() {
  FileManagerTheme {
    HomeContent(
      stats = HomeStats(
        storage = StorageInfo(
          usedBytes = 2_684_354_560L,
          totalBytes = 34_359_738_368L,
          freeBytes = 31_675_383_808L,
        ),
        images = CategoryStats(2_726_297L, 6),
        audio = CategoryStats(14_469_939L, 3),
        video = CategoryStats(13_736_345L, 1),
        documents = CategoryStats(0L, 0),
        downloads = CategoryStats(0L, 0),
        apps = CategoryStats(1_717_986_918L, 19),
        newFiles = CategoryStats(1_887_436L, 5),
      ),
      hasAccess = true,
      snackbarHostState = remember { SnackbarHostState() },
      bookmarks = listOf("/storage/emulated/0/Download", "/storage/emulated/0/DCIM/Camera"),
      onOpenBookmark = {},
      onRemoveBookmark = {},
      onTileClick = {},
      onGrantAccess = {},
      onRefresh = {},
      onOpenSettings = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun HomeScreenDarkPreview() {
  FileManagerTheme(darkTheme = true) {
    HomeContent(
      stats = HomeStats(
        storage = StorageInfo(
          usedBytes = 2_684_354_560L,
          totalBytes = 34_359_738_368L,
          freeBytes = 31_675_383_808L,
        ),
        images = CategoryStats(2_726_297L, 6),
        audio = CategoryStats(14_469_939L, 3),
        video = CategoryStats(13_736_345L, 1),
        documents = CategoryStats(0L, 0),
        downloads = CategoryStats(0L, 0),
        apps = CategoryStats(1_717_986_918L, 19),
        newFiles = CategoryStats(1_887_436L, 5),
      ),
      hasAccess = true,
      snackbarHostState = remember { SnackbarHostState() },
      onTileClick = {},
      onGrantAccess = {},
      onRefresh = {},
      onOpenSettings = {},
    )
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660)
@Composable
fun HomeScreenNoPermissionPreview() {
  FileManagerTheme {
    HomeContent(
      stats = HomeStats(storage = StorageInfo(0L, 0L, 0L)),
      hasAccess = false,
      snackbarHostState = remember { SnackbarHostState() },
      onTileClick = {},
      onGrantAccess = {},
      onRefresh = {},
      onOpenSettings = {},
    )
  }
}
