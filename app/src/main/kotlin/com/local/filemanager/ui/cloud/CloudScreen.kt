package com.local.filemanager.ui.cloud

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.local.filemanager.R
import com.local.filemanager.data.CloudAccount
import com.local.filemanager.data.CloudAccountType
import com.local.filemanager.data.CloudProvider
import com.local.filemanager.data.CloudStore
import com.local.filemanager.data.WebDavClient
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.CloudIcon
import com.local.filemanager.ui.icons.CloudProviderIcon
import com.local.filemanager.ui.theme.FmAccentRed
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBreadcrumbBg
import com.local.filemanager.ui.theme.FmCardBg
import com.local.filemanager.ui.theme.FmChipBorder
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI

@Composable
fun CloudScreen(
  cloudStore: CloudStore,
  onOpenAccount: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val accounts by cloudStore.accounts.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showAddMenu by remember { mutableStateOf(false) }
  var oauthPromptProvider by remember { mutableStateOf<CloudProvider?>(null) }
  var pendingSafProvider by remember { mutableStateOf<CloudProvider?>(null) }
  var webDavProvider by remember { mutableStateOf<CloudProvider?>(null) }
  var confirmRemove by remember { mutableStateOf<CloudAccount?>(null) }

  val safLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocumentTree()
  ) { treeUri ->
    val provider = pendingSafProvider ?: CloudProvider.GoogleDrive
    pendingSafProvider = null
    if (treeUri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          treeUri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      val label = context.getString(providerLabelRes(provider))
      cloudStore.addAccount(
        CloudAccount(
          provider = provider,
          displayName = label,
          type = CloudAccountType.SafTree,
          endpoint = treeUri.toString(),
        )
      )
      scope.launch {
        snackbarHostState.showSnackbar(context.getString(R.string.cloud_added, label))
      }
    }
  }

  CloudContent(
    accounts = accounts,
    snackbarHostState = snackbarHostState,
    onBack = onBack,
    onAddClick = { showAddMenu = true },
    onOpenAccount = onOpenAccount,
    onRemoveClick = { confirmRemove = it },
    modifier = modifier,
  )

  if (showAddMenu) {
    AddCloudDialog(
      onDismiss = { showAddMenu = false },
      onSelectProvider = { provider ->
        showAddMenu = false
        if (provider.supportsDirectWebDav) {
          webDavProvider = provider
        } else {
          oauthPromptProvider = provider
        }
      },
    )
  }

  oauthPromptProvider?.let { provider ->
    val name = stringResource(providerLabelRes(provider))
    AlertDialog(
      onDismissRequest = { oauthPromptProvider = null },
      containerColor = FmCardBg,
      titleContentColor = FmTextPrimary,
      textContentColor = FmTextSecondary,
      shape = RoundedCornerShape(16.dp),
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          CloudProviderIcon(provider, modifier = Modifier.size(28.dp))
          Spacer(Modifier.width(12.dp))
          Text(text = name, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        }
      },
      text = {
        Text(
          text = stringResource(R.string.cloud_oauth_note, name),
          fontSize = 14.sp,
          lineHeight = 20.sp,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            oauthPromptProvider = null
            pendingSafProvider = provider
            safLauncher.launch(null)
          },
        ) {
          Text(stringResource(R.string.cloud_use_folder_picker), color = FmTeal, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            oauthPromptProvider = null
            webDavProvider = provider
          },
        ) {
          Text(stringResource(R.string.cloud_use_webdav), color = FmTeal)
        }
      },
    )
  }

  webDavProvider?.let { provider ->
    WebDavConnectDialog(
      provider = provider,
      onDismiss = { webDavProvider = null },
      onConnected = { account ->
        cloudStore.addAccount(account)
        webDavProvider = null
        scope.launch {
          snackbarHostState.showSnackbar(context.getString(R.string.cloud_added, account.displayName))
        }
      },
    )
  }

  confirmRemove?.let { account ->
    AlertDialog(
      onDismissRequest = { confirmRemove = null },
      containerColor = FmCardBg,
      titleContentColor = FmTextPrimary,
      textContentColor = FmTextSecondary,
      shape = RoundedCornerShape(16.dp),
      title = {
        Text(
          text = stringResource(R.string.cloud_remove_title),
          fontSize = 19.sp,
          fontWeight = FontWeight.SemiBold,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.cloud_remove_message, account.displayName),
          fontSize = 14.5.sp,
          lineHeight = 20.sp,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            cloudStore.removeAccount(account.id)
            confirmRemove = null
            scope.launch {
              snackbarHostState.showSnackbar(context.getString(R.string.cloud_removed, account.displayName))
            }
          },
        ) {
          Text(stringResource(R.string.cloud_remove), color = FmAccentRed, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmRemove = null }) {
          Text(stringResource(R.string.cloud_cancel), color = FmTextSecondary)
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CloudContent(
  accounts: List<CloudAccount>,
  snackbarHostState: SnackbarHostState,
  onBack: () -> Unit,
  onAddClick: () -> Unit,
  onOpenAccount: (String) -> Unit,
  onRemoveClick: (CloudAccount) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (com.local.filemanager.ui.win98.LocalWindows.current != null) {
    com.local.filemanager.ui.win98.Network(accounts, snackbarHostState, onBack, onAddClick, onOpenAccount, onRemoveClick)
    return
  }
  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.cloud_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) { BackArrowGlyph() }
        },
        actions = {
          IconButton(onClick = onAddClick) {
            Text(
              text = "+",
              fontSize = 26.sp,
              fontWeight = FontWeight.Light,
              color = FmAppBarContent,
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Top "+ Add a cloud location" banner matching the reference screenshot.
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(FmBreadcrumbBg)
          .clickable(onClick = onAddClick)
          .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "+",
          fontSize = 22.sp,
          fontWeight = FontWeight.Light,
          color = FmTextSecondary,
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.cloud_add_location),
          fontSize = 16.sp,
          color = FmTextPrimary,
        )
      }
      HorizontalDivider(color = FmDivider)

      if (accounts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CloudIcon(modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.cloud_empty),
              fontSize = 15.sp,
              color = FmTextSecondary,
            )
          }
        }
      } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
          items(accounts, key = { it.id }) { account ->
            val subtitle = if (account.type == CloudAccountType.SafTree) {
              stringResource(R.string.cloud_type_saf)
            } else {
              runCatching { URI(account.endpoint).host }.getOrNull() ?: account.endpoint
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAccount(account.id) }
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CloudProviderIcon(account.provider, modifier = Modifier.size(34.dp))
              Spacer(Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = account.displayName,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Medium,
                  color = FmTextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = subtitle,
                  fontSize = 12.5.sp,
                  color = FmTextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(onClick = { onRemoveClick(account) }) {
                Icon(
                  painter = painterResource(R.drawable.ic_my_recycle_bin),
                  contentDescription = stringResource(R.string.cloud_remove),
                  tint = FmTextSecondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            HorizontalDivider(color = FmDivider)
          }
        }
      }
    }
  }
}

@Composable
private fun AddCloudDialog(
  onDismiss: () -> Unit,
  onSelectProvider: (CloudProvider) -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = FmCardBg,
      tonalElevation = 6.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 22.dp),
      ) {
        Text(
          text = stringResource(R.string.cloud_add_title),
          fontSize = 22.sp,
          fontWeight = FontWeight.Normal,
          color = FmTextPrimary,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
        )
        Spacer(Modifier.height(10.dp))
        CloudProvider.entries.forEach { provider ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectProvider(provider) }
              .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CloudProviderIcon(provider, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(18.dp))
            Text(
              text = stringResource(providerLabelRes(provider)),
              fontSize = 16.sp,
              fontWeight = FontWeight.Medium,
              color = FmTextPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WebDavConnectDialog(
  provider: CloudProvider,
  onDismiss: () -> Unit,
  onConnected: (CloudAccount) -> Unit,
) {
  val context = LocalContext.current
  val defaultName = stringResource(providerLabelRes(provider))
  val scope = rememberCoroutineScope()

  var displayName by remember(provider) { mutableStateOf(defaultName) }
  var serverUrl by remember(provider) { mutableStateOf(provider.defaultHintUrl) }
  var username by remember(provider) { mutableStateOf("") }
  var password by remember(provider) { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }
  var connecting by remember { mutableStateOf(false) }

  val fieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = FmTeal,
    unfocusedBorderColor = FmChipBorder,
    focusedLabelColor = FmTeal,
    unfocusedLabelColor = FmTextSecondary,
    focusedTextColor = FmTextPrimary,
    unfocusedTextColor = FmTextPrimary,
    cursorColor = FmTeal,
  )

  AlertDialog(
    onDismissRequest = { if (!connecting) onDismiss() },
    containerColor = FmCardBg,
    titleContentColor = FmTextPrimary,
    textContentColor = FmTextPrimary,
    shape = RoundedCornerShape(16.dp),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        CloudProviderIcon(provider, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Text(text = defaultName, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = displayName,
          onValueChange = { displayName = it },
          label = { Text(stringResource(R.string.cloud_display_name)) },
          singleLine = true,
          enabled = !connecting,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = serverUrl,
          onValueChange = {
            serverUrl = it
            error = null
          },
          label = { Text(stringResource(R.string.cloud_server_url)) },
          singleLine = true,
          enabled = !connecting,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = username,
          onValueChange = { username = it },
          label = { Text(stringResource(R.string.cloud_username)) },
          singleLine = true,
          enabled = !connecting,
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text(stringResource(R.string.cloud_password)) },
          singleLine = true,
          enabled = !connecting,
          visualTransformation = PasswordVisualTransformation(),
          colors = fieldColors,
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) {
          Text(
            text = error.orEmpty(),
            fontSize = 12.5.sp,
            color = FmAccentRed,
          )
        }
        if (connecting) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = FmTeal, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.loading), fontSize = 13.sp, color = FmTextSecondary)
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        enabled = !connecting,
        onClick = {
          val trimmedUrl = serverUrl.trim()
          if (!WebDavClient.isValidUrl(trimmedUrl)) {
            error = context.getString(R.string.cloud_error_url)
            return@TextButton
          }
          connecting = true
          error = null
          scope.launch {
            val result = withContext(Dispatchers.IO) {
              WebDavClient.testConnection(trimmedUrl, username.trim(), password)
            }
            connecting = false
            result.onSuccess {
              onConnected(
                CloudAccount(
                  provider = provider,
                  displayName = displayName.trim().ifEmpty { defaultName },
                  type = CloudAccountType.WebDav,
                  endpoint = if (trimmedUrl.endsWith('/')) trimmedUrl else "$trimmedUrl/",
                  username = username.trim(),
                  password = password,
                )
              )
            }.onFailure { ex ->
              error = context.getString(
                R.string.cloud_error_connect,
                ex.message ?: ex.javaClass.simpleName,
              )
            }
          }
        },
      ) {
        Text(stringResource(R.string.cloud_connect), color = FmTeal, fontWeight = FontWeight.SemiBold)
      }
    },
    dismissButton = {
      TextButton(enabled = !connecting, onClick = onDismiss) {
        Text(stringResource(R.string.cloud_cancel), color = FmTextSecondary)
      }
    },
  )
}

internal fun providerLabelRes(provider: CloudProvider): Int = when (provider) {
  CloudProvider.Dropbox -> R.string.cloud_provider_dropbox
  CloudProvider.GoogleDrive -> R.string.cloud_provider_gdrive
  CloudProvider.OneDrive -> R.string.cloud_provider_onedrive
  CloudProvider.Box -> R.string.cloud_provider_box
  CloudProvider.Nextcloud -> R.string.cloud_provider_nextcloud
  CloudProvider.PCloud -> R.string.cloud_provider_pcloud
  CloudProvider.Yandex -> R.string.cloud_provider_yandex
}
