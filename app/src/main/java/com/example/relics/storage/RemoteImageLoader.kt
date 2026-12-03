package com.example.relics.storage

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RemoteEventImageCache {
    private val memoryCache = ConcurrentHashMap<String, ImageBitmap>()
    private const val MAX_IMAGE_BYTES = 5 * 1024 * 1024

    private fun cacheFile(context: Context, url: String): File {
        val dir = File(context.cacheDir, "ota_banners").apply { mkdirs() }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(dir, "$digest.img")
    }

    suspend fun loadImage(context: Context, rawUrl: String?): ImageBitmap? {
        val url = rawUrl?.trim()?.takeIf { it.startsWith("https://", ignoreCase = true) } ?: return null
        memoryCache[url]?.let { return it }

        return withContext(Dispatchers.IO) {
            runCatching {
                val diskFile = cacheFile(context, url)
                val bytes = if (diskFile.exists() && diskFile.length() in 64L..MAX_IMAGE_BYTES.toLong()) {
                    diskFile.readBytes()
                } else {
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 7000
                        readTimeout = 9000
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode !in 200..299) return@runCatching null
                        val downloaded = conn.inputStream.use { input ->
                            val buffer = java.io.ByteArrayOutputStream()
                            val chunk = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val read = input.read(chunk)
                                if (read <= 0) break
                                total += read
                                if (total > MAX_IMAGE_BYTES) return@use null
                                buffer.write(chunk, 0, read)
                            }
                            buffer.toByteArray()
                        } ?: return@runCatching null
                        diskFile.writeBytes(downloaded)
                        downloaded
                    } finally {
                        conn.disconnect()
                    }
                }

                val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                if (decoded != null) {
                    memoryCache[url] = decoded
                }
                decoded
            }.getOrNull()
        }
    }
}

@Composable
fun rememberRemoteEventBitmap(url: String?): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = RemoteEventImageCache.loadImage(context, url)
    }
    return bitmap
}
