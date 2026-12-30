package com.local.filemanager.data

import android.util.Base64
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class CloudItem(
  val name: String,
  /** Full WebDAV URL or SAF document URI string. */
  val uri: String,
  val isDirectory: Boolean,
  val sizeBytes: Long,
  val lastModifiedMs: Long,
  val mimeType: String? = null,
)

/**
 * Lightweight WebDAV client built on standard [HttpURLConnection] and [XmlPullParser]
 * (no extra network libraries or trackers). Supports Nextcloud, OwnCloud, Yandex Disk,
 * pCloud, Box WebDAV, and any standard WebDAV server.
 */
object WebDavClient {
  private const val CONNECT_TIMEOUT_MS = 15_000
  private const val READ_TIMEOUT_MS = 25_000

  private const val PROPFIND_BODY = """<?xml version="1.0" encoding="utf-8" ?>
<d:propfind xmlns:d="DAV:">
  <d:prop>
    <d:resourcetype/>
    <d:displayname/>
    <d:getcontentlength/>
    <d:getlastmodified/>
    <d:getcontenttype/>
  </d:prop>
</d:propfind>"""

  fun isValidUrl(raw: String): Boolean {
    val trimmed = raw.trim()
    return (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)) &&
      runCatching { URI(trimmed).host != null }.getOrDefault(false)
  }

  /** Tests connectivity by running a depth-0 PROPFIND on [url]. */
  fun testConnection(url: String, username: String, password: String): Result<Unit> =
    runCatching {
      val normalized = if (url.endsWith('/')) url else "$url/"
      val conn = openConnection(normalized, "PROPFIND", username, password)
      try {
        conn.setRequestProperty("Depth", "0")
        conn.setRequestProperty("Content-Type", "application/xml; charset=utf-8")
        conn.doOutput = true
        conn.outputStream.use { it.write(PROPFIND_BODY.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code !in 200..299 && code != 207) {
          throw IllegalStateException("HTTP $code ${conn.responseMessage.orEmpty()}".trim())
        }
      } finally {
        conn.disconnect()
      }
    }

  /** Lists direct children of [folderUrl] via WebDAV PROPFIND (Depth: 1). */
  fun listDirectory(folderUrl: String, username: String, password: String): Result<List<CloudItem>> =
    runCatching {
      val normalized = if (folderUrl.endsWith('/')) folderUrl else "$folderUrl/"
      val conn = openConnection(normalized, "PROPFIND", username, password)
      try {
        conn.setRequestProperty("Depth", "1")
        conn.setRequestProperty("Content-Type", "application/xml; charset=utf-8")
        conn.doOutput = true
        conn.outputStream.use { it.write(PROPFIND_BODY.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code !in 200..299 && code != 207) {
          throw IllegalStateException("HTTP $code ${conn.responseMessage.orEmpty()}".trim())
        }
        val items = conn.inputStream.use { parsePropfind(it, normalized) }
        items.sortedWith(
          compareByDescending<CloudItem> { it.isDirectory }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        )
      } finally {
        conn.disconnect()
      }
    }

  /** Downloads [itemUrl] into [destinationDir] without overwriting existing files. */
  fun downloadFile(
    itemUrl: String,
    fileName: String,
    username: String,
    password: String,
    destinationDir: File,
  ): Result<File> = runCatching {
    if (!destinationDir.exists()) destinationDir.mkdirs()
    val target = FileOperations.uniqueDestination(destinationDir, fileName, isDirectory = false)
    val conn = openConnection(itemUrl, "GET", username, password)
    try {
      val code = conn.responseCode
      if (code !in 200..299) {
        throw IllegalStateException("HTTP $code ${conn.responseMessage.orEmpty()}".trim())
      }
      BufferedInputStream(conn.inputStream).use { input ->
        FileOutputStream(target).use { output ->
          val buffer = ByteArray(16 * 1024)
          while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            output.write(buffer, 0, read)
          }
        }
      }
      target
    } catch (e: Exception) {
      runCatching { target.delete() }
      throw e
    } finally {
      conn.disconnect()
    }
  }

  private fun openConnection(url: String, method: String, username: String, password: String): HttpURLConnection {
    val conn = URL(url).openConnection() as HttpURLConnection
    conn.requestMethod = method
    conn.connectTimeout = CONNECT_TIMEOUT_MS
    conn.readTimeout = READ_TIMEOUT_MS
    conn.instanceFollowRedirects = true
    if (username.isNotEmpty() || password.isNotEmpty()) {
      val token = Base64.encodeToString("$username:$password".toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
      conn.setRequestProperty("Authorization", "Basic $token")
    }
    return conn
  }

  private fun parsePropfind(stream: InputStream, requestUrl: String): List<CloudItem> {
    val baseUri = URI(requestUrl)
    val basePathNormalized = normalizePath(baseUri.rawPath)
    val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
    val parser = factory.newPullParser()
    parser.setInput(stream, "UTF-8")

    val results = ArrayList<CloudItem>()
    var inResponse = false
    var inResourceType = false
    var currentTag = ""
    var href = ""
    var displayName = ""
    var contentLength = 0L
    var lastModified = 0L
    var contentType: String? = null
    var isDir = false

    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
      when (event) {
        XmlPullParser.START_TAG -> {
          val name = parser.name?.lowercase(Locale.ROOT).orEmpty()
          currentTag = name
          when (name) {
            "response" -> {
              inResponse = true
              href = ""
              displayName = ""
              contentLength = 0L
              lastModified = 0L
              contentType = null
              isDir = false
            }
            "resourcetype" -> if (inResponse) inResourceType = true
            "collection" -> if (inResponse && inResourceType) isDir = true
          }
        }
        XmlPullParser.TEXT -> {
          if (inResponse) {
            val text = parser.text?.trim().orEmpty()
            if (text.isNotEmpty()) {
              when (currentTag) {
                "href" -> if (href.isEmpty()) href = text
                "displayname" -> if (displayName.isEmpty()) displayName = text
                "getcontentlength" -> contentLength = text.toLongOrNull() ?: 0L
                "getlastmodified" -> lastModified = parseHttpDate(text)
                "getcontenttype" -> contentType = text
              }
            }
          }
        }
        XmlPullParser.END_TAG -> {
          val name = parser.name?.lowercase(Locale.ROOT).orEmpty()
          if (name == "resourcetype") inResourceType = false
          if (name == "response" && inResponse) {
            inResponse = false
            if (href.isNotEmpty()) {
              val resolved = runCatching { baseUri.resolve(href) }.getOrNull()
              if (resolved != null) {
                val itemPathNorm = normalizePath(resolved.rawPath)
                if (itemPathNorm != basePathNormalized) {
                  val fallbackName = itemPathNorm.trimEnd('/').substringAfterLast('/')
                    .let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
                  val finalName = displayName.ifBlank { fallbackName }
                  if (finalName.isNotEmpty()) {
                    val fullUrl = resolved.toString().let { u ->
                      if (isDir && !u.endsWith('/')) "$u/" else u
                    }
                    results += CloudItem(
                      name = finalName,
                      uri = fullUrl,
                      isDirectory = isDir,
                      sizeBytes = if (isDir) 0L else contentLength.coerceAtLeast(0L),
                      lastModifiedMs = lastModified,
                      mimeType = contentType,
                    )
                  }
                }
              }
            }
          }
          currentTag = ""
        }
      }
      event = parser.next()
    }
    return results
  }

  private fun normalizePath(path: String?): String {
    if (path.isNullOrEmpty()) return "/"
    val decoded = runCatching { URLDecoder.decode(path, "UTF-8") }.getOrDefault(path)
    return if (decoded.endsWith('/')) decoded else "$decoded/"
  }

  private fun parseHttpDate(value: String): Long {
    val formats = arrayOf(
      "EEE, dd MMM yyyy HH:mm:ss z",
      "yyyy-MM-dd'T'HH:mm:ss'Z'",
      "yyyy-MM-dd'T'HH:mm:ssXXX",
    )
    for (pattern in formats) {
      val parsed = runCatching {
        SimpleDateFormat(pattern, Locale.US).apply {
          timeZone = TimeZone.getTimeZone("GMT")
        }.parse(value)?.time
      }.getOrNull()
      if (parsed != null) return parsed
    }
    return 0L
  }
}
