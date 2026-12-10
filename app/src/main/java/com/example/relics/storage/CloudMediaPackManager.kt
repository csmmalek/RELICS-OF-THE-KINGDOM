package com.example.relics.storage

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import java.util.concurrent.ConcurrentHashMap

/** Optional owner-provided art and audio. Nothing is fetched until the player requests it. */
object CloudMediaPackManager {
    // Only backgrounds and collection cards are remote; all game UI art is bundled.
    private const val VERSION = "v4"
    private const val SHA256 = "96c4e1c0e4d2512d516c84bbb2627de7ff14b9b28f1ee444e32cd165b653d3da"
    private const val PACK_URL = "https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/feature/cloud-media-pack/cloud-assets/game-media-v4.zip"
    data class State(val installed: Boolean = false, val downloading: Boolean = false, val progress: Int = 0, val error: String? = null)
    private val mutableState = MutableStateFlow(State())
    val state: StateFlow<State> = mutableState
    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()

    fun refresh(context: Context) {
        mutableState.value = mutableState.value.copy(installed = packDir(context).isDirectory, downloading = false, progress = 0, error = null)
    }

    fun assetFile(context: Context, relativePath: String): File? {
        if (!relativePath.matches(Regex("[A-Za-z0-9_./ -]+")) || relativePath.contains("..")) return null
        val f = File(packDir(context), "user-media-v1/$relativePath")
        return f.takeIf { it.isFile }
    }

    fun isCloudAsset(relativePath: String): Boolean =
        relativePath.startsWith("cards/") || relativePath in setOf(
            "hub/bg_castle.jpg", "ui/bg_ambient.webp", "ui/water_bg.webp"
        )

    suspend fun loadBitmap(context: Context, relativePath: String): ImageBitmap? = withContext(Dispatchers.IO) {
        bitmapCache[relativePath]?.let { return@withContext it }
        val bitmap = if (isCloudAsset(relativePath)) {
            assetFile(context, relativePath)?.let { BitmapFactory.decodeFile(it.absolutePath) }
        } else {
            runCatching { context.assets.open("user-media-v1/$relativePath").use { input -> BitmapFactory.decodeStream(input) } }.getOrNull()
        }
        bitmap?.asImageBitmap()?.also { bitmapCache[relativePath] = it }
    }

    suspend fun downloadAndInstall(context: Context) = withContext(Dispatchers.IO) {
        if (mutableState.value.downloading) return@withContext
        mutableState.value = State(downloading = true)
        val root = File(context.filesDir, "media_pack").apply { mkdirs() }
        val archive = File(root, "media-$VERSION.zip.part")
        val staging = File(root, "staging-$VERSION")
        try {
            val connection = (java.net.URL(PACK_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000; readTimeout = 60_000; instanceFollowRedirects = true
            }
            connection.inputStream.use { input ->
                val total = connection.contentLengthLong
                archive.outputStream().buffered().use { out ->
                    val buffer = ByteArray(64 * 1024); var read: Int; var count = 0L
                    while (input.read(buffer).also { read = it } >= 0) {
                        out.write(buffer, 0, read); count += read
                        mutableState.value = State(downloading = true, progress = if (total > 0) (count * 100 / total).toInt().coerceIn(0, 99) else 0)
                    }
                }
            }
            val digest = MessageDigest.getInstance("SHA-256").digest(archive.readBytes()).joinToString("") { "%02x".format(it) }
            check(digest == SHA256) { "تعذر التحقق من سلامة حزمة الموارد" }
            staging.deleteRecursively(); staging.mkdirs()
            var expanded = 0L
            ZipInputStream(archive.inputStream().buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val outFile = File(staging, entry.name).canonicalFile
                    check(outFile.path.startsWith(staging.canonicalPath + File.separator)) { "مسار غير صالح داخل الحزمة" }
                    if (entry.isDirectory) outFile.mkdirs() else {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().buffered().use { out ->
                            val buffer = ByteArray(64 * 1024); var n: Int
                            while (zip.read(buffer).also { n = it } >= 0) { expanded += n; check(expanded <= 100L * 1024 * 1024); out.write(buffer, 0, n) }
                        }
                    }
                    zip.closeEntry(); entry = zip.nextEntry
                }
            }
            val target = packDir(context); val old = File(root, "old-$VERSION")
            old.deleteRecursively(); if (target.exists()) check(target.renameTo(old))
            check(staging.renameTo(target)) { "تعذر تثبيت الموارد" }; old.deleteRecursively()
            archive.delete(); mutableState.value = State(installed = true, progress = 100)
        } catch (e: Exception) {
            archive.delete(); staging.deleteRecursively()
            mutableState.value = State(installed = packDir(context).isDirectory, error = e.message ?: "فشل تنزيل الموارد")
        }
    }

    private fun packDir(context: Context) = File(context.filesDir, "media_pack/$VERSION")
}
