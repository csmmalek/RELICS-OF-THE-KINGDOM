package com.example.relics.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

enum class AlbumDownloadPhase {
    IDLE,
    DOWNLOADING,
    VERIFYING,
    READY,
    FAILED
}

@Immutable
data class AlbumDownloadState(
    val phase: AlbumDownloadPhase = AlbumDownloadPhase.IDLE,
    val totalFiles: Int = 0,
    val completedFiles: Int = 0,
    val totalBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val currentFile: String = "",
    val errorMessage: String? = null
) {
    val progressFraction: Float
        get() = when {
            phase == AlbumDownloadPhase.READY -> 1f
            totalBytes > 0L -> (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            totalFiles > 0 -> (completedFiles.toFloat() / totalFiles.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
}

@Serializable
data class AlbumManifestEntry(
    val path: String,
    val relativePath: String,
    val bytes: Long,
    val sha256: String
)

@Serializable
data class AlbumManifestDoc(
    val seasonId: String = RelicsAlbumCatalog.SEASON_ID,
    val version: Int = 1,
    val totalAssets: Int = 0,
    val assets: List<AlbumManifestEntry> = emptyList()
)

class AlbumAssetLoader(context: Context) {
    companion object {
        /** صور بطاقات الألبوم لا تُضمَّن في الـ APK؛ تُنزَّل من هنا عند دخول الألبوم. */
        const val CLOUD_BASE_URL =
            "https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/cloud-assets/relics_album"
    }

    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val cacheRoot = File(appContext.filesDir, "relics_album_cache/v2")
    private val readyMarker = File(cacheRoot, ".verified_v2")
    private val bitmapCache = ConcurrentHashMap<String, ImageBitmap>()

    private val _state = MutableStateFlow(AlbumDownloadState())
    val state: StateFlow<AlbumDownloadState> = _state.asStateFlow()

    @Volatile
    private var cachedManifest: AlbumManifestDoc? = null

    fun loadManifest(): AlbumManifestDoc {
        cachedManifest?.let { return it }
        val raw = appContext.assets.open("relics_album/ASSET_MANIFEST.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return json.decodeFromString<AlbumManifestDoc>(raw).also { cachedManifest = it }
    }

    fun isEventPackageReady(): Boolean {
        if (!readyMarker.exists()) return false
        val manifest = runCatching { loadManifest() }.getOrNull() ?: return false
        return manifest.assets.isNotEmpty() && manifest.assets.all { entry ->
            val target = File(cacheRoot, entry.relativePath)
            target.exists() && target.length() == entry.bytes
        }
    }

    /** يتحقق من الجهاز فقط (دون إنترنت): إن كانت الحزمة محمّلة سابقاً تصير الحالة READY. */
    fun refreshReadyState() {
        if (_state.value.phase == AlbumDownloadPhase.DOWNLOADING) return
        val ready = runCatching { isEventPackageReady() }.getOrDefault(false)
        if (ready) {
            val manifest = loadManifest()
            val total = manifest.assets.sumOf { it.bytes }
            _state.value = AlbumDownloadState(
                phase = AlbumDownloadPhase.READY,
                totalFiles = manifest.assets.size,
                completedFiles = manifest.assets.size,
                totalBytes = total,
                downloadedBytes = total
            )
        } else if (_state.value.phase == AlbumDownloadPhase.READY) {
            _state.value = AlbumDownloadState()
        }
    }

    suspend fun ensureEventAssetsDownloaded(remoteBaseUrl: String? = CLOUD_BASE_URL): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val manifest = loadManifest()
                val entries = manifest.assets
                val totalBytes = entries.sumOf { it.bytes }

                if (isEventPackageReady()) {
                    _state.value = AlbumDownloadState(
                        phase = AlbumDownloadPhase.READY,
                        totalFiles = entries.size,
                        completedFiles = entries.size,
                        totalBytes = totalBytes,
                        downloadedBytes = totalBytes,
                        currentFile = ""
                    )
                    return@runCatching true
                }

                cacheRoot.mkdirs()
                if (readyMarker.exists()) readyMarker.delete()

                var completedFiles = 0
                var downloadedBytes = 0L

                _state.value = AlbumDownloadState(
                    phase = AlbumDownloadPhase.DOWNLOADING,
                    totalFiles = entries.size,
                    completedFiles = 0,
                    totalBytes = totalBytes,
                    downloadedBytes = 0L,
                    currentFile = entries.firstOrNull()?.relativePath.orEmpty()
                )

                val cleanRemote = remoteBaseUrl?.trim()?.trimEnd('/')?.takeIf {
                    it.startsWith("http://", true) || it.startsWith("https://", true)
                }

                for (entry in entries) {
                    val outFile = File(cacheRoot, entry.relativePath)
                    outFile.parentFile?.mkdirs()

                    if (outFile.exists() && outFile.length() == entry.bytes && sha256Of(outFile) == entry.sha256) {
                        completedFiles++
                        downloadedBytes += entry.bytes
                        _state.value = AlbumDownloadState(
                            phase = AlbumDownloadPhase.DOWNLOADING,
                            totalFiles = entries.size,
                            completedFiles = completedFiles,
                            totalBytes = totalBytes,
                            downloadedBytes = downloadedBytes,
                            currentFile = entry.relativePath
                        )
                        continue
                    }

                    val tmpFile = File(outFile.parentFile, "${outFile.name}.part")
                    // 1) الملفات المضمّنة في الـ APK (أيقونات/إطارات/حزم/أصوات) تُنسخ فوراً.
                    var fetched = runCatching {
                        appContext.assets.open(entry.path).use { stream ->
                            copyAndVerify(stream, tmpFile, entry.sha256)
                        }
                    }.getOrDefault(false)

                    // 2) الملفات غير المضمّنة (صور البطاقات) تُنزَّل من السحابة مع إعادة محاولة.
                    if (!fetched && cleanRemote != null) {
                        var attempt = 0
                        while (!fetched && attempt < 3) {
                            attempt++
                            fetched = runCatching {
                                val url = URL("$cleanRemote/${entry.relativePath}")
                                val conn = (url.openConnection() as HttpURLConnection).apply {
                                    connectTimeout = 10_000
                                    readTimeout = 30_000
                                }
                                try {
                                    if (conn.responseCode !in 200..299) {
                                        false
                                    } else {
                                        conn.inputStream.use { stream ->
                                            copyAndVerify(stream, tmpFile, entry.sha256)
                                        }
                                    }
                                } finally {
                                    conn.disconnect()
                                }
                            }.getOrDefault(false)
                            if (!fetched) tmpFile.delete()
                        }
                    }

                    if (!fetched) {
                        tmpFile.delete()
                        throw IllegalStateException("Download failed or checksum mismatch: ${entry.relativePath}")
                    }

                    if (outFile.exists()) outFile.delete()
                    if (!tmpFile.renameTo(outFile)) {
                        tmpFile.copyTo(outFile, overwrite = true)
                        tmpFile.delete()
                    }

                    completedFiles++
                    downloadedBytes += entry.bytes
                    _state.value = AlbumDownloadState(
                        phase = AlbumDownloadPhase.DOWNLOADING,
                        totalFiles = entries.size,
                        completedFiles = completedFiles,
                        totalBytes = totalBytes,
                        downloadedBytes = downloadedBytes,
                        currentFile = entry.relativePath
                    )
                }

                _state.value = _state.value.copy(phase = AlbumDownloadPhase.VERIFYING, currentFile = "SHA-256")
                readyMarker.writeText("verified:${manifest.seasonId}:${entries.size}")

                _state.value = AlbumDownloadState(
                    phase = AlbumDownloadPhase.READY,
                    totalFiles = entries.size,
                    completedFiles = entries.size,
                    totalBytes = totalBytes,
                    downloadedBytes = totalBytes,
                    currentFile = ""
                )
                true
            }.getOrElse { err ->
                _state.value = _state.value.copy(
                    phase = AlbumDownloadPhase.FAILED,
                    errorMessage = err.message ?: "Download failed"
                )
                false
            }
        }

    fun getCachedBitmap(assetPath: String): ImageBitmap? {
        val rel = assetPath.removePrefix("relics_album/")
        bitmapCache[rel]?.let { return it }
        val file = File(cacheRoot, rel)
        if (!file.exists()) return null
        val bmp = runCatching {
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull() ?: return null
        if (bitmapCache.size > 40) {
            bitmapCache.clear()
        }
        bitmapCache[rel] = bmp
        return bmp
    }

    fun getCachedSoundFile(relativeSoundPath: String): File? {
        val f = File(cacheRoot, relativeSoundPath.removePrefix("relics_album/"))
        return f.takeIf { it.exists() }
    }

    private fun copyAndVerify(input: InputStream, dest: File, expectedSha256: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        FileOutputStream(dest).use { out ->
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
                out.write(buf, 0, read)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        return actual.equals(expectedSha256, ignoreCase = true)
    }

    private fun sha256Of(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        file.inputStream().use { inp ->
            while (true) {
                val read = inp.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
