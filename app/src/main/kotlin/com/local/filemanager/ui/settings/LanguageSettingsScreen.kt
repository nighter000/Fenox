package com.local.filemanager.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.data.AppLanguage
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.theme.FileManagerTheme
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder

@Composable
fun LanguageSettingsScreen(
  appLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LanguageSettingsContent(
    appLanguage = appLanguage,
    onSelectLanguage = onSelectLanguage,
    onBack = onBack,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LanguageSettingsContent(
  appLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Languages(appLanguage, onSelectLanguage, onBack)
    return
  }
  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.settings_languages_and_input),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) { BackArrowGlyph() }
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SectionLabel(stringResource(R.string.settings_language))
      Surface(
        shape = RoundedCornerShape(3.dp),
        color = FmCardBg,
        border = BorderStroke(1.dp, FmTileBorder),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          LanguageRow(
            language = AppLanguage.System,
            selected = appLanguage == AppLanguage.System,
            title = stringResource(R.string.language_system),
            subtitle = stringResource(R.string.language_system_desc),
            onClick = { onSelectLanguage(AppLanguage.System) },
          )
          for (language in AppLanguage.entries) {
            if (language == AppLanguage.System) continue
            HorizontalDivider(color = FmDivider, modifier = Modifier.padding(start = 66.dp))
            LanguageRow(
              language = language,
              selected = appLanguage == language,
              title = stringResource(language.labelRes()),
              subtitle = null,
              onClick = { onSelectLanguage(language) },
            )
          }
        }
      }
      Text(
        text = stringResource(R.string.settings_language_note),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = FmTextSecondary,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }
  }
}

@Composable
private fun LanguageRow(
  language: AppLanguage,
  selected: Boolean,
  title: String,
  subtitle: String?,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 11.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LanguageSwatch(language)
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        color = FmTextPrimary,
      )
      if (subtitle != null) {
        Spacer(Modifier.height(1.dp))
        Text(
          text = subtitle,
          fontSize = 12.5.sp,
          lineHeight = 16.sp,
          color = FmTextSecondary,
        )
      }
    }
    Spacer(Modifier.width(10.dp))
    RadioMark(selected = selected)
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun LanguageSettingsPreview() {
  FileManagerTheme(darkTheme = true) {
    LanguageSettingsContent(
      appLanguage = AppLanguage.Russian,
      onSelectLanguage = {},
      onBack = {},
    )
  }
}
