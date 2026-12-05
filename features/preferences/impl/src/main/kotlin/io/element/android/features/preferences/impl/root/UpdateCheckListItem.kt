package io.element.android.features.preferences.impl.root

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.libraries.designsystem.components.list.ListItemContent
import io.element.android.libraries.designsystem.theme.components.IconSource
import io.element.android.libraries.designsystem.theme.components.ListItem
import io.element.android.libraries.designsystem.theme.components.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private fun parseVersionParts(v: String): List<Int> =
    v.split('.').map { part -> part.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }

private fun isNewerVersion(latest: String, current: String): Boolean {
    val a = parseVersionParts(latest)
    val b = parseVersionParts(current)
    for (i in 0 until maxOf(a.size, b.size)) {
        val x = a.getOrElse(i) { 0 }
        val y = b.getOrElse(i) { 0 }
        if (x != y) return x > y
    }
    return false
}

private fun fetchLatest(): Pair<String, String>? = try {
    val c = URL("https://jeipi.com/update/version.json").openConnection() as HttpURLConnection
    c.connectTimeout = 3000
    c.readTimeout = 3000
    try {
        if (c.responseCode != 200) {
            null
        } else {
            val j = JSONObject(c.inputStream.bufferedReader().use { it.readText() })
            Pair(j.getString("latest"), j.getString("url"))
        }
    } finally {
        c.disconnect()
    }
} catch (e: Exception) {
    null
}

@Composable
fun UpdateCheckListItem() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var dialogText by remember { mutableStateOf<String?>(null) }
    var dialogUrl by remember { mutableStateOf<String?>(null) }

    ListItem(
        content = { Text(if (checking) "Проверка обновлений…" else "Проверить обновления") },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Info())),
        onClick = {
            if (!checking) {
                checking = true
                scope.launch {
                    val current = withContext(Dispatchers.IO) {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
                    }
                    val result = withContext(Dispatchers.IO) { fetchLatest() }
                    checking = false
                    if (result == null) {
                        dialogText = "Не удалось проверить обновления. Проверьте подключение к интернету."
                        dialogUrl = null
                    } else if (isNewerVersion(result.first, current)) {
                        dialogText = "Вышла новая версия ${result.first}. Рекомендуем обновиться."
                        dialogUrl = result.second
                    } else {
                        dialogText = "У вас установлена последняя версия."
                        dialogUrl = null
                    }
                }
            }
        },
    )

    val text = dialogText
    if (text != null) {
        val link = dialogUrl
        AlertDialog(
            onDismissRequest = { dialogText = null },
            title = { Text("Обновление JeiPi") },
            text = { Text(text) },
            confirmButton = {
                if (link != null) {
                    TextButton(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                            dialogText = null
                        }
                    ) { Text("Скачать") }
                } else {
                    TextButton(onClick = { dialogText = null }) { Text("OK") }
                }
            },
            dismissButton = if (link != null) {
                { TextButton(onClick = { dialogText = null }) { Text("Позже") } }
            } else {
                null
            },
        )
    }
}
