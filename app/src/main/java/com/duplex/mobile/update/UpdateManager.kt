package com.duplex.mobile.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.google.gson.JsonParser
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private const val REPO = "Eric-huang799/duplex-android"
private const val API = "https://api.github.com/repos/$REPO/releases/latest"

data class UpdateRelease(
    val version: String,
    val tag: String,
    val notes: String,
    val apkUrl: String,
    val apkName: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Latest(val version: String) : UpdateState
    data class Available(val release: UpdateRelease) : UpdateState
    data class Downloading(val percent: Int) : UpdateState
    data class Ready(val file: File, val version: String) : UpdateState
    data class Error(val message: String) : UpdateState
}

/**
 * Android 正式包的更新检查：GitHub Releases（duplex-android）作为唯一更新源。
 * 只下载，不静默安装；安装前校验 APK 签名必须与当前安装包一致。
 */
object UpdateManager {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun currentVersion(context: Context): String {
        return runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
        }.getOrDefault("0.0.0")
    }

    private fun parts(version: String): List<Int> {
        return version.removePrefix("v").substringBefore('-').split('.')
            .map { it.toIntOrNull() ?: 0 }
    }

    fun isNewer(latest: String, current: String): Boolean {
        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    suspend fun check(context: Context): UpdateState = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Duplex-Android/${currentVersion(context)}")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateState.Error("GitHub 返回 HTTP ${response.code}")
                }
                val root = JsonParser.parseString(response.body?.string().orEmpty()).asJsonObject
                val tag = root.get("tag_name")?.asString ?: return@withContext UpdateState.Error("发布信息缺少 tag")
                val version = tag.removePrefix("v")
                val notes = root.get("body")?.asString.orEmpty()
                val apk = root.getAsJsonArray("assets")?.firstOrNull { item ->
                    val name = item.asJsonObject.get("name")?.asString ?: ""
                    name.endsWith(".apk", ignoreCase = true)
                }?.asJsonObject
                val url = apk?.get("browser_download_url")?.asString
                val name = apk?.get("name")?.asString ?: "Duplex-$version.apk"
                if (!isNewer(version, currentVersion(context))) {
                    return@withContext UpdateState.Latest(currentVersion(context))
                }
                if (url.isNullOrBlank()) {
                    return@withContext UpdateState.Error("新版本没有附带 APK")
                }
                UpdateState.Available(UpdateRelease(version, tag, notes, url, name))
            }
        } catch (error: Exception) {
            UpdateState.Error(error.message ?: "检查更新失败")
        }
    }

    suspend fun download(
        context: Context,
        release: UpdateRelease,
        onProgress: (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val target = File(dir, release.apkName.replace(Regex("[^A-Za-z0-9._-]"), "_"))
        val request = Request.Builder()
            .url(release.apkUrl)
            .header("User-Agent", "Duplex-Android/${currentVersion(context)}")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IllegalStateException("下载失败 HTTP ${response.code}")
            val body = response.body ?: throw IllegalStateException("下载内容为空")
            val total = body.contentLength()
            var written = 0L
            body.byteStream().use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        written += n
                        if (total > 0) onProgress(((written * 100) / total).toInt().coerceIn(0, 100))
                    }
                }
            }
        }
        if (!verifySignature(context, target)) {
            target.delete()
            throw IllegalStateException("APK 签名与当前安装包不匹配，已拒绝安装")
        }
        target
    }

    private fun signatureHash(context: Context, file: File): String? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val info = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: return null
        val signature = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()
        } ?: return null
        return MessageDigest.getInstance("SHA-256")
            .digest(signature.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    private fun currentSignatureHash(context: Context): String? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }
        val info = pm.getPackageInfo(context.packageName, flags)
        val signature = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()
        } else {
            @Suppress("DEPRECATION")
            info.signatures?.firstOrNull()
        } ?: return null
        return MessageDigest.getInstance("SHA-256")
            .digest(signature.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    fun verifySignature(context: Context, file: File): Boolean {
        val expected = currentSignatureHash(context) ?: return false
        return expected == signatureHash(context, file)
    }

    fun canInstallPackages(context: Context): Boolean {
        return Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    fun install(context: Context, file: File): Boolean {
        if (!canInstallPackages(context)) {
            openInstallPermissionSettings(context)
            return false
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }
}
