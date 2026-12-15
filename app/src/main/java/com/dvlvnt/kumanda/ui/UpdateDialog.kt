package com.dvlvnt.kumanda.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvlvnt.kumanda.L
import com.dvlvnt.kumanda.UpdateState
import com.dvlvnt.kumanda.Updater

/** Yeni sürüm bulunduğunda uygulama içi indirme ve kurulum penceresi. */
@Composable
fun UpdatePrompt() {
    val ctx = LocalContext.current
    val st by Updater.state.collectAsState()
    val dismissed by Updater.dismissed.collectAsState()
    if (dismissed) return

    when (val s = st) {
        is UpdateState.Available -> AlertDialog(
            onDismissRequest = { Updater.dismiss() },
            containerColor = K.Panel,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(L("Yeni sürüm hazır", "New version available", "Dostępna nowa wersja"), style = T.h)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "v${s.info.versionName}",
                        style = T.key.copy(color = Color.White, fontSize = 11.sp),
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(K.Orange).padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            },
            text = {
                Column {
                    Text(
                        L("Kumanda'nın yeni sürümü yayınlandı. Şimdi indirip kurabilirsin.", "A new version of Kumanda is out. You can download and install it now.", "Ukazała się nowa wersja Kumanda. Możesz ją teraz pobrać i zainstalować."),
                        style = T.body,
                    )
                    if (s.info.notes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            s.info.notes,
                            style = T.small.copy(color = K.Ink),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(K.Key).padding(10.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { Updater.downloadAndInstall(ctx, s.info) }) {
                    Text(L("Güncelle", "Update", "Aktualizuj"), style = T.bodyB.copy(color = K.Orange))
                }
            },
            dismissButton = {
                TextButton(onClick = { Updater.dismiss() }) {
                    Text(L("Sonra", "Later", "Później"), style = T.bodyB.copy(color = K.Soft))
                }
            },
        )

        is UpdateState.Downloading -> AlertDialog(
            onDismissRequest = {},
            containerColor = K.Panel,
            title = { Text(L("Güncelleme indiriliyor…", "Downloading update…", "Pobieranie aktualizacji…"), style = T.h) },
            text = {
                Column(Modifier.fillMaxWidth()) {
                    Text("v${s.info.versionName}", style = T.small)
                    Spacer(Modifier.height(12.dp))
                    if (s.progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { s.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = K.Orange,
                            trackColor = K.KeyEdge.copy(alpha = 0.5f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("%${(s.progress * 100).toInt()}", style = T.bodyB.copy(color = K.Orange))
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = K.Orange,
                            trackColor = K.KeyEdge.copy(alpha = 0.5f),
                        )
                    }
                }
            },
            confirmButton = {},
        )

        is UpdateState.Ready -> AlertDialog(
            onDismissRequest = { Updater.dismiss() },
            containerColor = K.Panel,
            title = { Text(L("Kuruluma hazır", "Ready to install", "Gotowe do instalacji"), style = T.h) },
            text = {
                Text(
                    L("Kumanda v${s.info.versionName} indirildi. Kurulum ekranını açmak için “Yükle”ye bas.", "Kumanda v${s.info.versionName} has been downloaded. Tap “Install” to open the installer.", "Pobrano Kumanda v${s.info.versionName}. Kliknij „Zainstaluj”, aby otworzyć instalator."),
                    style = T.body,
                )
            },
            confirmButton = {
                TextButton(onClick = { Updater.install(ctx, s.file) }) {
                    Text(L("Yükle", "Install", "Zainstaluj"), style = T.bodyB.copy(color = K.Orange))
                }
            },
            dismissButton = {
                TextButton(onClick = { Updater.dismiss() }) {
                    Text(L("Kapat", "Close", "Zamknij"), style = T.bodyB.copy(color = K.Soft))
                }
            },
        )

        else -> {}
    }
}
