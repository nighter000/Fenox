package com.local.filemanager.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class CloudProvider(val supportsDirectWebDav: Boolean, val defaultHintUrl: String) {
  Dropbox(false, "https://"),
  GoogleDrive(false, "https://"),
  OneDrive(false, "https://"),
  Box(false, "https://dav.box.com/dav"),
  Nextcloud(true, "https://cloud.example.com/remote.php/dav/files/USERNAME/"),
  PCloud(true, "https://webdav.pcloud.com/"),
  Yandex(true, "https://webdav.yandex.com/"),
}

enum class CloudAccountType { WebDav, SafTree }

data class CloudAccount(
  val id: String = UUID.randomUUID().toString(),
  val provider: CloudProvider,
  val displayName: String,
  val type: CloudAccountType,
  /** WebDAV base URL (for WebDav accounts) or Android SAF tree URI string (for SafTree accounts). */
  val endpoint: String,
  val username: String = "",
  val password: String = "",
)

/**
 * Local-only store for connected cloud locations. No data leaves the device
 * except when the user explicitly connects to or browses their WebDAV server.
 */
class CloudStore private constructor(context: Context) {

  private val prefs = context.applicationContext
    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _accounts = MutableStateFlow(readAccounts())
  val accounts: StateFlow<List<CloudAccount>> = _accounts.asStateFlow()

  fun addAccount(account: CloudAccount) {
    val updated = _accounts.value + account
    writeAccounts(updated)
    _accounts.value = updated
  }

  fun removeAccount(id: String) {
    val updated = _accounts.value.filterNot { it.id == id }
    if (updated.size == _accounts.value.size) return
    writeAccounts(updated)
    _accounts.value = updated
  }

  fun findAccount(id: String): CloudAccount? =
    _accounts.value.firstOrNull { it.id == id }

  private fun readAccounts(): List<CloudAccount> {
    val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val id = obj.optString("id")
          val endpoint = obj.optString("endpoint")
          if (id.isEmpty() || endpoint.isEmpty()) continue
          val provider = CloudProvider.entries.firstOrNull { it.name == obj.optString("provider") }
            ?: CloudProvider.Nextcloud
          val type = CloudAccountType.entries.firstOrNull { it.name == obj.optString("type") }
            ?: CloudAccountType.WebDav
          add(
            CloudAccount(
              id = id,
              provider = provider,
              displayName = obj.optString("displayName").ifBlank { provider.name },
              type = type,
              endpoint = endpoint,
              username = obj.optString("username"),
              password = obj.optString("password"),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun writeAccounts(list: List<CloudAccount>) {
    val array = JSONArray()
    for (account in list) {
      array.put(
        JSONObject()
          .put("id", account.id)
          .put("provider", account.provider.name)
          .put("displayName", account.displayName)
          .put("type", account.type.name)
          .put("endpoint", account.endpoint)
          .put("username", account.username)
          .put("password", account.password)
      )
    }
    prefs.edit().putString(KEY_ACCOUNTS, array.toString()).apply()
  }

  companion object {
    private const val PREFS_NAME = "fm_cloud"
    private const val KEY_ACCOUNTS = "accounts"

    @Volatile private var instance: CloudStore? = null

    fun get(context: Context): CloudStore =
      instance ?: synchronized(this) {
        instance ?: CloudStore(context).also { instance = it }
      }
  }
}
