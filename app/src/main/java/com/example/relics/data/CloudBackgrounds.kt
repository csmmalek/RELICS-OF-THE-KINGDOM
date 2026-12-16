package com.example.relics.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * خلفيات اللعب السحابية: لا تُضمَّن في الـ APK ولا تُنزَّل تلقائياً. تُنزَّل فقط بزر «تنزيل الموارد» في الإعدادات.
 * الصورة تتغير كل [LEVELS_PER_BG] مرحلة. عند فشل التنزيل تبقى الخلفية المضمّنة الاحتياطية.
 */
object CloudBackgrounds {
    const val BASE_URL =
        "https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/cloud-assets/backgrounds/"
    const val COUNT = 15
    const val LEVELS_PER_BG = 15

    fun indexForLevel(level: Int): Int =
        ((level - 1).coerceAtLeast(0) / LEVELS_PER_BG) % COUNT + 1

    private fun fileFor(context: Context, index: Int): File =
        File(File(context.filesDir, "cloud_bg").apply { mkdirs() }, "bg_%02d.jpg".format(index))

    private fun decode(file: File): Bitmap? = try {
        BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
        })
    } catch (_: Throwable) { null }

    private fun isCached(file: File) = file.exists() && file.length() > 10_000

    /** عدد الخلفيات المحمّلة على الجهاز. */
    fun cachedCount(context: Context): Int {
        val app = context.applicationContext
        return (1..COUNT).count { isCached(fileFor(app, it)) }
    }

    /** يقرأ الخلفية من الجهاز فقط. لا يتصل بالإنترنت أبداً؛ null إن لم تكن محمّلة. */
    suspend fun loadCached(context: Context, index: Int): Bitmap? = withContext(Dispatchers.IO) {
        val file = fileFor(context.applicationContext, index)
        if (!isCached(file)) return@withContext null
        decode(file) ?: run { file.delete(); null }
    }

    private fun download(context: Context, index: Int): Boolean {
        val file = fileFor(context.applicationContext, index)
        val tmp = File(file.parentFile, file.name + ".part")
        return try {
            val conn = (URL("%sbg_%02d.jpg".format(BASE_URL, index)).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000; readTimeout = 15000
            }
            try {
                if (conn.responseCode != 200) return false
                conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            } finally {
                conn.disconnect()
            }
            if (tmp.length() < 10_000) { tmp.delete(); return false }
            tmp.renameTo(file)
        } catch (_: Throwable) {
            tmp.delete(); false
        }
    }

    /**
     * ينزّل كل الخلفيات الناقصة. يُستدعى فقط من زر «تنزيل الموارد» في الإعدادات.
     * [onProgress] يُستدعى بعدد الخلفيات المحمّلة بعد كل خلفية. يعيد true إن اكتملت كلها.
     */
    suspend fun downloadAll(context: Context, onProgress: (Int) -> Unit): Boolean = withContext(Dispatchers.IO) {
        var allOk = true
        for (i in 1..COUNT) {
            if (!isCached(fileFor(context.applicationContext, i)) && !download(context, i)) allOk = false
            onProgress(cachedCount(context))
        }
        allOk
    }
}
