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
 * خلفيات اللعب السحابية: لا تُضمَّن في الـ APK، تُنزَّل عند الوصول للمرحلة وتُخزَّن محلياً.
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

    /** يعيد الصورة من الكاش أو ينزّلها؛ null إن تعذر (بلا إنترنت). */
    suspend fun load(context: Context, index: Int): Bitmap? = withContext(Dispatchers.IO) {
        val file = fileFor(context.applicationContext, index)
        if (file.exists() && file.length() > 10_000) {
            decode(file)?.let { return@withContext it }
            file.delete()
        }
        val tmp = File(file.parentFile, file.name + ".part")
        try {
            val conn = (URL("%sbg_%02d.jpg".format(BASE_URL, index)).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000; readTimeout = 15000
            }
            if (conn.responseCode != 200) { conn.disconnect(); return@withContext null }
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            conn.disconnect()
            if (tmp.length() < 10_000) { tmp.delete(); return@withContext null }
            tmp.renameTo(file)
            decode(file)
        } catch (_: Throwable) {
            tmp.delete(); null
        }
    }

    /** تنزيل مسبق بدون فك الترميز. */
    suspend fun prefetch(context: Context, index: Int) {
        val file = fileFor(context.applicationContext, index)
        if (!file.exists()) load(context, index)?.recycle()
    }
}
