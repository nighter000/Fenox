package com.local.filemanager.ui.win98

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.local.filemanager.R
import com.local.filemanager.data.*
import com.local.filemanager.ui.analysis.AnalysisUiState
import com.local.filemanager.ui.analysis.categoryLabel
import com.local.filemanager.ui.settings.labelRes

@Composable
internal fun Drive(
  state: AnalysisUiState, snack: SnackbarHostState, back: () -> Unit, refresh: () -> Unit, clear: (CacheEntry) -> Unit,
) {
  val stats = state.stats
  var tab by rememberSaveable { mutableIntStateOf(0) }
  Window(R.drawable.w98_hard_disk_drive, stringResource(R.string.cat_storage_analysis), back, snack = snack) {
    Row(Modifier.horizontalScroll(rememberScrollState()).padding(start = 7.dp, top = 4.dp)) {
      listOf(R.string.w98_general, R.string.analysis_large_files, R.string.analysis_cache_files).forEachIndexed { index, text ->
        Button98({ tab = index }, Modifier.width(IntrinsicSize.Max), active = tab == index) {
          Label(stringResource(text), Modifier.padding(horizontal = 8.dp))
        }
      }
    }
    LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 7.dp).edge(flat = true),
      contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
      when {
        !state.hasAccess -> item { Label(stringResource(R.string.permission_denied), lines = 3) }
        stats == null -> item { Label(stringResource(if (state.loading) R.string.analysis_scanning else R.string.analysis_failed), lines = 3) }
        tab == 0 -> {
          item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
              Pixel(R.drawable.w98_hard_disk_drive, 36)
              Label(stringResource(R.string.internal_storage) + " (C:)", Modifier.weight(1f)
                .edge(true).background(Paper).padding(6.dp))
            }
          }
          item { Disk(stats.storage) }
          items(stats.categories + stats.extraCategories) { row ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Label(categoryLabel(row.category), Modifier.weight(1f), lines = 2)
              Label(formatSize(row.sizeBytes))
            }
          }
        }
        tab == 1 -> {
          item { Label(stringResource(R.string.analysis_large_files_desc), lines = 3) }
          if (stats.largeFiles.isEmpty()) item { Label(stringResource(R.string.analysis_no_large_files), lines = 3) }
          items(stats.largeFiles) { file ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
              Pixel(image(file.name))
              Column(Modifier.weight(1f)) {
                Label(file.name, lines = 3)
                Label(file.relativePath, color = Color.DarkGray, lines = 3, size = 14f)
              }
              Label(formatSize(file.sizeBytes))
            }
          }
        }
        else -> {
          item { Label(stringResource(R.string.analysis_cache_files_desc), lines = 5) }
          if (stats.cacheEntries.isEmpty()) item { Label(stringResource(R.string.analysis_no_cache), lines = 3) }
          items(stats.cacheEntries) { entry ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(Modifier.weight(1f)) {
                Label(entry.appName, lines = 2)
                Label(formatSize(entry.sizeBytes))
              }
              Press(stringResource(R.string.analysis_clear), { clear(entry) })
            }
          }
        }
      }
    }
    Row(Modifier.padding(7.dp, 3.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
      Press(stringResource(R.string.rescan), refresh, enabled = !state.loading)
      Press(stringResource(R.string.rename_confirm), back)
    }
  }
}

@Composable
private fun Disk(info: StorageInfo) {
  val used = Color(0xff0000ff)
  val free = Color(0xffff00ff)
  val fraction = if (info.totalBytes == 0L) 0f else (info.usedBytes.toDouble() / info.totalBytes).toFloat().coerceIn(0f, 1f)
  Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Rule()
    @Composable fun Value(color: Color, name: String, size: Long) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(Modifier.size(17.dp).border(1.dp, Ink).background(color))
        Label(name, Modifier.weight(1f), lines = 2)
        Label(formatSize(size))
      }
    }
    Value(used, stringResource(R.string.storage_used_percent, info.usedPercent), info.usedBytes)
    Value(free, stringResource(R.string.w98_available), info.freeBytes)
    Rule()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Label(stringResource(R.string.properties_size))
      Label(formatSize(info.totalBytes))
    }
    Canvas(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 218.dp).fillMaxWidth().height(107.dp)) {
      val thickness = 16.dp.toPx()
      val disc = Size(size.width, size.height - thickness)
      for (y in thickness.toInt() downTo 0) {
        val top = Offset(0f, y.toFloat())
        drawOval(if (y == 0) free else Color(0xff800080), top, disc)
        drawArc(if (y == 0) used else Navy, 180f, -360f * fraction, true, top, disc)
        if (y == 0) {
          drawOval(Ink, top, disc, style = Stroke(1.dp.toPx()))
          drawArc(Ink, 180f, -360f * fraction, true, top, disc, style = Stroke(1.dp.toPx()))
        }
      }
    }
    Rule()
  }
}

@Composable
internal fun Languages(language: AppLanguage, select: (AppLanguage) -> Unit, back: () -> Unit) {
  Window(R.drawable.w98_zone_internet, stringResource(R.string.settings_languages_and_input), back) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Label(stringResource(R.string.settings_language_note), lines = 6)
      Column(Modifier.fillMaxWidth().edge(true).background(Paper)) {
        for (locale in AppLanguage.entries) {
          Choice(stringResource(locale.labelRes()), checked = language == locale) { select(locale) }
        }
      }
      Press(stringResource(R.string.rename_confirm), back, Modifier.align(Alignment.End))
    }
  }
}

@Composable
internal fun Network(
  accounts: List<CloudAccount>, snack: SnackbarHostState, back: () -> Unit, add: () -> Unit,
  open: (String) -> Unit, remove: (CloudAccount) -> Unit,
) {
  val win = LocalWindows.current ?: return
  Window(R.drawable.w98_network, stringResource(R.string.cloud_title), back, snack = snack) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
      Tool(R.string.w98_back, 0, true, click = back)
      Button98(add, Modifier.width(IntrinsicSize.Max), flat = true) {
        Pixel(R.drawable.w98_internet_folder)
        Label(stringResource(R.string.cloud_add_title), Modifier.padding(horizontal = 6.dp))
      }
    }
    LazyColumn(Modifier.weight(1f).fillMaxWidth().edge(true).background(Paper)) {
      if (accounts.isEmpty()) item {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally) {
          Pixel(R.drawable.w98_network, 48)
          Label(stringResource(R.string.cloud_empty), lines = 5, center = true)
          Press(stringResource(R.string.cloud_add_location), add)
        }
      }
      items(accounts, key = { it.id }) { account ->
        Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
          Row(Modifier.weight(1f).heightIn(min = 48.dp).clickable { win.play(); open(account.id) },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Pixel(R.drawable.w98_internet_folder, 32)
            Label(account.displayName, lines = 2)
          }
          Tool(R.string.cloud_remove, 26) { remove(account) }
        }
      }
    }
    Status(pluralStringResource(R.plurals.items_count, accounts.size, accounts.size))
  }
}

@Composable
internal fun Customize(
  icons: IconStyle, transition: TransitionMode, folder: Int?, dynamic: Boolean,
  setIcons: (IconStyle) -> Unit, setTransition: (TransitionMode) -> Unit,
  setFolder: (Int?) -> Unit, setDynamic: (Boolean) -> Unit, back: () -> Unit,
) {
  Window(R.drawable.w98_themes, stringResource(R.string.settings_customization), back) {
    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(9.dp)) {
      Label(stringResource(R.string.settings_transitions), bold = true)
      Column(Modifier.fillMaxWidth().edge(true).background(Paper)) {
        Choice(stringResource(R.string.settings_transition_fade), checked = transition == TransitionMode.Fade) {
          setTransition(TransitionMode.Fade)
        }
        Choice(stringResource(R.string.settings_transition_instant), checked = transition == TransitionMode.Instant) {
          setTransition(TransitionMode.Instant)
        }
      }
      Rule()
      Label(stringResource(R.string.w98_normal), lines = 4)
      Check(stringResource(R.string.settings_material_you_theme), dynamic, setDynamic)
      Label(stringResource(R.string.settings_icons), bold = true)
      Column(Modifier.fillMaxWidth().edge(true).background(Paper)) {
        Choice(stringResource(R.string.settings_icons_default), checked = icons == IconStyle.Default) { setIcons(IconStyle.Default) }
        Choice(stringResource(R.string.settings_icons_material_you), checked = icons == IconStyle.MaterialYou) { setIcons(IconStyle.MaterialYou) }
      }
      Label(stringResource(R.string.settings_folder_color), bold = true)
      com.local.filemanager.ui.settings.FolderColorCard(folder, setFolder)
    }
    Press(stringResource(R.string.rename_confirm), back, Modifier.align(Alignment.End).padding(6.dp))
  }
}
