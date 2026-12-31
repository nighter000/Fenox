package com.local.filemanager.ui.analysis

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.AnalysisCategory
import com.local.filemanager.data.AnalysisCategoryStat
import com.local.filemanager.data.AnalysisStats
import com.local.filemanager.data.CacheEntry
import com.local.filemanager.data.LargeFile
import com.local.filemanager.data.StorageInfo
import com.local.filemanager.data.formatSize
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.CategoryGlyph
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBarTrack
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder

@Composable
fun AnalysisScreen(
  viewModel: AnalysisViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }

  LaunchedEffect(Unit) {
    viewModel.clearedEvents.collect { freed ->
      snackbarHostState.showSnackbar(context.getString(R.string.analysis_cleared, formatSize(freed)))
    }
  }

  AnalysisContent(
    state = state,
    snackbarHostState = snackbarHostState,
    onBack = onBack,
    onRefresh = { viewModel.refresh() },
    onClearCache = { viewModel.clearCache(it) },
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnalysisContent(
  state: AnalysisUiState,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onRefresh: () -> Unit,
  onClearCache: (CacheEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Drive(state, snackbarHostState, onBack, onRefresh, onClearCache)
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
            text = stringResource(R.string.cat_storage_analysis),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) { BackArrowGlyph() }
        },
        actions = {
          IconButton(onClick = { menuExpanded = true }) { MoreGlyph() }
          DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.rescan)) },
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
    val stats = state.stats
    when {
      state.loading && stats == null -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(color = FmTeal, strokeWidth = 3.dp)
          Spacer(Modifier.height(14.dp))
          Text(stringResource(R.string.analysis_scanning), fontSize = 14.sp, color = FmTextSecondary)
        }
      }
      !state.hasAccess -> CenteredMessage(stringResource(R.string.permission_denied), innerPadding)
      stats == null -> CenteredMessage(stringResource(R.string.analysis_failed), innerPadding)
      else -> AnalysisBody(stats = stats, innerPadding = innerPadding, onClearCache = onClearCache)
    }
  }
}

@Composable
private fun AnalysisBody(
  stats: AnalysisStats,
  innerPadding: PaddingValues,
  onClearCache: (CacheEntry) -> Unit,
) {
  var moreCategories by rememberSaveable { mutableStateOf(false) }
  var moreLarge by rememberSaveable { mutableStateOf(false) }
  var moreCache by rememberSaveable { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(innerPadding)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 8.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    SummaryCard(
      stats = stats,
      moreCategories = moreCategories,
      onToggleMore = { moreCategories = !moreCategories },
    )
    LargeFilesCard(
      files = stats.largeFiles,
      totalBytes = stats.largeFilesTotal,
      expanded = moreLarge,
      onToggle = { moreLarge = !moreLarge },
    )
    CacheCard(
      entries = stats.cacheEntries,
      totalBytes = stats.cacheTotal,
      expanded = moreCache,
      onToggle = { moreCache = !moreCache },
      onClearCache = onClearCache,
    )
    Spacer(Modifier.height(6.dp))
  }
}

@Composable
private fun SummaryCard(
  stats: AnalysisStats,
  moreCategories: Boolean,
  onToggleMore: () -> Unit,
) {
  val storage = stats.storage
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .cardStyle()
      .padding(horizontal = 12.dp, vertical = 12.dp),
  ) {
    Row(verticalAlignment = Alignment.Bottom) {
      Text(
        text = stringResource(R.string.cat_internal_storage),
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = FmTextPrimary,
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.analysis_free_space, formatSize(storage.freeBytes)),
        fontSize = 14.sp,
        color = FmTeal,
        modifier = Modifier.padding(bottom = 2.dp),
      )
    }
    Spacer(Modifier.height(10.dp))
    Text(
      text = "${storage.usedPercent}%",
      fontSize = 23.sp,
      fontWeight = FontWeight.Bold,
      color = FmTextPrimary,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(8.dp))
    UsageBar(fraction = storage.usedPercent / 100f)
    Spacer(Modifier.height(8.dp))
    CategoryGrid(stats.categories)
    if (moreCategories && stats.extraCategories.isNotEmpty()) {
      CategoryGrid(stats.extraCategories)
    }
    TextButton(
      onClick = onToggleMore,
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(vertical = 6.dp),
    ) {
      Text(
        text = stringResource(if (moreCategories) R.string.analysis_less else R.string.analysis_more),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        color = FmTextPrimary,
      )
    }
  }
}

@Composable
private fun UsageBar(fraction: Float, modifier: Modifier = Modifier) {
  val clamped = fraction.coerceIn(0f, 1f)
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(6.dp)
      .clip(RoundedCornerShape(3.dp))
      .background(FmBarTrack),
  ) {
    if (clamped > 0f) {
      Box(
        modifier = Modifier
          .fillMaxWidth(clamped.coerceAtLeast(0.015f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(3.dp))
          .background(FmTeal),
      )
    }
  }
}

@Composable
private fun CategoryGrid(items: List<AnalysisCategoryStat>) {
  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
    items.chunked(2).forEach { rowItems ->
      Row(modifier = Modifier.fillMaxWidth()) {
        rowItems.forEach { stat ->
          Row(
            modifier = Modifier
              .weight(1f)
              .padding(vertical = 5.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CategoryGlyph(stat.category, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(
              text = categoryLabel(stat.category),
              fontSize = 13.sp,
              color = FmTextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = formatSize(stat.sizeBytes),
              fontSize = 13.sp,
              color = FmTextPrimary,
              maxLines = 1,
            )
          }
        }
        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
      }
    }
  }
}

@Composable
internal fun categoryLabel(category: AnalysisCategory): String = stringResource(
  when (category) {
    AnalysisCategory.Images -> R.string.media_title_images
    AnalysisCategory.Videos -> R.string.media_title_videos
    AnalysisCategory.Audio -> R.string.cat_audio
    AnalysisCategory.Documents -> R.string.cat_documents
    AnalysisCategory.Archives -> R.string.cat_archives
    AnalysisCategory.Others -> R.string.cat_others
    AnalysisCategory.Apps -> R.string.cat_apps
    AnalysisCategory.Apks -> R.string.cat_apks
  }
)

@Composable
private fun SectionTitle(title: String, value: String) {
  Row(verticalAlignment = Alignment.Bottom) {
    Text(
      text = title,
      fontSize = 19.sp,
      fontWeight = FontWeight.SemiBold,
      color = FmTextPrimary,
    )
    Spacer(Modifier.width(10.dp))
    Text(
      text = value,
      fontSize = 14.sp,
      color = FmTeal,
      modifier = Modifier.padding(bottom = 2.dp),
    )
  }
}

@Composable
private fun MoreButton(expanded: Boolean, onClick: () -> Unit) {
  TextButton(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(vertical = 6.dp),
  ) {
    Text(
      text = stringResource(if (expanded) R.string.analysis_less else R.string.analysis_more),
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.6.sp,
      color = FmTextPrimary,
    )
  }
}

@Composable
private fun LargeFilesCard(
  files: List<LargeFile>,
  totalBytes: Long,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  val collapsedCount = 3
  val visible = if (expanded) files.take(MAX_EXPANDED_ROWS) else files.take(collapsedCount)
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .cardStyle()
      .padding(horizontal = 12.dp, vertical = 12.dp),
  ) {
    SectionTitle(stringResource(R.string.analysis_large_files), formatSize(totalBytes))
    Spacer(Modifier.height(2.dp))
    Text(
      text = stringResource(R.string.analysis_large_files_desc),
      fontSize = 12.sp,
      color = FmTextSecondary,
    )
    if (files.isEmpty()) {
      Spacer(Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.analysis_no_large_files),
        fontSize = 13.sp,
        color = FmTextSecondary,
      )
    } else {
      Spacer(Modifier.height(12.dp))
      Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        visible.forEach { file -> LargeFileRow(file) }
      }
      if (files.size > collapsedCount) {
        Spacer(Modifier.height(2.dp))
        MoreButton(expanded = expanded, onClick = onToggle)
      }
    }
  }
}

@Composable
private fun LargeFileRow(file: LargeFile) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    FileRowIcon(kind = fileKindFor(file.name), modifier = Modifier.size(36.dp))
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = file.name,
        fontSize = 14.sp,
        color = FmTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = file.relativePath,
        fontSize = 12.sp,
        color = FmTextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(Modifier.width(8.dp))
    Text(
      text = formatSize(file.sizeBytes),
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = FmTextPrimary,
      maxLines = 1,
    )
  }
}

@Composable
private fun CacheCard(
  entries: List<CacheEntry>,
  totalBytes: Long,
  expanded: Boolean,
  onToggle: () -> Unit,
  onClearCache: (CacheEntry) -> Unit,
) {
  val collapsedCount = 3
  val visible = if (expanded) entries else entries.take(collapsedCount)
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .cardStyle()
      .padding(horizontal = 12.dp, vertical = 12.dp),
  ) {
    SectionTitle(stringResource(R.string.analysis_cache_files), formatSize(totalBytes))
    Spacer(Modifier.height(2.dp))
    Text(
      text = stringResource(R.string.analysis_cache_files_desc),
      fontSize = 12.sp,
      lineHeight = 16.sp,
      color = FmTextSecondary,
    )
    if (entries.isEmpty()) {
      Spacer(Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.analysis_no_cache),
        fontSize = 13.sp,
        color = FmTextSecondary,
      )
    } else {
      Spacer(Modifier.height(12.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        visible.forEach { entry ->
          CacheRow(entry = entry, onClearCache = onClearCache)
        }
      }
      if (entries.size > collapsedCount) {
        Spacer(Modifier.height(2.dp))
        MoreButton(expanded = expanded, onClick = onToggle)
      }
    }
  }
}

@Composable
private fun CacheRow(entry: CacheEntry, onClearCache: (CacheEntry) -> Unit) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    AppInitialIcon(entry.appName)
    Spacer(Modifier.width(10.dp))
    Text(
      text = entry.appName,
      fontSize = 14.sp,
      color = FmTextPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    Text(
      text = formatSize(entry.sizeBytes),
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = FmTextPrimary,
      maxLines = 1,
    )
    if (entry.isOwn && entry.sizeBytes > 0L) {
      Spacer(Modifier.width(4.dp))
      TextButton(
        onClick = { onClearCache(entry) },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text(
          text = stringResource(R.string.analysis_clear),
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = FmTeal,
        )
      }
    }
  }
}

@Composable
private fun AppInitialIcon(name: String) {
  Box(
    modifier = Modifier
      .size(32.dp)
      .clip(RoundedCornerShape(7.dp))
      .background(Brush.linearGradient(listOf(Color(0xFF44A8C6), Color(0xFF1B6C8B)))),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = name.trim().take(1).uppercase().ifEmpty { "?" },
      color = Color.White,
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun CenteredMessage(text: String, innerPadding: PaddingValues) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(innerPadding)
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(text = text, fontSize = 15.sp, color = FmTextSecondary)
  }
}

@Composable
private fun Modifier.cardStyle(): Modifier = this
  .clip(RoundedCornerShape(3.dp))
  .background(FmCardBg)
  .border(1.dp, FmTileBorder, RoundedCornerShape(3.dp))

private const val MAX_EXPANDED_ROWS = 100

private val previewStats = AnalysisStats(
  storage = StorageInfo(
    usedBytes = 14_354_169_036L,
    totalBytes = 31_782_408_806L,
    freeBytes = 17_428_239_770L,
  ),
  categories = listOf(
    AnalysisCategoryStat(AnalysisCategory.Images, 3_973_083_545L, 755),
    AnalysisCategoryStat(AnalysisCategory.Audio, 518_979_584L, 68),
    AnalysisCategoryStat(AnalysisCategory.Videos, 388_999_577L, 58),
    AnalysisCategoryStat(AnalysisCategory.Documents, 60_817_408L, 138),
    AnalysisCategoryStat(AnalysisCategory.Archives, 1_073_741_824L, 12),
    AnalysisCategoryStat(AnalysisCategory.Others, 6_119_208_550L, 421),
  ),
  extraCategories = listOf(
    AnalysisCategoryStat(AnalysisCategory.Apps, 1_717_986_918L, 19),
    AnalysisCategoryStat(AnalysisCategory.Apks, 84_934_656L, 3),
  ),
  largeFiles = listOf(
    LargeFile(".thumbdata4-1967290299", "/DCIM/.thumbnails/.thumbdata4-1967290299", 1_825_361_100L, "/storage/emulated/0/DCIM/.thumbnails/.thumbdata4-1967290299"),
    LargeFile(".thumbdata4-1763508120", "/DCIM/.thumbnails/.thumbdata4-1763508120", 1_717_986_918L, "/storage/emulated/0/DCIM/.thumbnails/.thumbdata4-1763508120"),
    LargeFile("VID_20240802_183512.mp4", "/DCIM/Camera/VID_20240802_183512.mp4", 842_006_200L, "/storage/emulated/0/DCIM/Camera/VID_20240802_183512.mp4"),
    LargeFile("holiday-backup.zip", "/Download/holiday-backup.zip", 322_122_547L, "/storage/emulated/0/Download/holiday-backup.zip"),
  ),
  cacheEntries = listOf(
    CacheEntry("Fenox", "com.local.filemanager", emptyList(), 52_428_800L, true),
    CacheEntry("Gallery", "com.android.gallery", emptyList(), 31_457_280L, false),
    CacheEntry("Music", "com.android.music", emptyList(), 23_068_672L, false),
  ),
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun AnalysisScreenPreview() {
  FileManagerTheme {
    AnalysisContent(
      state = AnalysisUiState(loading = false, stats = previewStats, hasAccess = true),
      snackbarHostState = remember { SnackbarHostState() },
      onBack = {},
      onRefresh = {},
      onClearCache = {},
    )
  }
}
