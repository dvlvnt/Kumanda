package com.dvlvnt.kumanda

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class UpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val apkUrl: String,
    val notes: String,
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val info: UpdateInfo) : UpdateState
    data class Downloading(val info: UpdateInfo, val progress: Float) : UpdateState
    data class Ready(val info: UpdateInfo, val file: File) : UpdateState
    data class Error(val message: String) : UpdateState
}

/**
 * GitHub Releases üzerinden yeni sürümü denetler, APK'yı indirir ve sistem yükleyicisini açar.
 */
object Updater {
    private const val VERSION_URL = "https://github.com/dvlvnt/Kumanda/releases/download/latest/version.json"
    private const val DEFAULT_APK_URL = "https://github.com/dvlvnt/Kumanda/releases/download/latest/kumanda.apk"

    val state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val dismissed = MutableStateFlow(false)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun currentVersionCode(c: Context): Long = runCatching {
        val info = c.packageManager.getPackageInfo(c.packageName, 0)
        PackageInfoCompat.getLongVersionCode(info)
    }.getOrDefault(1L)

    fun dismiss() {
        dismissed.value = true
    }

    fun check(c: Context, manual: Boolean = false) {
        val cur = state.value
        if (cur is UpdateState.Checking || cur is UpdateState.Downloading) return
        val app = c.applicationContext
        if (manual) {
            dismissed.value = false
            state.value = UpdateState.Checking
        }
        scope.launch {
            val res = runCatching {
                val req = Request.Builder()
                    .url("$VERSION_URL?t=${System.currentTimeMillis()}")
                    .header("Cache-Control", "no-cache")
                    .build()
                client.newCall(req).execute().use { r ->
                    if (!r.isSuccessful) error("HTTP ${r.code}")
                    val body = r.body?.string().orEmpty()
                    val j = JSONObject(body)
                    UpdateInfo(
                        versionCode = j.optLong("versionCode", 0L),
                        versionName = j.optString("versionName").ifBlank { "?" },
                        apkUrl = j.optString("apkUrl").ifBlank { DEFAULT_APK_URL },
                        notes = j.optString("notes").trim(),
                    )
                }
            }
            val info = res.getOrNull()
            if (info == null || info.versionCode <= 0L) {
                if (manual) {
                    state.value = UpdateState.Error(
                        L("Güncelleme denetlenemedi. İnternet bağlantını kontrol et.", "Couldn't check for updates. Check your internet connection.", "Nie udało się sprawdzić aktualizacji. Sprawdź połączenie z internetem."),
                    )
                }
                return@launch
            }
            if (info.versionCode > currentVersionCode(app)) {
                dismissed.value = false
                state.value = UpdateState.Available(info)
            } else if (manual) {
                state.value = UpdateState.UpToDate
            }
        }
    }

    fun downloadAndInstall(c: Context, info: UpdateInfo) {
        if (state.value is UpdateState.Downloading) return
        val app = c.applicationContext
        dismissed.value = false
        state.value = UpdateState.Downloading(info, 0f)
        scope.launch {
            val out = runCatching {
                val dir = File(app.cacheDir, "updates").apply { mkdirs() }
                val tmp = File(dir, "kumanda.apk.tmp")
                val target = File(dir, "kumanda.apk")
                val req = Request.Builder().url(info.apkUrl).build()
                client.newCall(req).execute().use { r ->
                    if (!r.isSuccessful) error("HTTP ${r.code}")
                    val body = r.body ?: error("Boş yanıt")
                    val total = body.contentLength()
                    var read = 0L
                    var lastEmit = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(tmp).use { output ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val n = input.read(buf)
                                if (n < 0) break
                                output.write(buf, 0, n)
                                read += n
                                val now = System.currentTimeMillis()
                                if (now - lastEmit >= 120) {
                                    lastEmit = now
                                    val pct = if (total > 0) (read.toFloat() / total.toFloat()).coerceIn(0f, 1f) else -1f
                                    state.value = UpdateState.Downloading(info, pct)
                                }
                            }
                        }
                    }
                }
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                target
            }
            val file = out.getOrNull()
            if (file == null) {
                state.value = UpdateState.Error(
                    L("İndirme tamamlanamadı. Tekrar dene.", "Download failed. Try again.", "Pobieranie nie powiodło się. Spróbuj ponownie."),
                )
                return@launch
            }
            state.value = UpdateState.Ready(info, file)
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                install(c, file)
            }
        }
    }

    fun install(c: Context, file: File) {
        if (!file.exists()) {
            state.value = UpdateState.Error(L("Kurulum dosyası bulunamadı.", "Installer file not found.", "Nie znaleziono pliku instalacyjnego."))
            return
        }
        val act = c as? Activity
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !c.packageManager.canRequestPackageInstalls()) {
            Toast.makeText(
                c,
                L("Güncellemeyi kurmak için bu kaynağa izin ver, sonra geri dönüp “Yükle”ye bas.", "Allow installs from this source, then return and tap “Install”.", "Zezwól na instalację z tego źródła, a potem wróć i kliknij „Zainstaluj”."),
                Toast.LENGTH_LONG,
            ).show()
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${c.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (act != null) Kiosk.openSettings(act, intent) else runCatching { c.startActivity(intent) }
            return
        }
        val uri = FileProvider.getUriForFile(c, "${c.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (act != null) Kiosk.openSettings(act, intent) else runCatching { c.startActivity(intent) }
    }
}
