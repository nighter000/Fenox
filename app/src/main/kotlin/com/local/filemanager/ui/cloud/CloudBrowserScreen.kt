package com.local.filemanager.ui.cloud

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.filemanager.R
import com.local.filemanager.data.CloudAccount
import com.local.filemanager.data.CloudAccountType
import com.local.filemanager.data.CloudItem
import com.local.filemanager.data.CloudStore
import com.local.filemanager.data.FileRepository
import com.local.filemanager.data.WebDavClient
import com.local.filemanager.data.formatDate
import com.local.filemanager.data.formatSize
import com.local.filemanager.ui.icons.BackArrowGlyph
import com.local.filemanager.ui.icons.ChevronRightGlyph
import com.local.filemanager.ui.icons.CloudProviderIcon
import com.local.filemanager.ui.icons.FileRowIcon
import com.local.filemanager.ui.icons.FolderRowIcon
import com.local.filemanager.ui.icons.fileKindFor
import com.local.filemanager.ui.theme.FmAccentRed
import com.local.filemanager.ui.theme.FmAppBar
import com.local.filemanager.ui.theme.FmAppBarContent
import com.local.filemanager.ui.theme.FmBreadcrumbBg
import com.local.filemanager.ui.theme.FmDivider
import com.local.filemanager.ui.theme.FmScreenBg
import com.local.filemanager.ui.theme.FmTeal
import com.local.filemanager.ui.theme.FmTextPrimary
import com.local.filemanager.ui.theme.FmTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class CloudPathStep(val label: String, val uri: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudBrowserScreen(
  cloudStore: CloudStore,
  accountId: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val account = remember(accountId) { cloudStore.findAccount(accountId) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  if (account == null) {
    LaunchedEffect(Unit) { onBack() }
    return
  }

  val pathStack = remember(account.id) {
    val rootUri = if (account.type == CloudAccountType.SafTree) {
      val tree = Uri.parse(account.endpoint)
      DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree)).toString()
    } else {
      account.endpoint
    }
    mutableStateListOf(CloudPathStep(account.displayName, rootUri))
  }

  val currentStep = pathStack.last()
  var items by remember { mutableStateOf<List<CloudItem>>(emptyList()) }
  var loading by remember { mutableStateOf(true) }
  var downloading by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  suspend fun loadCurrent() {
    loading = true
    error = null
    val result = withContext(Dispatchers.IO) {
      if (account.type == CloudAccountType.WebDav) {
        WebDavClient.listDirectory(currentStep.uri, account.username, account.password)
      } else {
        listSafDirectory(context, account.endpoint, currentStep.uri)
      }
    }
    loading = false
    result.onSuccess { items = it }
      .onFailure { ex ->
        items = emptyList()
        error = ex.message ?: ex.javaClass.simpleName
      }
  }

  LaunchedEffect(currentStep.uri) { loadCurrent() }

  fun stepBack() {
    if (pathStack.size > 1) {
      pathStack.removeAt(pathStack.lastIndex)
    } else {
      onBack()
    }
  }

  BackHandler { stepBack() }

  Scaffold(
    modifier = modifier,
    containerColor = FmScreenBg,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = currentStep.label,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(onClick = ::stepBack) { BackArrowGlyph() }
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
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(FmBreadcrumbBg)
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CloudProviderIcon(account.provider, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        pathStack.forEachIndexed { index, step ->
          if (index > 0) {
            ChevronRightGlyph(tint = FmTextSecondary)
          }
          Text(
            text = step.label,
            fontSize = 13.5.sp,
            fontWeight = if (index == pathStack.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
            color = if (index == pathStack.lastIndex) FmTextPrimary else FmTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
              .clickable {
                while (pathStack.size > index + 1) pathStack.removeAt(pathStack.lastIndex)
              }
              .padding(horizontal = 4.dp),
          )
        }
      }
      if (downloading) {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth(),
          color = FmTeal,
        )
      }
      HorizontalDivider(color = FmDivider)

      when {
        loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = FmTeal, strokeWidth = 3.dp)
          }
        }
        error != null -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.cloud_error_connect, error.orEmpty()),
              fontSize = 14.5.sp,
              color = FmAccentRed,
            )
          }
        }
        items.isEmpty() -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = stringResource(R.string.cloud_empty_folder),
              fontSize = 15.sp,
              color = FmTextSecondary,
            )
          }
        }
        else -> {
          LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items, key = { it.uri }) { item ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(enabled = !downloading) {
                    if (item.isDirectory) {
                      pathStack.add(CloudPathStep(item.name, item.uri))
                    } else if (account.type == CloudAccountType.SafTree) {
                      openSafFile(context, item)
                    } else {
                      downloading = true
                      scope.launch {
                        val dlDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        val result = withContext(Dispatchers.IO) {
                          WebDavClient.downloadFile(
                            itemUrl = item.uri,
                            fileName = item.name,
                            username = account.username,
                            password = account.password,
                            destinationDir = dlDir,
                          )
                        }
                        downloading = false
                        result.onSuccess { saved ->
                          FileRepository(context).notifyFilesChanged(listOf(saved.absolutePath))
                          snackbarHostState.showSnackbar(
                            context.getString(R.string.cloud_download_done, saved.name)
                          )
                        }.onFailure { ex ->
                          snackbarHostState.showSnackbar(
                            context.getString(
                              R.string.cloud_download_failed,
                              ex.message ?: ex.javaClass.simpleName,
                            )
                          )
                        }
                      }
                    }
                  }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (item.isDirectory) {
                  FolderRowIcon(modifier = Modifier.size(44.dp))
                } else {
                  FileRowIcon(modifier = Modifier.size(44.dp), kind = fileKindFor(item.name))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.name,
                    fontSize = 15.5.sp,
                    color = FmTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(2.dp))
                  Row(modifier = Modifier.fillMaxWidth()) {
                    if (!item.isDirectory) {
                      Text(
                        text = formatSize(item.sizeBytes),
                        fontSize = 12.5.sp,
                        color = FmTextSecondary,
                      )
                      Spacer(Modifier.width(10.dp))
                    }
                    if (item.lastModifiedMs > 0L) {
                      Text(
                        text = formatDate(item.lastModifiedMs),
                        fontSize = 12.5.sp,
                        color = FmTextSecondary,
                      )
                    }
                  }
                }
              }
              HorizontalDivider(color = FmDivider)
            }
          }
        }
      }
    }
  }
}

private fun listSafDirectory(context: Context, treeUriStr: String, parentDocUriStr: String): Result<List<CloudItem>> =
  runCatching {
    val treeUri = Uri.parse(treeUriStr)
    val parentDocUri = Uri.parse(parentDocUriStr)
    val parentDocId = DocumentsContract.getDocumentId(parentDocUri)
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
    val projection = arrayOf(
      DocumentsContract.Document.COLUMN_DOCUMENT_ID,
      DocumentsContract.Document.COLUMN_DISPLAY_NAME,
      DocumentsContract.Document.COLUMN_MIME_TYPE,
      DocumentsContract.Document.COLUMN_SIZE,
      DocumentsContract.Document.COLUMN_LAST_MODIFIED,
    )
    val list = ArrayList<CloudItem>()
    context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
      val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
      val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
      val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
      val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
      val modCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
      while (cursor.moveToNext()) {
        val docId = cursor.getString(idCol) ?: continue
        val name = cursor.getString(nameCol) ?: continue
        val mime = if (cursor.isNull(mimeCol)) null else cursor.getString(mimeCol)
        val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
        val size = if (cursor.isNull(sizeCol)) 0L else cursor.getLong(sizeCol)
        val mod = if (cursor.isNull(modCol)) 0L else cursor.getLong(modCol)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        list += CloudItem(
          name = name,
          uri = docUri.toString(),
          isDirectory = isDir,
          sizeBytes = if (isDir) 0L else size.coerceAtLeast(0L),
          lastModifiedMs = mod,
          mimeType = mime,
        )
      }
    }
    list.sortedWith(
      compareByDescending<CloudItem> { it.isDirectory }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
    )
  }

private fun openSafFile(context: Context, item: CloudItem) {
  runCatching {
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(Uri.parse(item.uri), item.mimeType ?: "*/*")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.open_with_title)))
  }
}
