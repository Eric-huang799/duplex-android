package com.duplex.mobile.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.duplex.mobile.update.UpdateManager
import com.duplex.mobile.update.UpdateState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 设置页里的「关于与更新」：检查 GitHub Releases、下载并交给系统安装器。 */
@Composable
fun UpdateSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val main = remember { Handler(Looper.getMainLooper()) }
    var state by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    val current = UpdateManager.currentVersion(context)

    fun check() {
        if (state == UpdateState.Checking) return
        scope.launch {
            state = UpdateState.Checking
            state = UpdateManager.check(context)
        }
    }

    fun download(release: com.duplex.mobile.update.UpdateRelease) {
        scope.launch {
            state = UpdateState.Downloading(0)
            try {
                val file = withContext(Dispatchers.IO) {
                    UpdateManager.download(context, release) { percent ->
                        main.post { state = UpdateState.Downloading(percent) }
                    }
                }
                state = UpdateState.Ready(file, release.version)
            } catch (error: Exception) {
                state = UpdateState.Error(error.message ?: "下载更新失败")
            }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Text("关于与更新", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        Text(
            "Duplex Android $current · 正式版",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { check() }, enabled = state != UpdateState.Checking) {
                Text(if (state == UpdateState.Checking) "检查中…" else "检查更新")
            }
            if (state is UpdateState.Ready) {
                val ready = state as UpdateState.Ready
                Button(onClick = {
                    val ok = UpdateManager.install(context, ready.file)
                    if (!ok) state = UpdateState.Error("请在系统设置里允许 Duplex 安装未知应用，然后重试")
                }) { Text("安装 ${ready.version}") }
            }
        }
        Spacer(Modifier.height(6.dp))
        when (val value = state) {
            UpdateState.Idle -> Text(
                "从 GitHub Releases 检查新版本；不会在后台静默安装。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            UpdateState.Checking -> Text("正在连接 GitHub…", style = MaterialTheme.typography.bodySmall)
            is UpdateState.Latest -> Text(
                "已是最新版本（$current）。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            is UpdateState.Available -> {
                Text(
                    "发现新版本 ${value.release.version}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
                if (value.release.notes.isNotBlank()) {
                    Text(
                        value.release.notes.take(500),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Button(onClick = { download(value.release) }) { Text("下载并安装") }
            }
            is UpdateState.Downloading -> Text(
                "正在下载 ${value.percent}%…",
                style = MaterialTheme.typography.bodySmall
            )
            is UpdateState.Ready -> Text(
                "更新包已下载并通过签名校验，点上方按钮安装。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            is UpdateState.Error -> Text(
                "更新失败：${value.message}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
