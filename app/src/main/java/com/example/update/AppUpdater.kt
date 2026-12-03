package com.example.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** إصدار أحدث منشور على GitHub مع رابط ملف APK. */
data class UpdateInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val sizeBytes: Long
)

/** يفحص آخر إصدار منشور، ينزّله، ويسلّمه لمثبّت أندرويد. */
object AppUpdater {

    const val RELEASES_API = "https://api.github.com/repos/csmmalek/RELICS-OF-THE-KINGDOM/releases?per_page=15"

    /**
     * يرجع Result.success(null) إن كان الإصدار الحالي هو الأحدث،
     * و Result.failure إن تعذّر الاتصال (ليُعاد الفحص لاحقاً عند توفر الإنترنت).
     */
    suspend fun check(currentVersion: String): Result<UpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "RelicsOfTheKingdom")
            }
            try {
                check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
                parse(conn.inputStream.bufferedReader().use { it.readText() }, currentVersion)
            } finally {
                conn.disconnect()
            }
        }
    }

    /** يختار أعلى إصدار (v1.2.3) أحدث من الحالي ويحمل ملف APK. */
    fun parse(json: String, currentVersion: String): UpdateInfo? {
        val list = if (json.trimStart().startsWith("[")) JSONArray(json) else JSONArray().put(JSONObject(json))
        var best: UpdateInfo? = null
        for (k in 0 until list.length()) {
            val o = list.getJSONObject(k)
            if (o.optBoolean("draft")) continue
            val tag = o.optString("tag_name", "")
            if (!Regex("v\\d+(\\.\\d+)*").matches(tag)) continue
            val version = tag.substring(1)
            if (!isNewer(version, currentVersion)) continue
            if (best != null && !isNewer(version, best.version)) continue
            val assets = o.optJSONArray("assets") ?: continue
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val url = a.optString("browser_download_url", "")
                if (a.optString("name", "").endsWith(".apk") && url.startsWith("https://")) {
                    best = UpdateInfo(version, o.optString("body", ""), url, a.optLong("size", 0))
                    break
                }
            }
        }
        return best
    }

    /** مقارنة رقمية لـ x.y.z؛ أي جزء غير رقمي يُعدّ صفراً. */
    fun isNewer(remote: String, local: String): Boolean {
        val r = remote.split(".")
        val l = local.split(".")
        for (i in 0 until maxOf(r.size, l.size)) {
            val a = r.getOrNull(i)?.filter(Char::isDigit)?.toIntOrNull() ?: 0
            val b = l.getOrNull(i)?.filter(Char::isDigit)?.toIntOrNull() ?: 0
            if (a != b) return a > b
        }
        return false
    }

    /** ينزّل الملف إلى الذاكرة المؤقتة مع نسبة التقدم (0..100). */
    suspend fun download(context: Context, info: UpdateInfo, onProgress: (Int) -> Unit): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "updates").apply { mkdirs() }
                dir.listFiles()?.forEach { it.delete() }
                val part = File(dir, "update.part")
                val apk = File(dir, "game-${info.version}.apk")
                val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "RelicsOfTheKingdom")
                }
                try {
                    check(conn.responseCode == 200) { "HTTP ${conn.responseCode}" }
                    val total = conn.contentLengthLong.takeIf { it > 0 } ?: info.sizeBytes
                    var done = 0L
                    var last = -1
                    conn.inputStream.use { input ->
                        part.outputStream().use { out ->
                            val buf = ByteArray(32 * 1024)
                            while (true) {
                                val n = input.read(buf)
                                if (n <= 0) break
                                out.write(buf, 0, n)
                                done += n
                                val p = if (total > 0) (done * 100 / total).toInt() else 0
                                if (p != last) {
                                    last = p
                                    onProgress(p)
                                }
                            }
                        }
                    }
                    check(total <= 0 || done == total) { "incomplete download" }
                } finally {
                    conn.disconnect()
                }
                check(part.renameTo(apk)) { "rename failed" }
                apk
            }
        }

    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    /** يفتح شاشة السماح بالتثبيت من هذا التطبيق (أول مرة فقط). */
    fun openInstallPermissionSettings(context: Context) {
        context.startActivity(
            Intent(
                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                android.net.Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.update", apk)
        context.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
