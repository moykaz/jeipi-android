package io.element.android.features.home.impl

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val VERSION_URL = "https://jeipi.com/update/version.json"
private const val PREFS = "jeipi_update"
private const val KEY_LAST_CHECK = "last_check"
private const val DAY_MS = 24L * 60 * 60 * 1000

private data class UpdateInfo(val latest: String, val url: String, val force: Boolean)

private fun parseVersion(v: String): List<Int> =
    v.split('.').map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

private fun isNewer(latest: String, current: String): Boolean {
    val a = parseVersion(latest)
    val b = parseVersion(current)
    for (i in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrElse(i) { 0 }
        val y = b.getOrElse(i) { 0 }
        if (x != y) return x > y
    }
    return false
}

private fun fetchUpdate(): UpdateInfo? = try {
    val c = URL(VERSION_URL).openConnection() as HttpURLConnection
    c.connectTimeout = 3000
    c.readTimeout = 3000
    try {
        if (c.responseCode != 200) {
            null
        } else {
            val j = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            UpdateInfo(j.getString("latest"), j.getString("url"), j.optBoolean("force", false))
        }
    } finally {
        c.disconnect()
    }
} catch (e: Exception) {
    null
}

@Composable
fun UpdateCheckDialog(forceCheck: Boolean = false) {
    val context = LocalContext.current
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (!forceCheck && now - prefs.getLong(KEY_LAST_CHECK, 0L) < DAY_MS) return@LaunchedEffect
        val current = withContext(Dispatchers.IO) {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        }
        val result = withContext(Dispatchers.IO) { fetchUpdate() }
        if (result != null) {
            val newer = isNewer(result.latest, current)
            if (!(newer && result.force)) {
                prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
            }
            if (newer) info = result
        }
    }

    val update = info
    if (update != null && (!dismissed || update.force)) {
        AlertDialog(
            onDismissRequest = { if (!update.force) dismissed = true },
            title = { Text("Доступно обновление JeiPi") },
            text = {
                Text(
                    if (update.force) {
                        "Эта версия больше не поддерживается. Установите версию ${update.latest}, чтобы продолжить."
                    } else {
                        "Вышла новая версия ${update.latest}. Рекомендуем обновиться."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(update.url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                ) { Text("Скачать") }
            },
            dismissButton = if (update.force) {
                null
            } else {
                { TextButton(onClick = { dismissed = true }) { Text("Позже") } }
            },
        )
    }
}
