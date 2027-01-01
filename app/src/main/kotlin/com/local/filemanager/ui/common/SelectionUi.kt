package com.local.filemanager.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.local.filemanager.R
import com.local.filemanager.data.EntryProperties
import com.local.filemanager.data.formatSize
import com.local.filemanager.ui.browser.DeleteDialogState
import com.local.filemanager.ui.browser.PropertiesDialogState
import com.local.filemanager.ui.browser.RenameDialogState
import com.local.filemanager.ui.browser.RenameError
import com.local.filemanager.ui.icons.CloseGlyph
import com.local.filemanager.ui.icons.CopyGlyph
import com.local.filemanager.ui.icons.CutGlyph
import com.local.filemanager.ui.icons.DeleteGlyph
import com.local.filemanager.ui.icons.InfoGlyph
import com.local.filemanager.ui.icons.MoreGlyph
import com.local.filemanager.ui.icons.OpenWithGlyph
import com.local.filemanager.ui.icons.RenameGlyph
import com.local.filemanager.ui.icons.ShareGlyph
import com.local.filemanager.ui.theme.FmAccentRed
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import com.local.filemanager.ui.theme.FmTileBorder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared bottom action bar for multi-select mode, used by the browser, the
 * media galleries, the New Files screen and the Recycle Bin. Shows the same
 * Copy / Cut / Rename / Delete buttons as the browser, with a More menu for
 * Quick share / Open with / Properties plus any [moreItems] a screen adds.
 */
@Composable
fun SelectionActionBar(
  selectedCount: Int,
  canRename: Boolean,
  canOpenWith: Boolean,
  canShare: Boolean,
  enabled: Boolean,
  onCopy: () -> Unit,
  onCut: () -> Unit,
  onRename: () -> Unit,
  onDelete: () -> Unit,
  onQuickShare: () -> Unit,
  onOpenWith: () -> Unit,
  onProperties: () -> Unit,
  modifier: Modifier = Modifier,
  moreItems: @Composable ColumnScope.() -> Unit = {},
) {
  val hasSelection = selectedCount > 0
  val canCopyCut = enabled && hasSelection
  val canDelete = enabled && hasSelection
  var moreExpanded by remember { mutableStateOf(false) }

  Surface(color = FmCardBg) {
    Column {
      HorizontalDivider(color = FmDivider, thickness = 1.dp)
      Row(
        modifier = modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .height(62.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SelectionAction(
          label = stringResource(R.string.action_copy),
          enabled = canCopyCut,
          onClick = onCopy,
          modifier = Modifier.weight(1f),
        ) { tint -> CopyGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_cut),
          enabled = canCopyCut,
          onClick = onCut,
          modifier = Modifier.weight(1f),
        ) { tint -> CutGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_rename),
          enabled = canRename,
          onClick = onRename,
          modifier = Modifier.weight(1f),
        ) { tint -> RenameGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        SelectionAction(
          label = stringResource(R.string.action_delete),
          enabled = canDelete,
          onClick = onDelete,
          modifier = Modifier.weight(1f),
        ) { tint -> DeleteGlyph(modifier = Modifier.size(22.dp), tint = tint) }
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        ) {
          SelectionAction(
            label = stringResource(R.string.action_more),
            enabled = enabled,
            onClick = { moreExpanded = true },
            modifier = Modifier.fillMaxSize(),
          ) { tint -> MoreGlyph(modifier = Modifier.size(22.dp), tint = tint) }
          SelectionMoreMenu(
            expanded = moreExpanded,
            onDismissRequest = { moreExpanded = false },
          ) {
            MoreMenuItem(
              label = stringResource(R.string.action_quick_share),
              enabled = canShare,
              onClick = {
                moreExpanded = false
                onQuickShare()
              },
            ) { tint -> ShareGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(R.string.action_open_with),
              enabled = canOpenWith,
              onClick = {
                moreExpanded = false
                onOpenWith()
              },
            ) { tint -> OpenWithGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            MoreMenuItem(
              label = stringResource(R.string.action_properties),
              enabled = canCopyCut,
              onClick = {
                moreExpanded = false
                onProperties()
              },
            ) { tint -> InfoGlyph(modifier = Modifier.size(20.dp), tint = tint) }
            moreItems()
          }
        }
      }
    }
  }
}

/**
 * Popup menu for the More button. Sits flush on top of the bar, right-aligned
 * with the More column, and uses the app's own card color.
 */
@Composable
fun SelectionMoreMenu(
  expanded: Boolean,
  onDismissRequest: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  if (!expanded) return
  val positionProvider = remember { SelectionMenuPositionProvider() }
  Popup(
    popupPositionProvider = positionProvider,
    onDismissRequest = onDismissRequest,
    properties = PopupProperties(focusable = true),
  ) {
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = FmCardBg,
      contentColor = FmTextPrimary,
      tonalElevation = 0.dp,
      shadowElevation = 6.dp,
      border = BorderStroke(1.dp, FmTileBorder),
    ) {
      Column(
        modifier = Modifier
          .padding(vertical = 6.dp)
          .width(IntrinsicSize.Max)
          .widthIn(min = 176.dp)
          .verticalScroll(rememberScrollState()),
        content = content,
      )
    }
  }
}

/** Anchors the menu to the top edge of the bar and the right edge of the More button. */
private class SelectionMenuPositionProvider : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset {
    val x = (anchorBounds.right - popupContentSize.width)
      .coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
    val y = (anchorBounds.top - popupContentSize.height).coerceAtLeast(0)
    return IntOffset(x, y)
  }
}

@Composable
fun MoreMenuItem(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  icon: @Composable (Color) -> Unit,
) {
  val contentColor = if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.38f)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(46.dp)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
      icon(contentColor)
    }
    Spacer(Modifier.width(14.dp))
    Text(
      text = label,
      fontSize = 14.5.sp,
      color = contentColor,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
fun SelectionAction(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: @Composable (Color) -> Unit,
) {
  val tint = if (enabled) FmTextPrimary else FmTextSecondary.copy(alpha = 0.4f)
  Column(
    modifier = modifier
      .fillMaxHeight()
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    icon(tint)
    Spacer(Modifier.height(4.dp))
    Text(
      text = label,
      fontSize = 11.sp,
      lineHeight = 13.sp,
      color = if (enabled) FmTextSecondary else FmTextSecondary.copy(alpha = 0.45f),
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

// ---------------------------------------------------------------------------
// Shared dialogs
// ---------------------------------------------------------------------------

@Composable
fun RenameDialog(
  dialog: RenameDialogState,
  busy: Boolean,
  onNameChange: (String) -> Unit,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboard = LocalSoftwareKeyboardController.current
  val inspection = LocalInspectionMode.current
  // Start with the base name highlighted (like File Manager+), so typing replaces
  // "photo" in "photo.jpg" while keeping the extension.
  var value by remember(dialog.path) {
    val name = dialog.originalName
    val dot = name.lastIndexOf('.')
    val selectEnd = if (!dialog.isDirectory && dot > 0) dot else name.length
    mutableStateOf(TextFieldValue(dialog.input, selection = TextRange(0, selectEnd)))
  }

  LaunchedEffect(Unit) {
    if (!inspection) {
      focusRequester.requestFocus()
      keyboard?.show()
    }
  }

  AlertDialog(
    onDismissRequest = { if (!busy) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.rename_title),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
      )
    },
    text = {
      Column {
        OutlinedTextField(
          value = value,
          onValueChange = { updated ->
            value = updated
            if (updated.text != dialog.input) onNameChange(updated.text)
          },
          singleLine = true,
          enabled = !busy,
          isError = dialog.error != null,
          label = { Text(stringResource(R.string.rename_label)) },
          textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { if (!busy) onConfirm() }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = FmTextPrimary,
            unfocusedTextColor = FmTextPrimary,
            disabledTextColor = FmTextSecondary,
            cursorColor = FmTeal,
            focusedBorderColor = FmTeal,
            unfocusedBorderColor = FmChipBorder,
            disabledBorderColor = FmDivider,
            focusedLabelColor = FmTeal,
            unfocusedLabelColor = FmTextSecondary,
            errorBorderColor = MaterialTheme.colorScheme.error,
            errorLabelColor = MaterialTheme.colorScheme.error,
            errorCursorColor = MaterialTheme.colorScheme.error,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        )
        val error = dialog.error
        if (error != null) {
          Spacer(Modifier.height(6.dp))
          Text(
            text = when (error) {
              RenameError.InvalidName -> stringResource(R.string.rename_error_invalid)
              RenameError.AlreadyExists -> stringResource(R.string.rename_error_exists, value.text.trim())
              RenameError.Failed -> stringResource(R.string.rename_error_failed)
            },
            fontSize = 12.5.sp,
            color = FmAccentRed,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onConfirm, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_confirm),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !busy) {
        Text(
          text = stringResource(R.string.rename_cancel),
          fontSize = 14.sp,
          color = if (busy) FmTextSecondary.copy(alpha = 0.5f) else FmTextSecondary,
        )
      }
    },
  )
}

@Composable
fun DeleteDialog(
  dialog: DeleteDialogState,
  busy: Boolean,
  onConfirm: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val single = dialog.singleName
  var permanentlyDelete by remember(dialog.paths) { mutableStateOf(false) }
  AlertDialog(
    onDismissRequest = { if (!busy) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.delete_title),
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (single != null) {
            stringResource(R.string.delete_message_single, single)
          } else {
            stringResource(R.string.delete_message_multiple, dialog.paths.size)
          },
          fontSize = 15.sp,
          lineHeight = 21.sp,
          color = FmTextSecondary,
        )
        Text(
          text = stringResource(
            R.string.delete_summary,
            dialog.folderCount,
            dialog.fileCount,
            formatSize(dialog.totalSizeBytes),
          ),
          fontSize = 13.sp,
          color = FmTextSecondary,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .clickable(enabled = !busy) { permanentlyDelete = !permanentlyDelete }
            .padding(vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = permanentlyDelete,
            onCheckedChange = { permanentlyDelete = it },
            enabled = !busy,
            colors = CheckboxDefaults.colors(
              checkedColor = FmTeal,
              uncheckedColor = FmTextSecondary,
              checkmarkColor = Color.White,
            ),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.delete_permanently),
            fontSize = 14.5.sp,
            color = if (permanentlyDelete) Color(0xFF4FC3F7) else FmTeal,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = { onConfirm(permanentlyDelete) }, enabled = !busy) {
        Text(
          text = stringResource(R.string.delete_ok),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !busy) {
        Text(
          text = stringResource(R.string.delete_cancel),
          fontSize = 14.sp,
          color = if (busy) FmTeal.copy(alpha = 0.5f) else FmTeal,
        )
      }
    },
  )
}

@Composable
fun PropertiesDialog(
  dialog: PropertiesDialogState,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(8.dp),
    title = {
      Text(
        text = stringResource(R.string.action_properties),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
      )
    },
    text = {
      if (dialog.loading) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CircularProgressIndicator(modifier = Modifier.size(22.dp), color = FmTeal, strokeWidth = 2.5.dp)
          Spacer(Modifier.width(12.dp))
          Text(stringResource(R.string.loading), fontSize = 14.sp, color = FmTextSecondary)
        }
      } else {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          dialog.entries.forEachIndexed { index, entry ->
            if (index > 0) {
              HorizontalDivider(color = FmDivider, modifier = Modifier.padding(vertical = 10.dp))
            }
            PropertySection(entry)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = stringResource(R.string.properties_close),
          fontSize = 14.sp,
          fontWeight = FontWeight.SemiBold,
          color = FmTeal,
        )
      }
    },
  )
}

@Composable
private fun PropertySection(entry: EntryProperties) {
  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Text(
      text = entry.name,
      fontSize = 15.sp,
      fontWeight = FontWeight.SemiBold,
      color = FmTextPrimary,
    )
    PropertyRow(
      label = stringResource(R.string.properties_type),
      value = stringResource(
        if (entry.isDirectory) R.string.properties_type_folder else R.string.properties_type_file
      ),
    )
    PropertyRow(
      label = stringResource(R.string.properties_size),
      value = formatSize(entry.sizeBytes),
    )
    if (entry.isDirectory) {
      PropertyRow(
        label = stringResource(R.string.properties_contains),
        value = stringResource(R.string.properties_contains_value, entry.fileCount, entry.folderCount),
      )
    }
    PropertyRow(
      label = stringResource(R.string.properties_modified),
      value = formatDateTime(entry.lastModified),
    )
    PropertyRow(
      label = stringResource(R.string.properties_path),
      value = entry.path,
    )
  }
}

@Composable
private fun PropertyRow(label: String, value: String) {
  Row {
    Text(
      text = label,
      fontSize = 13.sp,
      color = FmTextSecondary,
      modifier = Modifier.width(78.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = value,
      fontSize = 13.sp,
      lineHeight = 18.sp,
      color = FmTextPrimary,
      modifier = Modifier.weight(1f),
    )
  }
}

private fun formatDateTime(millis: Long): String =
  SimpleDateFormat("yyyy/M/d HH:mm", Locale.getDefault()).format(Date(millis))
