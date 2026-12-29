package com.local.filemanager.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.local.filemanager.R
import com.local.filemanager.data.HomeStats
import com.local.filemanager.ui.theme.FileManagerTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun categoryTiles_areDisplayed() {
    composeTestRule.setContent {
      FileManagerTheme {
        HomeContent(
          stats = HomeStats(),
          hasAccess = true,
          snackbarHostState = remember { SnackbarHostState() },
          onTileClick = {},
          onGrantAccess = {},
          onRefresh = {},
          onOpenSettings = {},
        )
      }
    }
    val activity = composeTestRule.activity
    listOf(
      R.string.cat_internal_storage,
      R.string.cat_downloads,
      R.string.cat_apps,
      R.string.cat_images,
    ).forEach { res ->
      composeTestRule.onNodeWithText(activity.getString(res)).assertExists()
    }
  }
}
