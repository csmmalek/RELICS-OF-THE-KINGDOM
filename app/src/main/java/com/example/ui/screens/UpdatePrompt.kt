package com.example.ui.screens

import android.content.Context
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.i18n.GameStrings
import com.example.update.AppUpdater
import com.example.update.UpdateInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun currentVersionName(context: Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
        .getOrNull() ?: "0"

/**
 * يفحص التحديث عند فتح اللعبة، ويعيد المحاولة كل 30 ثانية حتى ينجح الاتصال
 * (فتظهر الرسالة تلقائياً عند توفر الإنترنت). «لاحقاً» يؤجّل إلى التشغيل التالي.
 */
@Composable
fun UpdatePrompt(strings: GameStrings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var dismissed by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val current = currentVersionName(context)
        while (true) {
            val result = AppUpdater.check(current)
            if (result.isSuccess) {
                info = result.getOrNull()
                break
            }
            delay(30_000)
        }
    }

    val update = info
    if (update == null || dismissed) return

    fun start() {
        if (!AppUpdater.canInstall(context)) {
            message = strings.updateAllowInstall
            AppUpdater.openInstallPermissionSettings(context)
            return
        }
        message = null
        progress = 0
        scope.launch {
            val result = AppUpdater.download(context, update) { progress = it }
            progress = null
            result.onSuccess { AppUpdater.install(context, it) }
                .onFailure { message = strings.updateFailed }
        }
    }

    AlertDialog(
        onDismissRequest = { if (progress == null) dismissed = true },
        title = { Text(strings.updateTitle) },
        text = {
            Text(
                buildString {
                    append(strings.updateBody(update.version))
                    if (update.notes.isNotBlank()) append("\n\n").append(update.notes.trim())
                    progress?.let { append("\n\n").append(strings.updateDownloading(it)) }
                    message?.let { append("\n\n").append(it) }
                }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (progress == null) start() },
                enabled = progress == null,
                modifier = Modifier.testTag("update_now_button")
            ) { Text(strings.updateNow) }
        },
        dismissButton = {
            TextButton(
                onClick = { dismissed = true },
                enabled = progress == null
            ) { Text(strings.updateLater) }
        }
    )
}
